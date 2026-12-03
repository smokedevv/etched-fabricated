package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.recipe.MusicDiscCloningRecipe;
import gg.moonflower.etched.common.recipe.MusicLabelDyeRecipe;
import gg.moonflower.etched.common.recipe.MusicLabelMergeRecipe;
import gg.moonflower.etched.core.Etched;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public class EtchedRecipes {

    public static final SimpleCraftingRecipeSerializer<MusicLabelMergeRecipe> COMPLEX_MUSIC_LABEL = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            Etched.etchedPath("merge_music_label"),
            new SimpleCraftingRecipeSerializer<>(MusicLabelMergeRecipe::new)
    );
    public static final SimpleCraftingRecipeSerializer<MusicDiscCloningRecipe> CLONE_MUSIC_DISC = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            Etched.etchedPath("music_disc_cloning"),
            new SimpleCraftingRecipeSerializer<>(MusicDiscCloningRecipe::new)
    );
    public static final SimpleCraftingRecipeSerializer<MusicLabelDyeRecipe> DYE_MUSIC_LABEL = Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER,
            Etched.etchedPath("dye_music_label"),
            new SimpleCraftingRecipeSerializer<>(MusicLabelDyeRecipe::new)
    );

    public static void init() {
    }
}
