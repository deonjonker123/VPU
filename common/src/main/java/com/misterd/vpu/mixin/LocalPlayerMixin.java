package com.misterd.vpu.mixin;

import com.misterd.vpu.util.ElytraSlot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @ModifyVariable(method = "aiStep", at = @At("STORE"), ordinal = 0)
    private ItemStack vpu$takeOffWithElytraSlot(ItemStack chest) {
        return ElytraSlot.getFlying((LocalPlayer) (Object) this, chest);
    }
}