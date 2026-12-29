package com.misterd.vpu.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public class StackSizes {
    public static final int EMPTY_SHULKER_BOX = 16;

    public static boolean isEmptyShulkerBox(ItemStack stack) {
        if (!(Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock)) return false;
        if (stack.has(DataComponents.CONTAINER_LOOT) || stack.has(DataComponents.BLOCK_ENTITY_DATA)) return false;
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).equals(ItemContainerContents.EMPTY);
    }
}