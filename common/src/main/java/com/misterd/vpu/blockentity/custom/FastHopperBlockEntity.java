package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.mixin.HopperBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FastHopperBlockEntity extends FilteredHopperBlockEntity {

    private static final int FAST_MOVE_ITEM_SPEED = 1;

    public FastHopperBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    public static void fastTick(Level level, BlockPos pos, BlockState state, FastHopperBlockEntity hopper) {
        HopperBlockEntityAccessor accessor = (HopperBlockEntityAccessor) hopper;
        if (accessor.vpu$getCooldownTime() > FAST_MOVE_ITEM_SPEED) {
            accessor.vpu$setCooldownTime(FAST_MOVE_ITEM_SPEED);
        }
        HopperBlockEntity.pushItemsTick(level, pos, state, hopper);
    }

    @Override
    public BlockEntityType<?> getType() {
        return VPUBlockEntities.FAST_HOPPER_BE.get();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.vpu.fast_hopper");
    }
}