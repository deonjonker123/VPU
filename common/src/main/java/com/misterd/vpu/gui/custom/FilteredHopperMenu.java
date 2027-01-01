package com.misterd.vpu.gui.custom;

import com.misterd.vpu.gui.VPUMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleContainer;

public class FilteredHopperMenu extends AbstractContainerMenu {

    private static final int HOPPER_SIZE = 5;
    private static final int SLOT_FILTER = 0;
    private static final int SLOT_INV_START = 1;
    private static final int SLOT_INV_END = 6;
    private static final int PLAYER_INV_START = 6;
    private static final int PLAYER_HB_END = 42;

    private final Container hopper;
    private final Container filter;

    public FilteredHopperMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(HOPPER_SIZE), new SimpleContainer(1));
    }

    public FilteredHopperMenu(int containerId, Inventory inventory, Container hopper, Container filter) {
        super(VPUMenuTypes.FILTERED_HOPPER_MENU.value(), containerId);
        checkContainerSize(hopper, HOPPER_SIZE);
        this.hopper = hopper;
        this.filter = filter;

        addSlot(new Slot(filter, 0, 26, 20, Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }
        });

        for (int i = 0; i < HOPPER_SIZE; i++) {
            addSlot(new Slot(hopper, i, 62 + i * 18, 20, Slot.Section.CONTAINER) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return matchesFilter(stack);
                }
            });
        }

        addPlayerInventory(inventory);
        addPlayerHotbar(inventory);
    }

    private boolean matchesFilter(ItemStack stack) {
        ItemStack filterStack = filter.getItem(0);
        return filterStack.isEmpty() || ItemStack.isSameItem(filterStack, stack);
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (slotId == SLOT_FILTER && input != ContainerInput.QUICK_CRAFT) {
            if (input == ContainerInput.PICKUP || input == ContainerInput.QUICK_MOVE) {
                filter.setItem(0, getCarried().copyWithCount(1));
            }
            return;
        }
        super.clicked(slotId, button, input, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = slots.get(index);
        if (index == SLOT_FILTER || !source.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = source.getItem();
        ItemStack copy = stack.copy();

        if (index < SLOT_INV_END) {
            if (!moveItemStackTo(stack, PLAYER_INV_START, PLAYER_HB_END, true)) return ItemStack.EMPTY;
        } else {
            if (!matchesFilter(stack)) return ItemStack.EMPTY;
            if (!moveItemStackTo(stack, SLOT_INV_START, SLOT_INV_END, false)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) source.setByPlayer(ItemStack.EMPTY);
        else source.setChanged();

        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return hopper.stillValid(player);
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 51 + row * 18, Slot.Section.INVENTORY));
            }
        }
    }

    private void addPlayerHotbar(Inventory inventory) {
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 109, Slot.Section.HOTBAR));
        }
    }
}