package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.block.custom.TieredChestBlock;
import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.util.ChestTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TieredChestBlockEntity extends ChestBlockEntity {

    private final ChestTier tier;

    public TieredChestBlockEntity(BlockPos pos, BlockState state) {
        super(VPUBlockEntities.TIERED_CHEST_BE.get(), pos, state);
        this.tier = ((TieredChestBlock) state.getBlock()).getTier();
        setItems(NonNullList.withSize(tier.getSlotCount(), ItemStack.EMPTY));
    }

    public ChestTier getTier() {
        return tier;
    }

    @Override
    public int getContainerSize() {
        return tier.getSlotCount();
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }
}