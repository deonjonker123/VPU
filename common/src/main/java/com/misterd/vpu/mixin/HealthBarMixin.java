package com.misterd.vpu.mixin;

import com.misterd.vpu.client.HealthBars;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class HealthBarMixin {

    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void vpu$showHealthBar(DamageSource source, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.level().isClientSide) HealthBars.onDamage(entity, source);
    }
}