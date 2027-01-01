package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.RedstoneCogBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.SoundType;

public class VPUUtilityBlocks {
    public static final DeferredBlock REDSTONE_COG = VPUBlocks.registerBlock("redstone_cog",
            p -> new RedstoneCogBlock(p.strength(2F, 6F).sound(SoundType.STONE).isRedstoneConductor((state, level, pos) -> false)));

    public static void register() {}
}