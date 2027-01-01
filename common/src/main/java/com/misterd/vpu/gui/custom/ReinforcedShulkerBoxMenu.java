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

    private static final int COLUMNS = 9;
    private static final int ROWS = ReinforcedShulkerBoxBlockEntity.SLOT_COUNT / COLUMNS;
    private static final int SLOT_SIZE = 18;
    private static final int SLOTS_X = 8;
    private static final int STORAGE_Y = 19;
    private static final int INVENTORY_Y = 142;
    private static final int HOTBAR_Y = 201;

    public ReinforcedShulkerBoxMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(ReinforcedShulkerBoxBlockEntity.SLOT_COUNT));
    }

    public ReinforcedShulkerBoxMenu(int containerId, Inventory inventory, Container container) {
        super(VPUMenuTypes.REINFORCED_SHULKER_BOX_MENU.value(), containerId, inventory, container, ROWS);
    }

    @Override
    protected Slot addSlot(Slot slot) {
        int index = slot.getContainerSlot();
        int x = SLOTS_X + index % COLUMNS * SLOT_SIZE;
        int row = index / COLUMNS;

        if (!(slot.container instanceof Inventory)) {
            return super.addSlot(new ShulkerBoxSlot(slot.container, index, x, STORAGE_Y + row * SLOT_SIZE));
        }
        int y = row == 0 ? HOTBAR_Y : INVENTORY_Y + (row - 1) * SLOT_SIZE;
        return super.addSlot(new Slot(slot.container, index, x, y));
    }
}
