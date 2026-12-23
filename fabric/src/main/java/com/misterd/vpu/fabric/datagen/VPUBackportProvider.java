package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBackportBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPUBackportProvider extends VPUCompatProvider {
    public VPUBackportProvider(FabricDataOutput output) {
        super(output, VPUBackportBlocks.VANILLA_BACKPORT, "minecraft");
    }

    @Override
    protected void generate(CachedOutput cache, List<CompletableFuture<?>> files) {
        VPUBackportBlocks.WOOD_VERTICAL_SLABS.forEach((slab, full) -> verticalSlab(cache, files, slab, full, full));
        VPUBackportBlocks.WOOL_VERTICAL_SLABS.forEach((slab, full) -> verticalSlab(cache, files, slab, full, full));
        VPUBackportBlocks.STONE_VERTICAL_SLABS.forEach((slab, full) -> {
            verticalSlab(cache, files, slab, full, full);
            stonecutting(cache, files, slab, full);
        });
        VPUBackportBlocks.CONCRETE_VERTICAL_SLABS.forEach((slab, full) -> {
            verticalSlab(cache, files, slab, full, full);
            stonecutting(cache, files, slab, full);
        });
        VPUBackportBlocks.WOOD_WALLS.forEach((wall, planks) -> woodWall(cache, files, wall, planks, planks));
    }

    @Override
    public String getName() {
        return "VPU Vanilla Backport";
    }
}