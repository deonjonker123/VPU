package com.misterd.vpu.gui.custom;

import com.misterd.vpu.tag.VPUItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class KilnMenu extends FurnaceMenu {

    public KilnMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(containerId, playerInventory, container, data);
        Slot input = new Slot(container, INGREDIENT_SLOT, 56, 17, Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(VPUItemTags.KILN_SMELTABLES);
            }
        };
        input.index = INGREDIENT_SLOT;
        this.slots.set(INGREDIENT_SLOT, input);
    }

    @Override
    protected boolean canSmelt(ItemStack stack) {
        return stack.is(VPUItemTags.KILN_SMELTABLES) && super.canSmelt(stack);
    }
}