package gg.moonflower.etched.core;

import gg.moonflower.etched.api.record.PlayableRecord;
import gg.moonflower.etched.client.render.EtchedModelLayers;
import gg.moonflower.etched.client.render.JukeboxMinecartRenderer;
import gg.moonflower.etched.client.render.item.AlbumCoverItemRenderer;
import gg.moonflower.etched.client.render.model.SeparateTransformsBakedModel;
import gg.moonflower.etched.client.screen.*;
import gg.moonflower.etched.common.component.DiscAppearanceComponent;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.common.item.BoomboxItem;
import gg.moonflower.etched.common.network.play.*;
import gg.moonflower.etched.common.network.play.handler.EtchedClientPlayPacketHandler;
import gg.moonflower.etched.core.registry.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.MinecartModel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.DyedItemColor;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class EtchedClient implements ClientModInitializer {

    private static final ResourceLocation BOOMBOX_MODEL_ID = Etched.etchedPath("item/boombox");
    private static final ResourceLocation BOOMBOX_PLAYING_MODEL_ID = Etched.etchedPath("item/boombox_playing");
    private static final ResourceLocation BOOMBOX_GUI_MODEL_ID = Etched.etchedPath("item/boombox_gui");
    private static final ResourceLocation BOOMBOX_IN_HAND_MODEL_ID = Etched.etchedPath("item/boombox_in_hand");
    private static final ResourceLocation BOOMBOX_IN_HAND_PLAYING_MODEL_ID = Etched.etchedPath("item/boombox_in_hand_playing");

    @Override
    public void onInitializeClient() {
        registerClientReceivers();
        registerItemProperties();
        registerScreens();
        registerRenderers();
        registerReloadListeners();
        registerCustomModels();
        registerItemColors();
        registerTooltips();

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Etched.SERVER_CONFIG.resetSynced());

        if (FabricLoader.getInstance().isDevelopmentEnvironment() && Boolean.getBoolean("etched.auditMixins")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                Etched.LOGGER.info("[SelfTest] Running MixinEnvironment.getCurrentEnvironment().audit() on CLIENT...");
                MixinEnvironment.getCurrentEnvironment().audit();
                Etched.LOGGER.info("[SelfTest] Mixin audit PASSED on CLIENT!");
            });
        }

        Etched.LOGGER.info("Etched Client (Fabric 1.21.1) initialized.");
    }

    private static void registerClientReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(ClientboundSyncConfigPacket.TYPE, (pkt, ctx) ->
                ctx.client().execute(() -> EtchedClientPlayPacketHandler.handleSyncConfig(pkt)));
        ClientPlayNetworking.registerGlobalReceiver(ClientboundInvalidEtchUrlPacket.TYPE, (pkt, ctx) ->
                ctx.client().execute(() -> EtchedClientPlayPacketHandler.handleSetInvalidEtch(pkt)));
        ClientPlayNetworking.registerGlobalReceiver(ClientboundPlayBlockMusicPacket.TYPE, (pkt, ctx) ->
                ctx.client().execute(() -> EtchedClientPlayPacketHandler.handlePlayBlockMusicPacket(pkt)));
        ClientPlayNetworking.registerGlobalReceiver(ClientboundPlayEntityMusicPacket.TYPE, (pkt, ctx) ->
                ctx.client().execute(() -> EtchedClientPlayPacketHandler.handlePlayEntityMusicPacket(pkt)));
        ClientPlayNetworking.registerGlobalReceiver(SetAlbumJukeboxTrackPacket.TYPE, (pkt, ctx) ->
                ctx.client().execute(() -> EtchedClientPlayPacketHandler.handleSetAlbumJukeboxTrack(pkt)));
        ClientPlayNetworking.registerGlobalReceiver(SetUrlPacket.TYPE, (pkt, ctx) ->
                ctx.client().execute(() -> EtchedClientPlayPacketHandler.handleSetUrl(pkt)));
    }

    private static void registerItemProperties() {
        ItemProperties.register(EtchedItems.BOOMBOX, Etched.etchedPath("playing"), (stack, level, entity, i) -> {
            InteractionHand hand = entity != null ? BoomboxItem.getPlayingHand(entity) : null;
            return hand != null && stack == entity.getItemInHand(hand) ? 1 : 0;
        });
        ItemProperties.register(EtchedItems.ETCHED_MUSIC_DISC, Etched.etchedPath("pattern"), (stack, level, entity, i) -> {
            DiscAppearanceComponent discAppearance = stack.get(EtchedComponents.DISC_APPEARANCE);
            if (discAppearance != null) {
                return discAppearance.pattern().ordinal();
            }
            return 0.0F;
        });
    }

    private static void registerScreens() {
        MenuScreens.register(EtchedMenus.ETCHING_MENU, EtchingScreen::new);
        MenuScreens.register(EtchedMenus.ALBUM_JUKEBOX_MENU, AlbumJukeboxScreen::new);
        MenuScreens.register(EtchedMenus.BOOMBOX_MENU, BoomboxScreen::new);
        MenuScreens.register(EtchedMenus.ALBUM_COVER_MENU, AlbumCoverScreen::new);
        MenuScreens.register(EtchedMenus.RADIO_MENU, RadioScreen::new);
    }

    private static void registerRenderers() {
        BuiltinItemRendererRegistry.INSTANCE.register(EtchedItems.ALBUM_COVER, AlbumCoverItemRenderer.INSTANCE::renderByItem);
        EntityRendererRegistry.register(EtchedEntities.JUKEBOX_MINECART, JukeboxMinecartRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(EtchedModelLayers.JUKEBOX_MINECART, MinecartModel::createBodyLayer);
    }

    private static void registerReloadListeners() {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(AlbumCoverItemRenderer.INSTANCE);
    }

    private static void registerCustomModels() {
        ModelLoadingPlugin.register(ctx -> {
            ctx.addModels(
                    BOOMBOX_GUI_MODEL_ID,
                    BOOMBOX_IN_HAND_MODEL_ID,
                    BOOMBOX_IN_HAND_PLAYING_MODEL_ID,
                    AlbumCoverItemRenderer.BLANK_ALBUM_COVER.id(),
                    AlbumCoverItemRenderer.DEFAULT_ALBUM_COVER.id()
            );

            ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
            String folder = "models/" + AlbumCoverItemRenderer.FOLDER_NAME;
            for (ResourceLocation location : resourceManager.listResources(folder, name -> name.getPath().endsWith(".json")).keySet()) {
                ctx.addModels(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath().substring(7, location.getPath().length() - 5)));
            }

            ctx.modifyModelAfterBake().register((model, context) -> {
                ResourceLocation id = context.resourceId();
                if (BOOMBOX_MODEL_ID.equals(id) || BOOMBOX_PLAYING_MODEL_ID.equals(id)) {
                    BakedModel guiModel = context.baker().bake(BOOMBOX_GUI_MODEL_ID, BlockModelRotation.X0_Y0);
                    if (guiModel != null && model != null) {
                        return new SeparateTransformsBakedModel(model, guiModel);
                    }
                }
                return model;
            });
        });
    }

    private static void registerItemColors() {
        ColorProviderRegistry.ITEM.register((stack, index) -> {
            MusicLabelComponent label = stack.getOrDefault(EtchedComponents.MUSIC_LABEL, MusicLabelComponent.DEFAULT);
            if (index == 0) {
                return label.primaryColor();
            }
            if (index == 1) {
                return label.secondaryColor();
            }
            return -1;
        }, EtchedItems.MUSIC_LABEL);

        ColorProviderRegistry.ITEM.register((stack, index) -> index > 0 ? -1 : 0xFF000000 | DyedItemColor.getOrDefault(stack, 0x515151), EtchedItems.BLANK_MUSIC_DISC);

        ColorProviderRegistry.ITEM.register((stack, index) -> {
            DiscAppearanceComponent discAppearance = stack.getOrDefault(EtchedComponents.DISC_APPEARANCE, DiscAppearanceComponent.DEFAULT);
            if (index == 0) {
                return discAppearance.discColor();
            }
            if (discAppearance.pattern().isColorable()) {
                if (index == 1) {
                    return discAppearance.labelPrimaryColor();
                }
                if (discAppearance.pattern().isComplex() && index == 2) {
                    return discAppearance.labelSecondaryColor();
                }
            }
            return -1;
        }, EtchedItems.ETCHED_MUSIC_DISC);
    }

    private static void registerTooltips() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            stack.addToTooltip(EtchedComponents.ALBUM_COVER, context, lines::add, flag);
            stack.addToTooltip(EtchedComponents.MUSIC_LABEL, context, lines::add, flag);
            stack.addToTooltip(EtchedComponents.PLAYING_RECORD, context, lines::add, flag);
            PlayableRecord.addToTooltip(stack, context, lines::add);
            stack.addToTooltip(EtchedComponents.PAUSED, context, lines::add, flag);
        });
    }
}
