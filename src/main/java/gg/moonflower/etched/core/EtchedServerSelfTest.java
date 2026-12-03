package gg.moonflower.etched.core;

import gg.moonflower.etched.api.sound.download.SoundSourceManager;
import gg.moonflower.etched.common.blockentity.AlbumJukeboxBlockEntity;
import gg.moonflower.etched.common.blockentity.RadioBlockEntity;
import gg.moonflower.etched.common.component.AlbumCoverComponent;
import gg.moonflower.etched.common.entity.MinecartJukebox;
import gg.moonflower.etched.common.recipe.MusicDiscCloningRecipe;
import gg.moonflower.etched.core.registry.*;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.net.Proxy;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Dev-only server verification runner (triggered via -Detched.auditMixins=true / -Detched.runSelfTest=true).
 */
public final class EtchedServerSelfTest {

    private EtchedServerSelfTest() {
    }

    public static void run(MinecraftServer server) {
        if (Boolean.getBoolean("etched.auditMixins")) {
            Etched.LOGGER.info("[SelfTest] Running MixinEnvironment.getCurrentEnvironment().audit() on SERVER...");
            MixinEnvironment.getCurrentEnvironment().audit();
            Etched.LOGGER.info("[SelfTest] Mixin audit PASSED on SERVER!");
        }

        if (!Boolean.getBoolean("etched.runSelfTest")) {
            return;
        }

        ServerLevel level = server.overworld();

        // 1. Check c:music_discs tag
        var tagOpt = BuiltInRegistries.ITEM.getTag(ConventionalItemTags.MUSIC_DISCS);
        int tagCount = tagOpt.map(t -> t.size()).orElse(0);
        boolean hasVanilla13 = tagOpt.map(t -> t.stream().anyMatch(h -> h.value() == Items.MUSIC_DISC_13)).orElse(false);
        boolean hasEtchedDisc = tagOpt.map(t -> t.stream().anyMatch(h -> h.value() == EtchedItems.ETCHED_MUSIC_DISC)).orElse(false);
        Etched.LOGGER.info("[SelfTest] c:music_discs count={} hasVanilla13={} hasEtchedDisc={}", tagCount, hasVanilla13, hasEtchedDisc);

        // 2. Test MusicDiscCloningRecipe (vanilla disc + etched disc + getRemainingItems)
        MusicDiscCloningRecipe cloneRecipe = new MusicDiscCloningRecipe(CraftingBookCategory.MISC);
        CraftingInput vanillaInput = CraftingInput.of(2, 1, List.of(new ItemStack(Items.MUSIC_DISC_13), new ItemStack(EtchedItems.BLANK_MUSIC_DISC)));
        boolean vanillaMatches = cloneRecipe.matches(vanillaInput, level);
        ItemStack vanillaResult = cloneRecipe.assemble(vanillaInput, server.registryAccess());
        NonNullList<ItemStack> vanillaRem = cloneRecipe.getRemainingItems(vanillaInput);
        Etched.LOGGER.info("[SelfTest] CloneVanilla: matches={} result={} rem0={} rem1={}",
                vanillaMatches, vanillaResult.getItem(), vanillaRem.get(0).getItem(), vanillaRem.get(1).isEmpty());

        CraftingInput etchedInput = CraftingInput.of(2, 1, List.of(new ItemStack(EtchedItems.ETCHED_MUSIC_DISC), new ItemStack(EtchedItems.BLANK_MUSIC_DISC)));
        boolean etchedMatches = cloneRecipe.matches(etchedInput, level);
        ItemStack etchedResult = cloneRecipe.assemble(etchedInput, server.registryAccess());
        NonNullList<ItemStack> etchedRem = cloneRecipe.getRemainingItems(etchedInput);
        Etched.LOGGER.info("[SelfTest] CloneEtched: matches={} result={} rem0={} rem1={}",
                etchedMatches, etchedResult.getItem(), etchedRem.get(0).getItem(), etchedRem.get(1).isEmpty());

        // 3. Test MinecartJukebox entity + drop item
        MinecartJukebox cart = new MinecartJukebox(level, 5.5, 100.0, 0.5);
        level.addFreshEntity(cart);
        Etched.LOGGER.info("[SelfTest] MinecartJukebox summoned id={} dropItem={}", cart.getId(), BuiltInRegistries.ITEM.getKey(cart.getDropItem()));
        cart.destroy(level.damageSources().generic());
        Etched.LOGGER.info("[SelfTest] MinecartJukebox destroyed removed={}", cart.isRemoved());

        // 4. Test Bard villager trades tiers 1..5
        Int2ObjectMap<VillagerTrades.ItemListing[]> bardTrades = VillagerTrades.TRADES.get(EtchedVillagers.BARD);
        if (bardTrades != null) {
            for (int tier = 1; tier <= 5; tier++) {
                VillagerTrades.ItemListing[] list = bardTrades.get(tier);
                Etched.LOGGER.info("[SelfTest] Bard tier {} trade count={}", tier, list != null ? list.length : 0);
            }
        }

        // 5. Verify all 10 items can be instantiated cleanly (Gate 3c /give parity)
        for (ResourceLocation itemId : BuiltInRegistries.ITEM.keySet().stream().filter(id -> Etched.MOD_ID.equals(id.getNamespace())).sorted().toList()) {
            ItemStack given = new ItemStack(BuiltInRegistries.ITEM.get(itemId));
            Etched.LOGGER.info("[SelfTest] GiveItem {} -> empty={} maxStack={}", itemId, given.isEmpty(), given.getMaxStackSize());
        }

        // 6. Test BE placement & persistence across restart
        BlockPos jukeboxPos = new BlockPos(0, 100, 0);
        BlockPos radioPos = new BlockPos(1, 100, 0);
        BlockPos tablePos = new BlockPos(2, 100, 0);
        BlockEntity existingJukebox = level.getBlockEntity(jukeboxPos);
        BlockEntity existingRadio = level.getBlockEntity(radioPos);
        if (existingJukebox instanceof AlbumJukeboxBlockEntity aj && existingRadio instanceof RadioBlockEntity rb) {
            Etched.LOGGER.info("[SelfTest] RELOADED AlbumJukebox NBT: {}", aj.saveWithFullMetadata(server.registryAccess()));
            Etched.LOGGER.info("[SelfTest] RELOADED Radio NBT: {}", rb.saveWithFullMetadata(server.registryAccess()));
        } else {
            level.setBlock(jukeboxPos, EtchedBlocks.ALBUM_JUKEBOX.defaultBlockState(), 3);
            if (level.getBlockEntity(jukeboxPos) instanceof AlbumJukeboxBlockEntity aj) {
                aj.setItem(0, new ItemStack(Items.MUSIC_DISC_13));
                Etched.LOGGER.info("[SelfTest] SAVED AlbumJukebox NBT: {}", aj.saveWithFullMetadata(server.registryAccess()));
            }
            level.setBlock(radioPos, EtchedBlocks.RADIO.defaultBlockState(), 3);
            if (level.getBlockEntity(radioPos) instanceof RadioBlockEntity rb) {
                rb.setUrl("https://example.com/test.ogg");
                Etched.LOGGER.info("[SelfTest] SAVED Radio NBT: {}", rb.saveWithFullMetadata(server.registryAccess()));
            }
            level.setBlock(tablePos, EtchedBlocks.ETCHING_TABLE.defaultBlockState(), 3);
            Etched.LOGGER.info("[SelfTest] Placed EtchingTable state={}", level.getBlockState(tablePos));
        }

        // 7. Test AlbumCover component + invalid URL graceful failure
        ItemStack cover = new ItemStack(EtchedItems.ALBUM_COVER);
        AlbumCoverComponent.Builder b = AlbumCoverComponent.builder();
        b.insert(new ItemStack(Items.MUSIC_DISC_13));
        cover.set(EtchedComponents.ALBUM_COVER, b.build());
        Etched.LOGGER.info("[SelfTest] AlbumCover hasCover={}", !cover.get(EtchedComponents.ALBUM_COVER).getCoverStack().isEmpty());

        try {
            SoundSourceManager.resolveTracks("https://invalid.nonexistent.example/track", null, Proxy.NO_PROXY).get(3, TimeUnit.SECONDS);
        } catch (Exception e) {
            Etched.LOGGER.info("[SelfTest] Invalid URL handled gracefully: {}", e.getClass().getSimpleName());
        }
    }
}
