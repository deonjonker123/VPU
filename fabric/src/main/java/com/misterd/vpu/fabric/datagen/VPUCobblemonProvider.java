package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUCobblemonBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPUCobblemonProvider extends VPUCompatProvider {

    public VPUCobblemonProvider(FabricDataOutput output) {
        super(output, VPUCobblemonBlocks.COBBLEMON, VPUCobblemonBlocks.COBBLEMON);
    }

    @Override
    protected void generate(CachedOutput cache, List<CompletableFuture<?>> files) {
        VPUCobblemonBlocks.WOOD_VERTICAL_SLABS.forEach((slab, full) -> verticalSlab(cache, files, slab, full, "wood/" + full));
        VPUCobblemonBlocks.STONE_VERTICAL_SLABS.forEach((slab, full) -> {
            verticalSlab(cache, files, slab, full, "tumblestone/" + full);
            stonecutting(cache, files, slab, full);
        });
        VPUCobblemonBlocks.WOOD_WALLS.forEach((wall, planks) -> woodWall(cache, files, wall, planks, "wood/" + planks));
    }

    @Override
    public String getName() {
        return "VPU Cobblemon";
    }
}