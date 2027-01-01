package com.misterd.vpu.mixin;

import com.misterd.vpu.event.FenceJump;
import com.misterd.vpu.event.LadderSpeed;
import com.misterd.vpu.util.ElytraSlot;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    protected boolean jumping;

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void vpu$jumpOverFences(CallbackInfo ci) {
        if ((Object) this instanceof Player player) FenceJump.onJump(player);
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

    @Redirect(method = {"canGlide", "updateFallFlying"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack vpu$glideWithElytraSlot(LivingEntity wearer, EquipmentSlot slot) {
        ItemStack stack = wearer.getItemBySlot(slot);
        return slot == EquipmentSlot.CHEST ? ElytraSlot.getFlying(wearer, stack) : stack;
    }

    @ModifyVariable(method = "updateFallFlying", at = @At("STORE"), ordinal = 0)
    private List<EquipmentSlot> vpu$damageElytraSlot(List<EquipmentSlot> slots) {
        if (!slots.isEmpty()) return slots;
        LivingEntity wearer = (LivingEntity) (Object) this;
        ItemStack elytra = ElytraSlot.getFlying(wearer, wearer.getItemBySlot(EquipmentSlot.CHEST));
        return LivingEntity.canGlideUsing(elytra, EquipmentSlot.CHEST) ? List.of(EquipmentSlot.CHEST) : slots;
    }
}
