package com.misterd.vpu.gui.custom;

import com.misterd.vpu.blockentity.custom.ReinforcedShulkerBoxBlockEntity;
import com.misterd.vpu.gui.VPUMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.inventory.Slot;

public class ReinforcedShulkerBoxMenu extends ReinforcedChestMenu {

    public ReinforcedShulkerBoxMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(ReinforcedShulkerBoxBlockEntity.SLOT_COUNT));
    }

    public ReinforcedShulkerBoxMenu(int containerId, Inventory inventory, Container container) {
        super(VPUMenuTypes.REINFORCED_SHULKER_BOX_MENU.value(), containerId, inventory, container);
    }

    @Override
    protected Slot createStorageSlot(Container container, int index, int x, int y) {
        return new ShulkerBoxSlot(container, index, x, y);
    }
}