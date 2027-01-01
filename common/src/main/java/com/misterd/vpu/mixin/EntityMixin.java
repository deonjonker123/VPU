package com.misterd.vpu.mixin;

import com.misterd.vpu.entity.LavaBoat;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Shadow
    public abstract Entity getVehicle();

    @Inject(method = {"lavaIgnite", "lavaHurt"}, at = @At("HEAD"), cancellable = true)
    private void vpu$cancelLavaDamage(CallbackInfo ci) {
        if (getVehicle() instanceof LavaBoat) ci.cancel();
    }

    @Inject(method = "isInLava", at = @At("HEAD"), cancellable = true)
    private void vpu$ignoreLavaWhileRiding(CallbackInfoReturnable<Boolean> cir) {
        if (getVehicle() instanceof LavaBoat) cir.setReturnValue(false);
    }
}