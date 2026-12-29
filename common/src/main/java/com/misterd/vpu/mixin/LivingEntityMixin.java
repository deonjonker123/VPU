package com.misterd.vpu.mixin;

import com.misterd.vpu.event.FenceJump;
import com.misterd.vpu.event.LadderSpeed;
import com.misterd.vpu.util.DeathTrip;
import com.misterd.vpu.util.ElytraSlot;
import com.misterd.vpu.util.Spirits;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    protected boolean jumping;

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void vpu$jumpOverFences(CallbackInfo ci) {
        if ((Object) this instanceof Player player) FenceJump.onJump(player);
    }

    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void vpu$leaveSpirit(ServerLevel level, DamageSource source, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) Spirits.onDeath(player);
    }

    @Inject(method = "canBeSeenAsEnemy", at = @At("HEAD"), cancellable = true)
    private void vpu$hideAfterDeathTrip(CallbackInfoReturnable<Boolean> cir) {
        if (DeathTrip.isProtected((LivingEntity) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "handleRelativeFrictionAndCalculateMovement", at = @At("RETURN"), cancellable = true)
    private void vpu$climbLaddersFaster(Vec3 deltaMovement, float friction, CallbackInfoReturnable<Vec3> cir) {
        if (!((Object) this instanceof Player player)) return;
        if (player.horizontalCollision || jumping) cir.setReturnValue(LadderSpeed.ascend(player, cir.getReturnValue()));
    }

    @Inject(method = "handleOnClimbable", at = @At("RETURN"), cancellable = true)
    private void vpu$descendLaddersFaster(Vec3 deltaMovement, CallbackInfoReturnable<Vec3> cir) {
        if ((Object) this instanceof Player player) cir.setReturnValue(LadderSpeed.descend(player, cir.getReturnValue()));
    }

    @ModifyVariable(method = "updateFallFlying", at = @At("STORE"), ordinal = 0)
    private ItemStack vpu$glideWithElytraSlot(ItemStack chest) {
        return ElytraSlot.getFlying((LivingEntity) (Object) this, chest);
    }
}