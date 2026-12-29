package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

public class ReinforcedChestBlockEntity extends ChestBlockEntity {

    public static final int SLOT_COUNT = 54;

    private static final int JOINED_SLOT_COUNT = 52;

    public ReinforcedChestBlockEntity(BlockPos pos, BlockState state) {
        super(VPUBlockEntities.REINFORCED_CHEST_BE.get(), pos, state);
        setItems(NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY));
    }

    @Override
    public int getContainerSize() {
        return getBlockState().getValue(ChestBlock.TYPE) == ChestType.SINGLE ? SLOT_COUNT : JOINED_SLOT_COUNT;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        NonNullList<ItemStack> loaded = getItems();
        NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        for (int slot = 0; slot < loaded.size(); slot++) items.set(slot, loaded.get(slot));
        setItems(items);
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        if (level != null && !level.isClientSide) emptyHiddenSlots();
    }

    private void emptyHiddenSlots() {
        NonNullList<ItemStack> items = getItems();
        for (int slot = getContainerSize(); slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (stack.isEmpty()) continue;

            items.set(slot, ItemStack.EMPTY);
            int freeSlot = getFreeSlot(items);
            if (freeSlot >= 0) {
                items.set(freeSlot, stack);
            } else {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
            }
        }
    }

    private int getFreeSlot(NonNullList<ItemStack> items) {
        for (int slot = 0; slot < getContainerSize(); slot++) {
            if (items.get(slot).isEmpty()) return slot;
        }
        return -1;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }
}