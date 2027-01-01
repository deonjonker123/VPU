package com.misterd.vpu.mixin;

import com.misterd.vpu.util.PickaxeTorches;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "useOn", at = @At("RETURN"), cancellable = true)
    private void vpu$placeTorch(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue() != InteractionResult.PASS) return;

        InteractionResult result = PickaxeTorches.place((ItemStack) (Object) this, context);
        if (result != InteractionResult.PASS) cir.setReturnValue(result);
    }
}
