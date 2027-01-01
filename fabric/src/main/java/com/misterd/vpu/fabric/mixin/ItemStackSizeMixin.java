package com.misterd.vpu.fabric.mixin;

import com.misterd.vpu.util.StackSizes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public abstract class ItemStackSizeMixin implements ItemInstance {

    @Override
    public int getMaxStackSize() {
        ItemStack stack = (ItemStack) (Object) this;
        return StackSizes.getMaxStackSize(stack, stack.getOrDefault(DataComponents.MAX_STACK_SIZE, 1));
    }
}
