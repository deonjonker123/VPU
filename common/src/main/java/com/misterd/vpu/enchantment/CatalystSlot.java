package com.misterd.vpu.enchantment;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CatalystSlot extends Slot {

    public CatalystSlot(Container container, int x, int y) {
        super(container, 0, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return Catalysts.find(stack).isPresent();
    }
}