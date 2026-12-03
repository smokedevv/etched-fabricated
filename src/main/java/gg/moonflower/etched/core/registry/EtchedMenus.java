package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.menu.*;
import gg.moonflower.etched.core.Etched;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class EtchedMenus {

    public static final MenuType<EtchingMenu> ETCHING_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Etched.etchedPath("etching_table"),
            new MenuType<>(EtchingMenu::new, FeatureFlags.VANILLA_SET)
    );
    public static final ExtendedScreenHandlerType<AlbumJukeboxMenu, BlockPos> ALBUM_JUKEBOX_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Etched.etchedPath("album_jukebox"),
            new ExtendedScreenHandlerType<>(AlbumJukeboxMenu::new, BlockPos.STREAM_CODEC)
    );
    public static final MenuType<BoomboxMenu> BOOMBOX_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Etched.etchedPath("boombox"),
            new MenuType<>(BoomboxMenu::new, FeatureFlags.VANILLA_SET)
    );
    public static final MenuType<AlbumCoverMenu> ALBUM_COVER_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Etched.etchedPath("album_cover"),
            new MenuType<>(AlbumCoverMenu::new, FeatureFlags.VANILLA_SET)
    );
    public static final ExtendedScreenHandlerType<RadioMenu, String> RADIO_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Etched.etchedPath("radio"),
            new ExtendedScreenHandlerType<>((id, inv, url) -> new RadioMenu(id, url), ByteBufCodecs.STRING_UTF8)
    );

    public static void init() {
    }
}
