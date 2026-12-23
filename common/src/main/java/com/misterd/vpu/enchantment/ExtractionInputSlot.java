package com.misterd.vpu.enchantment;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ExtractionInputSlot extends Slot {

    private final Slot original;

    public ExtractionInputSlot(Slot original) {
        super(original.container, original.getContainerSlot(), original.x, original.y);
        this.original = original;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.is(Items.BOOK) || original.mayPlace(stack);
    }
}