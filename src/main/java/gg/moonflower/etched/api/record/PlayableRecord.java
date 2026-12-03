package gg.moonflower.etched.api.record;

import gg.moonflower.etched.common.component.AlbumCoverComponent;
import gg.moonflower.etched.common.component.MusicTrackComponent;
import gg.moonflower.etched.core.Etched;
import gg.moonflower.etched.core.extension.JukeboxSongExt;
import gg.moonflower.etched.core.registry.EtchedComponents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Denotes an item as having the capability of being played as a record item.
 * (Phase 3a: core data methods; networking, client sound, and album cover resolution wired in Phase 4.)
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
    public static void addToTooltip(ItemStack stack, Item.TooltipContext context, Consumer<Component> adder) {
        getAlbum(stack).ifPresent(track -> {
            boolean album = getTrackCount(context.registries(), stack) > 1;
            adder.accept(track.getDisplayName().copy().withStyle(ChatFormatting.GRAY));
            if (album) {
                adder.accept(ALBUM);
            }
        });
    }
}
