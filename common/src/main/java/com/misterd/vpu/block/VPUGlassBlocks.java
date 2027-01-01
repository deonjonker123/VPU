package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.TintedGlassPaneBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Blocks;

public class VPUGlassBlocks {
    public static final DeferredBlock TINTED_GLASS_PANE = VPUBlocks.registerCopy("tinted_glass_pane", TintedGlassPaneBlock::new, () -> Blocks.TINTED_GLASS);

    public static void register() {}
}