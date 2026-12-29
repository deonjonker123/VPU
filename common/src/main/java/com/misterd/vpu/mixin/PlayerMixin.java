package com.misterd.vpu.mixin;

import com.misterd.vpu.util.ElytraSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @ModifyVariable(method = "tryToStartFallFlying", at = @At("STORE"), ordinal = 0)
    private ItemStack vpu$takeOffWithElytraSlot(ItemStack chest) {
        return ElytraSlot.getFlying((Player) (Object) this, chest);
    }
}