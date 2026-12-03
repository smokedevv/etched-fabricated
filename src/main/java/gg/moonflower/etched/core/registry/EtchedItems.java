package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.component.DiscAppearanceComponent;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.common.item.AlbumCoverItem;
import gg.moonflower.etched.common.item.BoomboxItem;
import gg.moonflower.etched.common.item.MinecartJukeboxItem;
import gg.moonflower.etched.common.item.MusicLabelItem;
import gg.moonflower.etched.core.Etched;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public class EtchedItems {

    public static final MusicLabelItem MUSIC_LABEL = register("music_label", new MusicLabelItem(new Item.Properties().component(EtchedComponents.MUSIC_LABEL, MusicLabelComponent.DEFAULT)));
    public static final Item BLANK_MUSIC_DISC = register("blank_music_disc", new Item(new Item.Properties()));
    public static final Item ETCHED_MUSIC_DISC = register("etched_music_disc", new Item(new Item.Properties().component(EtchedComponents.DISC_APPEARANCE, DiscAppearanceComponent.DEFAULT).stacksTo(1)));
    public static final MinecartJukeboxItem JUKEBOX_MINECART = register("jukebox_minecart", new MinecartJukeboxItem(new Item.Properties().stacksTo(1)));
    public static final BoomboxItem BOOMBOX = register("boombox", new BoomboxItem(new Item.Properties().stacksTo(1)));
    public static final AlbumCoverItem ALBUM_COVER = register("album_cover", new AlbumCoverItem(new Item.Properties().stacksTo(1)));

    private static <T extends Item> T register(String id, T item) {
        return Registry.register(BuiltInRegistries.ITEM, Etched.etchedPath(id), item);
    }

    public static void init() {
    }
}
