package gg.moonflower.etched.core.mixin;

import gg.moonflower.etched.common.component.AlbumCoverComponent;
import gg.moonflower.etched.common.item.AlbumCoverItem;
import gg.moonflower.etched.core.registry.EtchedComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
        "net.minecraft.world.inventory.GrindstoneMenu$2",
        "net.minecraft.world.inventory.GrindstoneMenu$3"
})
public class GrindstoneInputSlotMixin {

    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void etched$allowAlbumCover(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() instanceof AlbumCoverItem) {
            AlbumCoverComponent albumCover = stack.get(EtchedComponents.ALBUM_COVER);
            if (albumCover != null && albumCover.getCoverStack() != null) {
                cir.setReturnValue(true);
            }
        }
    }
}
