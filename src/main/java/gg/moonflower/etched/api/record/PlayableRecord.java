package gg.moonflower.etched.api.record;

import gg.moonflower.etched.api.sound.SoundTracker;
import gg.moonflower.etched.api.sound.download.SoundSourceManager;
import gg.moonflower.etched.api.sound.source.AudioSource;
import gg.moonflower.etched.client.render.item.AlbumCoverItemRenderer;
import gg.moonflower.etched.client.sound.EntityRecordSoundInstance;
import gg.moonflower.etched.common.component.AlbumCoverComponent;
import gg.moonflower.etched.common.component.MusicTrackComponent;
import gg.moonflower.etched.common.network.EtchedMessages;
import gg.moonflower.etched.common.network.play.ClientboundPlayEntityMusicPacket;
import gg.moonflower.etched.core.Etched;
import gg.moonflower.etched.core.extension.JukeboxSongExt;
import gg.moonflower.etched.core.registry.EtchedComponents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.CommonLevelAccessor;

import java.net.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Denotes an item as having the capability of being played as a record item.
 *
 * @author Ocelot
 * @since 2.0.0
 */
public final class PlayableRecord {

    private static final Component ALBUM = Component.translatable("item." + Etched.MOD_ID + ".etched_music_disc.album").withStyle(ChatFormatting.DARK_GRAY);

    private PlayableRecord() {
    }

    public static boolean isPlayableRecord(ItemStack stack) {
        return stack.has(EtchedComponents.ALBUM_COVER) || stack.has(EtchedComponents.MUSIC) || stack.has(DataComponents.JUKEBOX_PLAYABLE);
    }

    @Environment(EnvType.CLIENT)
    public static boolean canShowMessage(double x, double y, double z) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null || player.distanceToSqr(x, y, z) <= 4096.0;
    }

    public static void playEntityRecord(Entity entity, ItemStack record, boolean restart) {
        EtchedMessages.sendToPlayersTrackingEntityAndSelf(entity, new ClientboundPlayEntityMusicPacket(record.copy(), entity, restart, null));
    }

    public static void stopEntityRecord(Entity entity) {
        EtchedMessages.sendToPlayersTrackingEntityAndSelf(entity, new ClientboundPlayEntityMusicPacket(entity));
    }

    public static List<TrackData> getTracks(HolderLookup.Provider registries, ItemStack stack) {
        if (stack.isEmpty()) {
            return Collections.emptyList();
        }

        List<TrackData> tracks = new ArrayList<>();
        Optional<Holder<JukeboxSong>> optional = JukeboxSong.fromStack(registries, stack);
        if (optional.isPresent() && (Object) optional.get().value() instanceof JukeboxSongExt song) {
            tracks.addAll(song.veil$tracks());
        }

        MusicTrackComponent music = stack.get(EtchedComponents.MUSIC);
        if (music != null) {
            tracks.addAll(music.tracks());
        }

        AlbumCoverComponent albumCover = stack.get(EtchedComponents.ALBUM_COVER);
        if (albumCover != null) {
            for (ItemStack record : albumCover.getItems()) {
                tracks.addAll(getTracks(registries, record));
            }
        }
        return tracks;
    }

    public static int getTrackCount(HolderLookup.Provider registries, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }

        int tracks = 0;
        Optional<Holder<JukeboxSong>> optional = JukeboxSong.fromStack(registries, stack);
        if (optional.isPresent() && (Object) optional.get().value() instanceof JukeboxSongExt song) {
            tracks += song.veil$tracks().size();
        }

        MusicTrackComponent music = stack.get(EtchedComponents.MUSIC);
        if (music != null) {
            tracks += music.tracks().size();
        }

        AlbumCoverComponent albumCover = stack.get(EtchedComponents.ALBUM_COVER);
        if (albumCover != null) {
            for (ItemStack record : albumCover.getItems()) {
                tracks += getTrackCount(registries, record);
            }
        }
        return tracks;
    }

    public static Optional<TrackData> getAlbum(ItemStack stack) {
        TrackData album = stack.get(EtchedComponents.ALBUM);
        if (album != null) {
            return Optional.of(album);
        }

        MusicTrackComponent music = stack.get(EtchedComponents.MUSIC);
        if (music != null && !music.tracks().isEmpty()) {
            return Optional.of(music.tracks().getFirst());
        }

        return Optional.empty();
    }

    @Environment(EnvType.CLIENT)
    public static Optional<SoundInstance> createEntitySound(ItemStack stack, Entity entity, int track) {
        return createEntitySound(stack, entity, track, 16);
    }

    @Environment(EnvType.CLIENT)
    public static Optional<SoundInstance> createEntitySound(ItemStack stack, Entity entity, int track, int attenuationDistance) {
        if (track < 0) {
            return Optional.empty();
        }

        Optional<Holder<JukeboxSong>> optional = JukeboxSong.fromStack(entity.registryAccess(), stack);
        if (optional.isPresent()) {
            if (track == 0) {
                JukeboxSong song = optional.get().value();
                if (entity.level().getBlockState(entity.blockPosition().above()).isAir() && PlayableRecord.canShowMessage(entity.getX(), entity.getY(), entity.getZ())) {
                    Minecraft.getInstance().gui.setNowPlaying(song.description());
                }
                return Optional.of(new EntityRecordSoundInstance(song.soundEvent().value(), entity));
            }
            track--;
        }

        MusicTrackComponent music = stack.get(EtchedComponents.MUSIC);
        if (music != null) {
            List<TrackData> tracks = music.tracks();
            if (track < tracks.size()) {
                TrackData trackData = tracks.get(track);
                return Optional.ofNullable(SoundTracker.getEtchedRecord(trackData.url(), trackData.getDisplayName(), entity, attenuationDistance, false));
            }
            track -= tracks.size();
        }

        AlbumCoverComponent albumCover = stack.get(EtchedComponents.ALBUM_COVER);
        if (albumCover != null) {
            for (ItemStack record : albumCover.getItems()) {
                Optional<SoundInstance> entitySound = createEntitySound(record, entity, track, attenuationDistance);
                if (entitySound.isPresent()) {
                    return entitySound;
                }
                track -= getTrackCount(entity.registryAccess(), record);
            }
        }

        return Optional.empty();
    }

    @Environment(EnvType.CLIENT)
    public static Optional<SoundInstance> createBlockSound(ItemStack stack, CommonLevelAccessor level, BlockPos pos, int track) {
        return createBlockSound(stack, level, pos, track, 16);
    }

    @Environment(EnvType.CLIENT)
    public static Optional<SoundInstance> createBlockSound(ItemStack stack, CommonLevelAccessor level, BlockPos pos, int track, int attenuationDistance) {
        if (track < 0) {
            return Optional.empty();
        }

        Optional<Holder<JukeboxSong>> optional = JukeboxSong.fromStack(level.registryAccess(), stack);
        if (optional.isPresent()) {
            if (track == 0) {
                JukeboxSong song = optional.get().value();
                return Optional.ofNullable(SoundTracker.getEtchedRecord(song.soundEvent().value().getLocation().toString(), song.description(), level, pos, attenuationDistance, AudioSource.AudioFileType.FILE));
            }
            track--;
        }

        MusicTrackComponent music = stack.get(EtchedComponents.MUSIC);
        if (music != null) {
            List<TrackData> tracks = music.tracks();
            if (track < tracks.size()) {
                TrackData trackData = tracks.get(track);
                String url = trackData.url();
                return Optional.ofNullable(SoundTracker.getEtchedRecord(url, trackData.getDisplayName(), level, pos, attenuationDistance, AudioSource.AudioFileType.FILE));
            }
            track -= tracks.size();
        }

        AlbumCoverComponent albumCover = stack.get(EtchedComponents.ALBUM_COVER);
        if (albumCover != null) {
            for (ItemStack record : albumCover.getItems()) {
                Optional<SoundInstance> entitySound = createBlockSound(record, level, pos, track, attenuationDistance);
                if (entitySound.isPresent()) {
                    return entitySound;
                }
                track -= getTrackCount(level.registryAccess(), record);
            }
        }

        return Optional.empty();
    }

    @Environment(EnvType.CLIENT)
    public static CompletableFuture<AlbumCover> getAlbumCover(ItemStack stack, Proxy proxy, ResourceManager resourceManager) {
        Optional<TrackData> album = getAlbum(stack);
        if (album.isPresent()) {
            return SoundSourceManager.resolveAlbumCover(album.get().url(), null, proxy, resourceManager);
        }

        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (resourceManager.getResource(key.withPath("models/" + AlbumCoverItemRenderer.FOLDER_NAME + "/" + key.getPath() + ".json")).isPresent()) {
            return CompletableFuture.completedFuture(AlbumCover.of(key.withPath(AlbumCoverItemRenderer.FOLDER_NAME + "/" + key.getPath())));
        }

        return CompletableFuture.completedFuture(AlbumCover.EMPTY);
    }

    @Environment(EnvType.CLIENT)
    public static void addToTooltip(ItemStack stack, Item.TooltipContext context, Consumer<Component> adder) {
        getAlbum(stack).ifPresent(track -> {
            boolean album = getTrackCount(context.registries(), stack) > 1;
            adder.accept(track.getDisplayName().copy().withStyle(ChatFormatting.GRAY));
            SoundSourceManager.getBrandText(track.url())
                    .map(component -> {
                        if (album) {
                            return Component.literal("  ").append(component).append(" ").append(ALBUM);
                        } else {
                            return Component.literal("  ").append(component);
                        }
                    })
                    .ifPresentOrElse(adder, () -> {
                        if (album) {
                            adder.accept(ALBUM);
                        }
                    });
        });
    }
}
