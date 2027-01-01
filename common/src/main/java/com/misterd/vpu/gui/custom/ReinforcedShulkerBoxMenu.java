package com.misterd.vpu.gui.custom;

import com.misterd.vpu.blockentity.custom.ReinforcedShulkerBoxBlockEntity;
import com.misterd.vpu.gui.VPUMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.inventory.Slot;

public class ReinforcedShulkerBoxMenu extends ChestMenu {

    private static final int ROWS = ReinforcedShulkerBoxBlockEntity.SLOT_COUNT / 9;

    public ReinforcedShulkerBoxMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(ReinforcedShulkerBoxBlockEntity.SLOT_COUNT));
    }

    public ReinforcedShulkerBoxMenu(int containerId, Inventory inventory, Container container) {
        super(VPUMenuTypes.REINFORCED_SHULKER_BOX_MENU.value(), containerId, inventory, container, ROWS);
    }

    @Override
    protected Slot addSlot(Slot slot) {
        if (slot.container instanceof Inventory) return super.addSlot(slot);
        return super.addSlot(new ShulkerBoxSlot(slot.container, slot.getContainerSlot(), slot.x, slot.y));
    }
}
