package gg.moonflower.etched.api.util;

import net.sourceforge.jaad.SampleBuffer;
import net.sourceforge.jaad.aac.Decoder;
import org.jetbrains.annotations.NotNull;

import javax.sound.sampled.AudioFormat;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Streaming ISO-BMFF (fMP4 / M4A) AAC decoder that outputs signed 16-bit little-endian PCM.
 * Supports fragmented MP4 streams (init.mp4 + .m4s segments such as unencrypted SoundCloud HLS AAC)
 * as well as standard non-fragmented M4A/MP4 audio files.
 */
public class Mp4AacInputStream extends InputStream {

    private final DataInputStream in;
    private final SampleBuffer sampleBuffer;
    private final Deque<Integer> pendingSampleSizes = new ArrayDeque<>();

    private Decoder decoder;
    private AudioFormat format;
    private int trexDefaultSampleSize;
    private int currentMdatRemaining;
    private byte[] pcmData = new byte[0];
    private int pcmPos;
    private boolean eof;

    public Mp4AacInputStream(InputStream source) throws IOException {
        this.in = new DataInputStream(source);
        this.sampleBuffer = new SampleBuffer();
        this.sampleBuffer.setBigEndian(false);

        // Validate ftyp header immediately so non-MP4 streams fail fast
        BoxHeader first = readBoxHeader();
        if (first == null || !"ftyp".equals(first.type) || first.payloadSize < 4 || first.payloadSize > 1024 * 1024) {
            throw new IOException("Not an MP4/fMP4 stream");
        }
        skipFully(first.payloadSize);

        if (this.fillBuffer()) {
            throw new IOException("Failed to decode initial AAC frame from MP4 stream");
        }
    }

    private record BoxHeader(String type, long payloadSize) {
    }

    private BoxHeader readBoxHeader() throws IOException {
        int b0 = this.in.read();
        if (b0 == -1) {
            return null;
        }
        int b1 = this.in.read();
        int b2 = this.in.read();
        int b3 = this.in.read();
        if ((b1 | b2 | b3) < 0) {
            throw new EOFException("Truncated MP4 box size");
        }
        long size = ((long) (b0 & 0xFF) << 24) | ((b1 & 0xFF) << 16) | ((b2 & 0xFF) << 8) | (b3 & 0xFF);
        byte[] typeBytes = new byte[4];
        this.in.readFully(typeBytes);
        String type = new String(typeBytes, StandardCharsets.ISO_8859_1);

        long headerSize = 8;
        if (size == 1) {
            size = this.in.readLong();
            headerSize = 16;
        } else if (size == 0) {
            return new BoxHeader(type, -1);
        }
        if (size < headerSize) {
            throw new IOException("Invalid MP4 box size " + size + " for " + type);
        }
        return new BoxHeader(type, size - headerSize);
    }

    private void skipFully(long bytes) throws IOException {
        long remaining = bytes;
        while (remaining > 0) {
            long skipped = this.in.skip(remaining);
            if (skipped <= 0) {
                if (this.in.read() == -1) {
                    throw new EOFException("Unexpected EOF while skipping MP4 box");
                }
                remaining--;
            } else {
                remaining -= skipped;
            }
        }
    }

    private boolean fillBuffer() throws IOException {
        if (this.eof) {
            return true;
        }

        while (true) {
            while (!this.pendingSampleSizes.isEmpty() && this.currentMdatRemaining > 0) {
                int sampleSize = this.pendingSampleSizes.removeFirst();
                if (sampleSize <= 0) {
                    continue;
                }
                if (sampleSize > this.currentMdatRemaining) {
                    throw new IOException("AAC sample size " + sampleSize + " exceeds remaining mdat " + this.currentMdatRemaining);
                }
                byte[] frame = new byte[sampleSize];
                this.in.readFully(frame);
                this.currentMdatRemaining -= sampleSize;

                if (this.decoder == null) {
                    throw new IOException("Encountered mdat before AAC AudioSpecificConfig (esds)");
                }
                this.decoder.decodeFrame(frame, this.sampleBuffer);
                byte[] decoded = this.sampleBuffer.getData();
                if (decoded != null && decoded.length > 0) {
                    if (this.format == null) {
                        this.format = new AudioFormat(
                                this.sampleBuffer.getSampleRate(),
                                this.sampleBuffer.getBitsPerSample(),
                                this.sampleBuffer.getChannels(),
                                true,
                                false
                        );
                    }
                    this.pcmData = decoded;
                    this.pcmPos = 0;
                    return false;
                }
            }

            // Drain any leftover padding bytes in the current mdat box
            if (this.currentMdatRemaining > 0) {
                skipFully(this.currentMdatRemaining);
                this.currentMdatRemaining = 0;
            }

            BoxHeader box = readBoxHeader();
            if (box == null) {
                this.eof = true;
                return true;
            }

            switch (box.type) {
                case "moov" -> {
                    byte[] data = readExactBox(box);
                    parseMoov(ByteBuffer.wrap(data));
                }
                case "moof" -> {
                    byte[] data = readExactBox(box);
                    parseMoof(ByteBuffer.wrap(data));
                }
                case "mdat" -> {
                    if (box.payloadSize < 0) {
                        throw new IOException("Unbounded mdat box is not supported");
                    }
                    if (box.payloadSize > Integer.MAX_VALUE) {
                        throw new IOException("mdat box too large: " + box.payloadSize);
                    }
                    this.currentMdatRemaining = (int) box.payloadSize;
                }
                default -> {
                    if (box.payloadSize < 0) {
                        this.eof = true;
                        return true;
                    }
                    skipFully(box.payloadSize);
                }
            }
        }
    }

    private byte[] readExactBox(BoxHeader box) throws IOException {
        if (box.payloadSize < 0 || box.payloadSize > 16 * 1024 * 1024) {
            throw new IOException("Unsupported MP4 metadata box size: " + box.payloadSize + " for " + box.type);
        }
        byte[] data = new byte[(int) box.payloadSize];
        this.in.readFully(data);
        return data;
    }

    private void parseMoov(ByteBuffer buf) throws IOException {
        while (buf.remaining() >= 8) {
            int start = buf.position();
            long size = Integer.toUnsignedLong(buf.getInt());
            String type = readFourCC(buf);
            int headerSize = 8;
            if (size == 1) {
                size = buf.getLong();
                headerSize = 16;
            } else if (size == 0) {
                size = buf.remaining() + 8;
            }
            int end = (int) Math.min(buf.limit(), start + size);
            ByteBuffer child = slice(buf, start + headerSize, end);
            switch (type) {
                case "trak", "mdia", "minf", "stbl", "mvex" -> parseMoov(child);
                case "trex" -> {
                    if (child.remaining() >= 20) {
                        child.position(child.position() + 12); // version+flags(4), track_id(4), default_sample_desc_idx(4)
                        child.getInt(); // default_sample_duration
                        this.trexDefaultSampleSize = child.getInt();
                    }
                }
                case "stsd" -> parseStsd(child);
                case "stsz" -> parseStsz(child);
                default -> {
                }
            }
            buf.position(end);
        }
    }

    private void parseStsd(ByteBuffer buf) throws IOException {
        if (buf.remaining() < 8) {
            return;
        }
        buf.getInt(); // version + flags
        int entryCount = buf.getInt();
        for (int i = 0; i < entryCount && buf.remaining() >= 8; i++) {
            int start = buf.position();
            long size = Integer.toUnsignedLong(buf.getInt());
            String type = readFourCC(buf);
            int end = (int) Math.min(buf.limit(), start + size);
            if ("mp4a".equals(type) && end - (start + 8) >= 28) {
                // AudioSampleEntry is 28 bytes after the 8-byte box header
                ByteBuffer sub = slice(buf, start + 36, end);
                parseAudioSampleChildren(sub);
            }
            buf.position(end);
        }
    }

    private void parseAudioSampleChildren(ByteBuffer buf) throws IOException {
        while (buf.remaining() >= 8) {
            int start = buf.position();
            long size = Integer.toUnsignedLong(buf.getInt());
            String type = readFourCC(buf);
            int end = (int) Math.min(buf.limit(), start + size);
            if ("esds".equals(type) && end > start + 12) {
                ByteBuffer esds = slice(buf, start + 12, end); // skip version+flags(4)
                byte[] asc = extractAudioSpecificConfig(esds);
                if (asc != null) {
                    this.decoder = Decoder.create(asc);
                }
            }
            buf.position(end);
        }
    }

    private static byte[] extractAudioSpecificConfig(ByteBuffer buf) {
        while (buf.hasRemaining()) {
            int tag = buf.get() & 0xFF;
            int length = readDescriptorLength(buf);
            if (length < 0 || length > buf.remaining()) {
                return null;
            }
            if (tag == 0x03) { // ES_Descriptor
                if (length < 3) {
                    return null;
                }
                buf.getShort(); // ES_ID
                int flags = buf.get() & 0xFF;
                if ((flags & 0x80) != 0 && buf.remaining() >= 2) {
                    buf.getShort(); // dependsOn_ES_ID
                }
                if ((flags & 0x40) != 0 && buf.hasRemaining()) {
                    int urlLen = buf.get() & 0xFF;
                    buf.position(Math.min(buf.limit(), buf.position() + urlLen));
                }
                if ((flags & 0x20) != 0 && buf.remaining() >= 2) {
                    buf.getShort(); // OCR_ES_Id
                }
            } else if (tag == 0x04) { // DecoderConfigDescriptor
                if (length < 13) {
                    return null;
                }
                buf.position(buf.position() + 13); // objectTypeIndication(1), streamType(1), bufferSizeDB(3), maxBitrate(4), avgBitrate(4)
            } else if (tag == 0x05) { // DecoderSpecificInfo -> AudioSpecificConfig
                byte[] asc = new byte[length];
                buf.get(asc);
                return asc;
            } else {
                buf.position(buf.position() + length);
            }
        }
        return null;
    }

    private static int readDescriptorLength(ByteBuffer buf) {
        int length = 0;
        for (int i = 0; i < 4 && buf.hasRemaining(); i++) {
            int b = buf.get() & 0xFF;
            length = (length << 7) | (b & 0x7F);
            if ((b & 0x80) == 0) {
                return length;
            }
        }
        return length;
    }

    private void parseStsz(ByteBuffer buf) {
        if (buf.remaining() < 12) {
            return;
        }
        buf.getInt(); // version + flags
        int uniformSize = buf.getInt();
        int count = buf.getInt();
        if (uniformSize > 0) {
            for (int i = 0; i < count; i++) {
                this.pendingSampleSizes.addLast(uniformSize);
            }
        } else {
            for (int i = 0; i < count && buf.remaining() >= 4; i++) {
                this.pendingSampleSizes.addLast(buf.getInt());
            }
        }
    }

    private void parseMoof(ByteBuffer buf) {
        int tfhdDefaultSampleSize = this.trexDefaultSampleSize;
        while (buf.remaining() >= 8) {
            int start = buf.position();
            long size = Integer.toUnsignedLong(buf.getInt());
            String type = readFourCC(buf);
            int end = (int) Math.min(buf.limit(), start + size);
            ByteBuffer child = slice(buf, start + 8, end);
            if ("traf".equals(type)) {
                parseTraf(child, tfhdDefaultSampleSize);
            }
            buf.position(end);
        }
    }

    private void parseTraf(ByteBuffer buf, int defaultSampleSize) {
        int currentDefaultSize = defaultSampleSize;
        while (buf.remaining() >= 8) {
            int start = buf.position();
            long size = Integer.toUnsignedLong(buf.getInt());
            String type = readFourCC(buf);
            int end = (int) Math.min(buf.limit(), start + size);
            ByteBuffer child = slice(buf, start + 8, end);
            if ("tfhd".equals(type) && child.remaining() >= 8) {
                int tfFlags = child.getInt() & 0xFFFFFF;
                child.getInt(); // track_id
                if ((tfFlags & 0x000001) != 0 && child.remaining() >= 8) child.getLong(); // base-data-offset
                if ((tfFlags & 0x000002) != 0 && child.remaining() >= 4) child.getInt(); // sample-description-index
                if ((tfFlags & 0x000008) != 0 && child.remaining() >= 4) child.getInt(); // default-sample-duration
                if ((tfFlags & 0x000010) != 0 && child.remaining() >= 4) currentDefaultSize = child.getInt();
            } else if ("trun".equals(type) && child.remaining() >= 8) {
                int trFlags = child.getInt() & 0xFFFFFF;
                int sampleCount = child.getInt();
                if ((trFlags & 0x000001) != 0 && child.remaining() >= 4) child.getInt(); // data-offset
                if ((trFlags & 0x000004) != 0 && child.remaining() >= 4) child.getInt(); // first-sample-flags
                for (int i = 0; i < sampleCount; i++) {
                    if ((trFlags & 0x000100) != 0 && child.remaining() >= 4) child.getInt(); // sample-duration
                    int sampleSize = currentDefaultSize;
                    if ((trFlags & 0x000200) != 0 && child.remaining() >= 4) sampleSize = child.getInt();
                    if ((trFlags & 0x000400) != 0 && child.remaining() >= 4) child.getInt(); // sample-flags
                    if ((trFlags & 0x000800) != 0 && child.remaining() >= 4) child.getInt(); // sample-composition-time-offset
                    this.pendingSampleSizes.addLast(sampleSize);
                }
            }
            buf.position(end);
        }
    }

    private static String readFourCC(ByteBuffer buf) {
        byte[] b = new byte[4];
        buf.get(b);
        return new String(b, StandardCharsets.ISO_8859_1);
    }

    private static ByteBuffer slice(ByteBuffer buf, int start, int end) {
        ByteBuffer dup = buf.duplicate();
        dup.position(Math.min(start, buf.limit()));
        dup.limit(Math.min(end, buf.limit()));
        return dup.slice();
    }

    @Override
    public int read() throws IOException {
        if (this.pcmPos >= this.pcmData.length && this.fillBuffer()) {
            return -1;
        }
        return this.pcmData[this.pcmPos++] & 0xFF;
    }

    @Override
    public int read(byte @NotNull [] b, int off, int len) throws IOException {
        int read = 0;
        while (read < len) {
            if (this.pcmPos >= this.pcmData.length && this.fillBuffer()) {
                return read > 0 ? read : -1;
            }
            int toCopy = Math.min(this.pcmData.length - this.pcmPos, len - read);
            System.arraycopy(this.pcmData, this.pcmPos, b, off + read, toCopy);
            this.pcmPos += toCopy;
            read += toCopy;
        }
        return read;
    }

    @Override
    public void close() throws IOException {
        this.in.close();
    }

    public AudioFormat getFormat() {
        return this.format;
    }
}
