package gg.moonflower.etched.core.mixin;

import gg.moonflower.etched.core.registry.EtchedBlocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Shadow
    public abstract Level level();

    @Shadow
    public abstract boolean isRemoved();

    @Inject(method = "changeDimension", at = @At("HEAD"))
    private void etched$warpRadioToPortalRadio(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
        if (!(this.level() instanceof ServerLevel) || this.isRemoved()) {
            return;
        }
        if ((Object) this instanceof ItemEntity entity && transition.newLevel().dimension() == Level.NETHER) {
            ItemStack oldStack = entity.getItem();
            if (oldStack.getItem() != EtchedBlocks.RADIO.asItem()) {
                return;
            }

            ItemStack newStack = new ItemStack(EtchedBlocks.PORTAL_RADIO_ITEM, oldStack.getCount());
            newStack.applyComponents(oldStack.getComponents());
            entity.setItem(newStack);
        }
    }
}
