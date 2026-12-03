package gg.moonflower.etched.common.network.play.handler;

import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.common.menu.AlbumJukeboxMenu;
import gg.moonflower.etched.common.menu.UrlMenu;
import gg.moonflower.etched.common.network.EtchedMessages;
import gg.moonflower.etched.common.network.play.ServerboundEditMusicLabelPacket;
import gg.moonflower.etched.common.network.play.SetAlbumJukeboxTrackPacket;
import gg.moonflower.etched.common.network.play.SetUrlPacket;
import gg.moonflower.etched.core.registry.EtchedComponents;
import gg.moonflower.etched.core.registry.EtchedItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class EtchedServerPlayPacketHandler {

    public static void handleSetUrl(SetUrlPacket pkt, ServerPlayer player) {
        if (player.containerMenu instanceof UrlMenu menu) {
            menu.setUrl(pkt.url());
        }
    }

    public static void handleEditMusicLabel(ServerboundEditMusicLabelPacket pkt, ServerPlayer player) {
        int slot = pkt.slot();
        if (!Inventory.isHotbarSlot(slot) && slot != 40) {
            return;
        }

        ItemStack labelStack = player.getInventory().getItem(slot);
        if (!labelStack.is(EtchedItems.MUSIC_LABEL)) {
            return;
        }

        labelStack.update(EtchedComponents.MUSIC_LABEL,
                MusicLabelComponent.DEFAULT,
                label -> label.withInfo(StringUtils.normalizeSpace(pkt.artist()), StringUtils.normalizeSpace(pkt.title())));
    }

    public static void handleSetAlbumJukeboxTrack(SetAlbumJukeboxTrackPacket pkt, ServerPlayer player) {
        if (player.containerMenu instanceof AlbumJukeboxMenu menu) {
            ServerLevel level = player.serverLevel();
            if (menu.setPlayingTrack(level, pkt)) {
                EtchedMessages.sendToPlayersTrackingChunk(level, new ChunkPos(menu.getPos()), new SetAlbumJukeboxTrackPacket(pkt.playingIndex(), pkt.track()));
            }
        }
    }
}
