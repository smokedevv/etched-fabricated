package gg.moonflower.etched.api.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;

import java.util.concurrent.CompletableFuture;

/**
 * Fabric replacement for NeoForge's SoundInstance#getStream patch.
 * Intercepted in {@code SoundEngineMixin}.
 */
@Environment(EnvType.CLIENT)
public interface OnlineAudioStreamProvider {

    CompletableFuture<AudioStream> etched$getStream(SoundBufferLibrary loader, Sound sound, boolean repeatInstantly);
}
