package gg.moonflower.etched.core.mixin;

import gg.moonflower.etched.common.component.AlbumCoverComponent;
import gg.moonflower.etched.core.registry.EtchedComponents;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public class GrindstoneMenuMixin {

    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void etched$computeAlbumCoverResult(ItemStack top, ItemStack bottom, CallbackInfoReturnable<ItemStack> cir) {
        if (top.isEmpty() == bottom.isEmpty()) {
            return;
        }

        ItemStack stack = top.isEmpty() ? bottom : top;
        AlbumCoverComponent albumCover = stack.get(EtchedComponents.ALBUM_COVER);
        if (albumCover != null && !albumCover.getCoverStack().isEmpty()) {
            ItemStack result = stack.copyWithCount(1);
            result.set(EtchedComponents.ALBUM_COVER, albumCover.toBuilder().setCoverStack(ItemStack.EMPTY).build());
            cir.setReturnValue(result);
        }
    }
}
