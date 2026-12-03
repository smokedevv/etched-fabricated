package gg.moonflower.etched.common.network;

import gg.moonflower.etched.common.network.play.*;
import gg.moonflower.etched.common.network.play.handler.EtchedServerPlayPacketHandler;
import gg.moonflower.etched.core.Etched;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

public class EtchedMessages {

    public static void init() {
        // S2C payload types
        PayloadTypeRegistry.playS2C().register(ClientboundInvalidEtchUrlPacket.TYPE, ClientboundInvalidEtchUrlPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(ClientboundPlayBlockMusicPacket.TYPE, ClientboundPlayBlockMusicPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(ClientboundPlayEntityMusicPacket.TYPE, ClientboundPlayEntityMusicPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(SetAlbumJukeboxTrackPacket.TYPE, SetAlbumJukeboxTrackPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(SetUrlPacket.TYPE, SetUrlPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(ClientboundSyncConfigPacket.TYPE, ClientboundSyncConfigPacket.CODEC);

        // C2S payload types
        PayloadTypeRegistry.playC2S().register(ServerboundEditMusicLabelPacket.TYPE, ServerboundEditMusicLabelPacket.CODEC);
        PayloadTypeRegistry.playC2S().register(SetAlbumJukeboxTrackPacket.TYPE, SetAlbumJukeboxTrackPacket.CODEC);
        PayloadTypeRegistry.playC2S().register(SetUrlPacket.TYPE, SetUrlPacket.CODEC);

        // C2S server receivers
        ServerPlayNetworking.registerGlobalReceiver(ServerboundEditMusicLabelPacket.TYPE, (pkt, ctx) ->
                ctx.server().execute(() -> EtchedServerPlayPacketHandler.handleEditMusicLabel(pkt, ctx.player())));
        ServerPlayNetworking.registerGlobalReceiver(SetAlbumJukeboxTrackPacket.TYPE, (pkt, ctx) ->
                ctx.server().execute(() -> EtchedServerPlayPacketHandler.handleSetAlbumJukeboxTrack(pkt, ctx.player())));
        ServerPlayNetworking.registerGlobalReceiver(SetUrlPacket.TYPE, (pkt, ctx) ->
                ctx.server().execute(() -> EtchedServerPlayPacketHandler.handleSetUrl(pkt, ctx.player())));

        // Sync server config to joining players
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ServerPlayNetworking.send(handler.getPlayer(), new ClientboundSyncConfigPacket(
                        Etched.SERVER_CONFIG.useBoomboxMenu.get(),
                        Etched.SERVER_CONFIG.useAlbumCoverMenu.get()
                )));
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendToPlayersNear(ServerLevel level, double x, double y, double z, double radius, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.around(level, new Vec3(x, y, z), radius)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            ServerPlayNetworking.send(player, payload);
        }
        if (entity instanceof ServerPlayer serverPlayer) {
            ServerPlayNetworking.send(serverPlayer, payload);
        }
    }

    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.tracking(level, pos)) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
