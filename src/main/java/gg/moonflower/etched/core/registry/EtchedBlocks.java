package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.block.AlbumJukeboxBlock;
import gg.moonflower.etched.common.block.EtchingTableBlock;
import gg.moonflower.etched.common.block.RadioBlock;
import gg.moonflower.etched.common.blockentity.AlbumJukeboxBlockEntity;
import gg.moonflower.etched.common.blockentity.RadioBlockEntity;
import gg.moonflower.etched.common.item.PortalRadioItem;
import gg.moonflower.etched.core.Etched;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;

public class EtchedBlocks {

    public static final Block ETCHING_TABLE = registerWithItem("etching_table", new EtchingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(2.5F).sound(SoundType.WOOD)), new Item.Properties());
    public static final Block ALBUM_JUKEBOX = registerWithItem("album_jukebox", new AlbumJukeboxBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JUKEBOX)), new Item.Properties());
    public static final Block RADIO = registerWithItem("radio", new RadioBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JUKEBOX).noOcclusion()), new Item.Properties());
    public static final Item PORTAL_RADIO_ITEM = Registry.register(BuiltInRegistries.ITEM, Etched.etchedPath("portal_radio"), new PortalRadioItem(RADIO, new Item.Properties()));

    public static final BlockEntityType<AlbumJukeboxBlockEntity> ALBUM_JUKEBOX_BE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Etched.etchedPath("album_jukebox"),
            BlockEntityType.Builder.of(AlbumJukeboxBlockEntity::new, ALBUM_JUKEBOX).build(null)
    );
    public static final BlockEntityType<RadioBlockEntity> RADIO_BE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Etched.etchedPath("radio"),
            BlockEntityType.Builder.of(RadioBlockEntity::new, RADIO).build(null)
    );

    private static <R extends Block> R registerWithItem(String id, R block, Item.Properties properties) {
        return registerWithItem(id, block, object -> new BlockItem(object, properties));
    }

    private static <R extends Block> R registerWithItem(String id, R block, Function<R, Item> itemFactory) {
        R registered = Registry.register(BuiltInRegistries.BLOCK, Etched.etchedPath(id), block);
        Registry.register(BuiltInRegistries.ITEM, Etched.etchedPath(id), itemFactory.apply(registered));
        return registered;
    }

    public static void init() {
    }
}
