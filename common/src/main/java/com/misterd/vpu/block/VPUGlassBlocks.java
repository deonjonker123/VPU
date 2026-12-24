package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.TintedGlassPaneBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class VPUGlassBlocks {
    public static final DeferredBlock TINTED_GLASS_PANE = VPUBlocks.registerBlock("tinted_glass_pane",
            p -> new TintedGlassPaneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TINTED_GLASS)));

    public static void register() {}
}