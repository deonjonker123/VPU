package com.misterd.vpu.entity.custom;

import com.misterd.vpu.entity.LavaBoat;
import com.misterd.vpu.item.VPUItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ObsidianChestBoat extends ChestBoat implements LavaBoat {

    public ObsidianChestBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    @Override
    public Item getDropItem() {
        return VPUItems.OBSIDIAN_CHEST_BOAT.asItem();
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