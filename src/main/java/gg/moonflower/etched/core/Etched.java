package gg.moonflower.etched.core;

import com.mojang.logging.LogUtils;
import gg.moonflower.etched.api.sound.download.SoundSourceManager;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.common.network.EtchedMessages;
import gg.moonflower.etched.common.sound.download.BandcampSource;
import gg.moonflower.etched.common.sound.download.SoundCloudSource;
import gg.moonflower.etched.core.registry.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;

public class Etched implements ModInitializer {

    public static final boolean SOPHSTICATED_CORE_LOADED = false;
    public static final String MOD_ID = "etched";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final EtchedConfig.Client CLIENT_CONFIG = new EtchedConfig.Client();
    public static final EtchedConfig.Server SERVER_CONFIG = new EtchedConfig.Server();

    @Override
    public void onInitialize() {
        SERVER_CONFIG.load();
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            CLIENT_CONFIG.load();
        }

        EtchedComponents.init();
        EtchedSounds.init();
        EtchedBlocks.init();
        EtchedItems.init();
        EtchedEntities.init();
        EtchedMenus.init();
        EtchedRecipes.init();
        EtchedVillagers.init();
        EtchedMessages.init();

        registerItemGroups();
        registerCauldronInteractions();

        SoundSourceManager.registerSource(new SoundCloudSource());
        SoundSourceManager.registerSource(new BandcampSource());

        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            logRegisteredEtchedIds();
            ServerLifecycleEvents.SERVER_STARTED.register(EtchedServerSelfTest::run);
        }

        LOGGER.info("Etched (Fabric 1.21.1) initialized.");
    }

    private static void logRegisteredEtchedIds() {
        logRegistry("block", BuiltInRegistries.BLOCK);
        logRegistry("item", BuiltInRegistries.ITEM);
        logRegistry("block_entity_type", BuiltInRegistries.BLOCK_ENTITY_TYPE);
        logRegistry("entity_type", BuiltInRegistries.ENTITY_TYPE);
        logRegistry("menu", BuiltInRegistries.MENU);
        logRegistry("recipe_serializer", BuiltInRegistries.RECIPE_SERIALIZER);
        logRegistry("sound_event", BuiltInRegistries.SOUND_EVENT);
        logRegistry("data_component_type", BuiltInRegistries.DATA_COMPONENT_TYPE);
        logRegistry("point_of_interest_type", BuiltInRegistries.POINT_OF_INTEREST_TYPE);
        logRegistry("villager_profession", BuiltInRegistries.VILLAGER_PROFESSION);
    }

    private static void logRegistry(String name, Registry<?> registry) {
        List<String> ids = registry.keySet().stream()
                .filter(id -> MOD_ID.equals(id.getNamespace()))
                .map(ResourceLocation::toString)
                .sorted()
                .toList();
        LOGGER.info("[RegistryAudit] {} ({}): {}", name, ids.size(), String.join(", ", ids));
    }

    private static void registerItemGroups() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(EtchedItems.MUSIC_LABEL);
            entries.accept(EtchedItems.BLANK_MUSIC_DISC);
            entries.accept(EtchedItems.BOOMBOX);
            entries.accept(EtchedItems.ALBUM_COVER);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> {
            entries.accept(EtchedItems.JUKEBOX_MINECART);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            entries.accept(EtchedBlocks.ETCHING_TABLE);
            entries.accept(EtchedBlocks.ALBUM_JUKEBOX);
            entries.accept(EtchedBlocks.RADIO);
        });
    }

    private static void registerCauldronInteractions() {
        Map<Item, CauldronInteraction> map = CauldronInteraction.WATER.map();
        map.put(EtchedItems.BLANK_MUSIC_DISC, CauldronInteraction.DYED_ITEM);
        map.put(EtchedItems.MUSIC_LABEL, (state, level, pos, player, hand, stack) -> {
            MusicLabelComponent label = stack.get(EtchedComponents.MUSIC_LABEL);
            if (label == null || !label.isColored()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            if (!level.isClientSide()) {
                ItemStack newStack = stack.copy();
                newStack.set(EtchedComponents.MUSIC_LABEL, label.withColor(-1, -1));
                player.setItemInHand(hand, newStack);
                player.awardStat(Stats.CLEAN_ARMOR);
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        });
    }

    public static ResourceLocation etchedPath(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
