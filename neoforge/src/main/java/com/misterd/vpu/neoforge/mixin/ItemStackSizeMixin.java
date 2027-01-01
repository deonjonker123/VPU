package com.misterd.vpu.neoforge.mixin;

import com.misterd.vpu.util.StackSizes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public abstract class ItemStackSizeMixin {

    @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true)
    private void vpu$stackEmptyShulkerBoxes(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(StackSizes.getMaxStackSize((ItemStack) (Object) this, cir.getReturnValue()));
    }
}
