package gg.moonflower.etched.core.mixin.client.render;

import gg.moonflower.etched.client.render.model.SeparateTransformsBakedModel;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private BakedModel etched$applySeparateTransforms(BakedModel model, ItemStack stack, ItemDisplayContext displayContext) {
        if (model instanceof SeparateTransformsBakedModel separate) {
            return separate.resolveForPerspective(displayContext);
        }
        return model;
    }
}
