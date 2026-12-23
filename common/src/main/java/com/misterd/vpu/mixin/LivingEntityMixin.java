package com.misterd.vpu.mixin;

import com.misterd.vpu.event.FenceJump;
import com.misterd.vpu.event.Reaping;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void vpu$jumpOverFences(CallbackInfo ci) {
        if ((Object) this instanceof Player player) FenceJump.onJump(player);
    }

    @Inject(method = "dropFromLootTable", at = @At("TAIL"))
    private void vpu$dropSpawnEgg(DamageSource source, boolean hitByPlayer, CallbackInfo ci) {
        Reaping.onDropLoot((LivingEntity) (Object) this, source);
    }
}