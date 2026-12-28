package com.misterd.vpu.util;

import net.minecraft.world.item.ItemStack;

public interface ItemSlot {

    ItemStack get();

    boolean set(ItemStack stack);

    boolean dropsOnDeath();
}