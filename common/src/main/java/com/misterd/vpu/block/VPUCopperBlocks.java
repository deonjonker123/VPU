package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.VerticalSlabBlock;
import com.misterd.vpu.block.custom.WeatheringVerticalSlabBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.stream.Stream;

public class VPUCopperBlocks {
    public static final List<CopperSlab> COPPER_VERTICAL_SLABS = List.of(
            registerSlab("copper_vertical_slab", WeatherState.UNAFFECTED, Blocks.COPPER_BLOCK, Blocks.WAXED_COPPER_BLOCK),
            registerSlab("exposed_copper_vertical_slab", WeatherState.EXPOSED, Blocks.EXPOSED_COPPER, Blocks.WAXED_EXPOSED_COPPER),
            registerSlab("weathered_copper_vertical_slab", WeatherState.WEATHERED, Blocks.WEATHERED_COPPER, Blocks.WAXED_WEATHERED_COPPER),
            registerSlab("oxidized_copper_vertical_slab", WeatherState.OXIDIZED, Blocks.OXIDIZED_COPPER, Blocks.WAXED_OXIDIZED_COPPER)
    );

    public static final List<CopperSlab> CUT_COPPER_VERTICAL_SLABS = List.of(
            registerSlab("cut_copper_vertical_slab", WeatherState.UNAFFECTED, Blocks.CUT_COPPER, Blocks.WAXED_CUT_COPPER),
            registerSlab("exposed_cut_copper_vertical_slab", WeatherState.EXPOSED, Blocks.EXPOSED_CUT_COPPER, Blocks.WAXED_EXPOSED_CUT_COPPER),
            registerSlab("weathered_cut_copper_vertical_slab", WeatherState.WEATHERED, Blocks.WEATHERED_CUT_COPPER, Blocks.WAXED_WEATHERED_CUT_COPPER),
            registerSlab("oxidized_cut_copper_vertical_slab", WeatherState.OXIDIZED, Blocks.OXIDIZED_CUT_COPPER, Blocks.WAXED_OXIDIZED_CUT_COPPER)
    );

    public static final List<CopperSlab> VERTICAL_SLABS = Stream.concat(COPPER_VERTICAL_SLABS.stream(), CUT_COPPER_VERTICAL_SLABS.stream()).toList();

    private static CopperSlab registerSlab(String name, WeatherState state, Block fullBlock, Block waxedFullBlock) {
        DeferredBlock slab = VPUBlocks.registerBlock(name,
                p -> new WeatheringVerticalSlabBlock(state, BlockBehaviour.Properties.ofFullCopy(fullBlock)));
        DeferredBlock waxedSlab = VPUBlocks.registerBlock("waxed_" + name,
                p -> new VerticalSlabBlock(BlockBehaviour.Properties.ofFullCopy(waxedFullBlock)));
        return new CopperSlab(slab, waxedSlab, fullBlock, waxedFullBlock);
    }

    public static void register() {}

    public record CopperSlab(DeferredBlock slab, DeferredBlock waxedSlab, Block fullBlock, Block waxedFullBlock) {}
}