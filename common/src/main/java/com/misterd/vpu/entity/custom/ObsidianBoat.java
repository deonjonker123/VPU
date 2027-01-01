package com.misterd.vpu.entity.custom;

import com.misterd.vpu.entity.LavaBoat;
import com.misterd.vpu.item.VPUItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;

public class ObsidianBoat extends Boat implements LavaBoat {

    public ObsidianBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level, VPUItems.OBSIDIAN_BOAT::asItem);
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        if (onGround) {
            if (fallDistance > 3.0F) causeFallDamage(fallDistance, 1.0F, damageSources().fall());
            resetFallDistance();
        }
        super.checkFallDamage(y, onGround, state, pos);
    }
}