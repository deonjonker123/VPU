package com.misterd.vpu.gui.custom;

import com.misterd.vpu.gui.VPUMenuTypes;
import com.misterd.vpu.mixin.SlotAccessor;
import com.misterd.vpu.util.ChestTier;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;

public class TieredChestMenu extends ChestMenu {

    public static final int SLOT_SIZE = 18;
    public static final int STORAGE_Y = 19;

    private static final int MAIN_INVENTORY_SIZE = 27;
    private static final int PLAYER_INVENTORY_SIZE = 36;
    private static final int HOTBAR_OFFSET = 59;

    private int visibleRows = getRowCount();
    private int scrollRow;

    public TieredChestMenu(int containerId, Inventory inventory, int rows) {
        this(containerId, inventory, new SimpleContainer(rows * ChestTier.COLUMNS));
    }

    public TieredChestMenu(int containerId, Inventory inventory, Container container) {
        super(VPUMenuTypes.TIERED_CHEST_MENU.value(), containerId, inventory, container, container.getContainerSize() / ChestTier.COLUMNS);
    }

    @Override
    protected Slot addSlot(Slot slot) {
        if (slot.container instanceof Inventory) return super.addSlot(slot);
        return super.addSlot(new StorageSlot(slot.container, slot.getContainerSlot(), slot.x, slot.y));
    }

    public int getScrollRow() {
        return scrollRow;
    }

    public int getHiddenRows() {
        return getRowCount() - visibleRows;
    }

    public void setLayout(int visibleRows, int inventoryY) {
        this.visibleRows = Mth.clamp(visibleRows, 1, getRowCount());
        int storageSlots = getRowCount() * ChestTier.COLUMNS;
        for (int i = 0; i < PLAYER_INVENTORY_SIZE; i++) {
            int y = i < MAIN_INVENTORY_SIZE ? inventoryY + i / 9 * SLOT_SIZE : inventoryY + HOTBAR_OFFSET;
            setSlotY(slots.get(storageSlots + i), y);
        }
        setScrollRow(scrollRow);
    }

    public void setScrollRow(int row) {
        scrollRow = Mth.clamp(row, 0, getHiddenRows());
        for (int i = 0; i < getRowCount() * ChestTier.COLUMNS; i++) {
            StorageSlot slot = (StorageSlot) slots.get(i);
            int visibleRow = i / ChestTier.COLUMNS - scrollRow;
            slot.visible = visibleRow >= 0 && visibleRow < visibleRows;
            setSlotY(slot, STORAGE_Y + visibleRow * SLOT_SIZE);
        }
    }

    private static void setSlotY(Slot slot, int y) {
        ((SlotAccessor) slot).vpu$setY(y);
    }

    private static class StorageSlot extends Slot {

        private boolean visible = true;

        private StorageSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean isActive() {
            return visible;
        }
    }
}