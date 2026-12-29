package com.misterd.vpu.gui.custom;

import com.misterd.vpu.blockentity.custom.ReinforcedChestBlockEntity;
import com.misterd.vpu.gui.VPUMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ReinforcedChestMenu extends ChestMenu {

    private static final int SLOT_SIZE = 18;
    private static final int STORAGE_X = 8;
    private static final int STORAGE_Y = 19;
    private static final int COLUMNS = 9;
    private static final int DOUBLE_COLUMNS = 13;

    private static final int INVENTORY_COLUMNS = 9;
    private static final int INVENTORY_SLOTS = 36;
    private static final int INVENTORY_X = 8;
    private static final int INVENTORY_Y = 142;
    private static final int HOTBAR_Y = 201;
    private static final int DOUBLE_INVENTORY_X = 44;
    private static final int DOUBLE_INVENTORY_Y = 167;
    private static final int DOUBLE_HOTBAR_Y = 226;

    public ReinforcedChestMenu(int containerId, Inventory inventory, int slotCount) {
        this(containerId, inventory, new SimpleContainer(slotCount));
    }

    public ReinforcedChestMenu(int containerId, Inventory inventory, Container container) {
        this(VPUMenuTypes.REINFORCED_CHEST_MENU.value(), containerId, inventory, container);
    }

    protected ReinforcedChestMenu(MenuType<?> type, int containerId, Inventory inventory, Container container) {
        super(type, containerId, inventory, container, container.getContainerSize() / INVENTORY_COLUMNS);
    }

    public boolean isDouble() {
        return getContainer().getContainerSize() > ReinforcedChestBlockEntity.SLOT_COUNT;
    }

    private int getStorageSlots() {
        return slots.size() - INVENTORY_SLOTS;
    }

    protected Slot createStorageSlot(Container container, int index, int x, int y) {
        return new Slot(container, index, x, y);
    }

    @Override
    protected Slot addSlot(Slot slot) {
        if (!(slot.container instanceof Inventory)) return addStorageSlot(slot.getContainerSlot());

        while (slots.size() < getContainer().getContainerSize()) addStorageSlot(slots.size());
        return addInventorySlot(slot.container, slot.getContainerSlot());
    }

    private Slot addStorageSlot(int index) {
        int columns = isDouble() ? DOUBLE_COLUMNS : COLUMNS;
        int x = STORAGE_X + index % columns * SLOT_SIZE;
        int y = STORAGE_Y + index / columns * SLOT_SIZE;
        return super.addSlot(createStorageSlot(getContainer(), index, x, y));
    }

    private Slot addInventorySlot(Container inventory, int index) {
        int inventoryX = isDouble() ? DOUBLE_INVENTORY_X : INVENTORY_X;
        int inventoryY = isDouble() ? DOUBLE_INVENTORY_Y : INVENTORY_Y;
        int hotbarY = isDouble() ? DOUBLE_HOTBAR_Y : HOTBAR_Y;

        int x = inventoryX + index % INVENTORY_COLUMNS * SLOT_SIZE;
        int y = index < INVENTORY_COLUMNS ? hotbarY : inventoryY + (index / INVENTORY_COLUMNS - 1) * SLOT_SIZE;
        return super.addSlot(new Slot(inventory, index, x, y));
    }

    @Override
    public boolean stillValid(Player player) {
        return super.stillValid(player) && getContainer().getContainerSize() == getStorageSlots();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int storageSlots = getStorageSlots();
        boolean moved = index < storageSlots
                ? moveItemStackTo(stack, storageSlots, slots.size(), true)
                : moveItemStackTo(stack, 0, storageSlots, false);
        if (!moved) return ItemStack.EMPTY;

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }
}