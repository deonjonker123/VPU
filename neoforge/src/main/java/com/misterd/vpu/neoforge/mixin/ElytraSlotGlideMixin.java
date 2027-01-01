package com.misterd.vpu.neoforge.mixin;

import com.misterd.vpu.util.ElytraSlot;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class ElytraSlotGlideMixin {

    @Inject(method = "canGlide(Z)Z", at = @At("RETURN"), cancellable = true)
    private void vpu$glideWithElytraSlot(boolean isNeoForgeConnection, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) return;

        LivingEntity wearer = (LivingEntity) (Object) this;
        if (wearer.onGround() || wearer.isPassenger() || wearer.hasEffect(MobEffects.LEVITATION)) return;

        ItemStack elytra = ElytraSlot.getFlying(wearer, wearer.getItemBySlot(EquipmentSlot.CHEST));
        if (LivingEntity.canGlideUsing(elytra, EquipmentSlot.CHEST)) cir.setReturnValue(true);
    }
}
