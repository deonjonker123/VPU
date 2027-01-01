package com.misterd.vpu.mixin;

import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SolidBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SolidBucketItem.class)
public abstract class SolidBucketItemMixin {

    @Redirect(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BucketItem;getEmptySuccessItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack vpu$keepRestOfStack(ItemStack stack, Player player) {
        if (stack.isEmpty() || player.hasInfiniteMaterials()) return BucketItem.getEmptySuccessItem(stack, player);

        ItemStack bucket = new ItemStack(Items.BUCKET);
        if (!player.getInventory().add(bucket)) player.drop(bucket, false, Prediction.PREDICTED);
        return stack;
    }
}