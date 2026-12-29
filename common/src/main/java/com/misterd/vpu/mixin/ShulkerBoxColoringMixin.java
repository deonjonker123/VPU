package com.misterd.vpu.mixin;

import com.misterd.vpu.block.VPUShulkerBlocks;
import com.misterd.vpu.block.custom.ReinforcedShulkerBoxBlock;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShulkerBoxColoring;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShulkerBoxColoring.class)
public abstract class ShulkerBoxColoringMixin {

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true)
    private void vpu$dyeReinforcedShulkerBox(CraftingInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        for (ItemStack stack : input.items()) {
            if (Block.byItem(stack.getItem()) instanceof ReinforcedShulkerBoxBlock) {
                DyeColor color = ShulkerBoxBlock.getColorFromItem(cir.getReturnValue().getItem());
                cir.setReturnValue(stack.transmuteCopy(VPUShulkerBlocks.byColor(color), 1));
                return;
            }
        }
    }
}