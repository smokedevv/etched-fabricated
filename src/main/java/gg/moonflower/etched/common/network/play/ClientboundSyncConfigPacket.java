package gg.moonflower.etched.common.network.play;

import gg.moonflower.etched.core.Etched;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Synchronizes server-side Etched config options that are also read on the client
 * (Boombox and Album Cover menu toggle) so client-side prediction matches the server.
 */
public record ClientboundSyncConfigPacket(boolean useBoomboxMenu, boolean useAlbumCoverMenu) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ClientboundSyncConfigPacket> TYPE = new CustomPacketPayload.Type<>(Etched.etchedPath("sync_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSyncConfigPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ClientboundSyncConfigPacket::useBoomboxMenu,
            ByteBufCodecs.BOOL, ClientboundSyncConfigPacket::useAlbumCoverMenu,
            ClientboundSyncConfigPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
