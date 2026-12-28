package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.RedstoneClockBlock;
import com.misterd.vpu.block.custom.RedstoneCogBlock;
import com.misterd.vpu.block.custom.XpBankBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.SoundType;

public class VPUUtilityBlocks {
    public static final DeferredBlock REDSTONE_COG = VPUBlocks.registerBlock("redstone_cog",
            p -> new RedstoneCogBlock(p.strength(2F, 6F).sound(SoundType.STONE).isRedstoneConductor((state, level, pos) -> false)));

    public static final DeferredBlock REDSTONE_CLOCK = VPUBlocks.registerBlock("redstone_clock",
            p -> new RedstoneClockBlock(p.strength(2F, 6F).sound(SoundType.STONE).isRedstoneConductor((state, level, pos) -> false)));

    public static final DeferredBlock XP_BANK = VPUBlocks.registerBlock("xp_bank",
            p -> new XpBankBlock(p.strength(5F, 1200F).sound(SoundType.METAL).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)));

    public static void register() {}
}