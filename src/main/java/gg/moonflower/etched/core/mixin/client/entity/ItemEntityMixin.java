package gg.moonflower.etched.core.mixin.client.entity;

import gg.moonflower.etched.common.item.BoomboxItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reproduces NeoForge's ItemEntity#tick patch (ItemEntity.java:132):
 * {@code if (getItem().onEntityItemUpdate(this)) return;}
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {

    @Shadow
    public abstract ItemStack getItem();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void etched$onEntityItemUpdate(CallbackInfo ci) {
        ItemStack stack = this.getItem();
        if (stack.getItem() instanceof BoomboxItem boombox) {
            if (boombox.onEntityItemUpdate(stack, (ItemEntity) (Object) this)) {
                ci.cancel();
            }
        }
    }
}
