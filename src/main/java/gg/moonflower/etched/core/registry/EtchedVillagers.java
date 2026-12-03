package gg.moonflower.etched.core.registry;

import com.google.common.collect.ImmutableSet;
import gg.moonflower.etched.core.Etched;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EtchedVillagers {

    public static final ResourceKey<PoiType> BARD_POI_KEY = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Etched.etchedPath("bard"));
    public static final PoiType BARD_POI = PointOfInterestHelper.register(Etched.etchedPath("bard"), 1, 1, Blocks.NOTE_BLOCK);
    public static final VillagerProfession BARD = Registry.register(
            BuiltInRegistries.VILLAGER_PROFESSION,
            Etched.etchedPath("bard"),
            new VillagerProfession(Etched.MOD_ID + ":bard", poi -> poi.is(BARD_POI_KEY), poi -> poi.is(BARD_POI_KEY), ImmutableSet.of(), ImmutableSet.of(), null)
    );

    private static boolean discTradesRegistered = false;

    public static void init() {
        registerStaticTrades();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> registerTier5DiscTrades());
    }

    private static void registerStaticTrades() {
        TradeOfferHelper.registerVillagerOffers(BARD, 1, factories -> {
            factories.add(trade(Items.MUSIC_DISC_13, 8, 1, 4, 20, true));
            factories.add(trade(Items.MUSIC_DISC_11, 8, 1, 4, 20, true));
            factories.add(trade(Items.MUSIC_DISC_CAT, 8, 1, 4, 20, true));
            factories.add(trade(Items.MUSIC_DISC_OTHERSIDE, 8, 1, 4, 20, true));
            factories.add(trade(Items.NOTE_BLOCK, 1, 2, 16, 2, true));
            factories.add(trade(EtchedItems.MUSIC_LABEL, 4, 2, 16, 1, false));
        });

        TradeOfferHelper.registerVillagerOffers(BARD, 2, factories -> {
            factories.add(trade(EtchedItems.BLANK_MUSIC_DISC, 28, 2, 12, 15, false));
            factories.add(trade(EtchedBlocks.ETCHING_TABLE, 32, 1, 8, 15, false));
        });

        TradeOfferHelper.registerVillagerOffers(BARD, 3, factories -> {
            factories.add(trade(Blocks.CLAY, 6, 1, 16, 2, false));
            factories.add(trade(Blocks.HAY_BLOCK, 12, 1, 8, 2, false));
            factories.add(trade(Blocks.WHITE_WOOL, 8, 1, 32, 4, false));
            factories.add(trade(Blocks.BONE_BLOCK, 24, 1, 8, 4, false));
            factories.add(trade(Blocks.PACKED_ICE, 36, 1, 4, 8, false));
            factories.add(trade(Blocks.GOLD_BLOCK, 48, 1, 2, 10, false));
            // Upstream adds JUKEBOX to tier3
            factories.add(trade(Items.JUKEBOX, 26, 1, 4, 30, false));
        });

        TradeOfferHelper.registerVillagerOffers(BARD, 4, factories -> {
            factories.add(trade(EtchedItems.JUKEBOX_MINECART, 28, 1, 4, 30, false));
            factories.add(trade(EtchedBlocks.ALBUM_JUKEBOX, 30, 1, 4, 30, false));
        });

        TradeOfferHelper.registerVillagerOffers(BARD, 5, factories -> {
            factories.add(trade(Items.DIAMOND, 8, 1, 8, 40, true));
            factories.add(trade(Items.AMETHYST_SHARD, 1, 8, 10, 40, true));
        });
    }

    private static void registerTier5DiscTrades() {
        if (discTradesRegistered) {
            return;
        }
        BuiltInRegistries.ITEM.getTag(ItemTags.CREEPER_DROP_MUSIC_DISCS).ifPresent(tag -> {
            Int2ObjectMap<VillagerTrades.ItemListing[]> bardTrades = VillagerTrades.TRADES.get(BARD);
            if (bardTrades == null) {
                return;
            }
            List<VillagerTrades.ItemListing> tier5 = new ArrayList<>();
            VillagerTrades.ItemListing[] existing = bardTrades.get(5);
            if (existing != null) {
                tier5.addAll(Arrays.asList(existing));
            }
            tag.stream().forEach(item -> tier5.add(trade(item.value(), 10, 1, 4, 40, true)));
            bardTrades.put(5, tier5.toArray(new VillagerTrades.ItemListing[0]));
            discTradesRegistered = true;
        });
    }

    private static VillagerTrades.ItemListing trade(ItemLike item, int emeralds, int itemCount, int maxUses, int xpGain, boolean sellToVillager) {
        return new ItemTrade(item, emeralds, itemCount, maxUses, xpGain, 0.05F, sellToVillager);
    }

    private static class ItemTrade implements VillagerTrades.ItemListing {

        private final ItemLike item;
        private final int emeralds;
        private final int itemCount;
        private final int maxUses;
        private final int xpGain;
        private final float priceMultiplier;
        private final boolean sellToVillager;

        private ItemTrade(ItemLike item, int emeralds, int itemCount, int maxUses, int xpGain, float priceMultiplier, boolean sellToVillager) {
            this.item = item;
            this.emeralds = emeralds;
            this.itemCount = itemCount;
            this.maxUses = maxUses;
            this.xpGain = xpGain;
            this.priceMultiplier = priceMultiplier;
            this.sellToVillager = sellToVillager;
        }

        @Override
        public MerchantOffer getOffer(Entity entity, RandomSource random) {
            if (this.sellToVillager) {
                ItemStack stack = new ItemStack(Items.EMERALD, this.emeralds);
                return new MerchantOffer(new ItemCost(this.item, this.itemCount), stack, this.maxUses, this.xpGain, this.priceMultiplier);
            } else {
                ItemStack stack = new ItemStack(this.item, this.itemCount);
                return new MerchantOffer(new ItemCost(Items.EMERALD, this.emeralds), stack, this.maxUses, this.xpGain, this.priceMultiplier);
            }
        }
    }
}
