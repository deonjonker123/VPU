package com.misterd.vpu.fabric.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class PlayerEatMixin {

    @Redirect(method = "eat", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean vpu$dropBowlWhenFull(Inventory inventory, ItemStack bowl) {
        if (inventory.add(bowl)) return true;
        inventory.player.drop(bowl, false);
        return false;
    }
}