package com.misterd.vpu.mixin;

import com.misterd.vpu.block.custom.ReinforcedShulkerBoxBlock;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapedRecipe.class)
public abstract class ShapedRecipeMixin {

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true)
    private void vpu$keepShulkerContents(CraftingInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (!(Block.byItem(result.getItem()) instanceof ReinforcedShulkerBoxBlock)) return;

        for (ItemStack stack : input.items()) {
            if (Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock) {
                cir.setReturnValue(stack.transmuteCopy(result.getItem(), 1));
                return;
            }
        }
    }
}