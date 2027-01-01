package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.VerticalSlabBlock;
import com.misterd.vpu.block.custom.WeatheringVerticalSlabBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.WeatheringCopperCollection;

import java.util.List;
import java.util.stream.Stream;

public class VPUCopperBlocks {
    public static final List<CopperSlab> COPPER_VERTICAL_SLABS = registerSlabs("copper_vertical_slab", Blocks.COPPER_BLOCK);
    public static final List<CopperSlab> CUT_COPPER_VERTICAL_SLABS = registerSlabs("cut_copper_vertical_slab", Blocks.CUT_COPPER);
    public static final List<CopperSlab> VERTICAL_SLABS = Stream.concat(COPPER_VERTICAL_SLABS.stream(), CUT_COPPER_VERTICAL_SLABS.stream()).toList();

    private static List<CopperSlab> registerSlabs(String name, WeatheringCopperCollection<Block> blocks) {
        return Stream.of(WeatherState.values())
                .map(state -> registerSlab(getAge(state) + name, state, blocks.weathering().pick(state), blocks.waxed().pick(state)))
                .toList();
    }

    private static String getAge(WeatherState state) {
        return state == WeatherState.UNAFFECTED ? "" : state.getSerializedName() + "_";
    }

    private static CopperSlab registerSlab(String name, WeatherState state, Block fullBlock, Block waxedFullBlock) {
        DeferredBlock slab = VPUBlocks.registerCopy(name, p -> new WeatheringVerticalSlabBlock(state, p), () -> fullBlock);
        DeferredBlock waxedSlab = VPUBlocks.registerCopy("waxed_" + name, VerticalSlabBlock::new, () -> waxedFullBlock);
        return new CopperSlab(slab, waxedSlab, fullBlock, waxedFullBlock);
    }

    public static void register() {}

    public record CopperSlab(DeferredBlock slab, DeferredBlock waxedSlab, Block fullBlock, Block waxedFullBlock) {}
}