package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class VPULootTableProvider extends FabricBlockLootTableProvider {
    public VPULootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> provider) {
        super(dataOutput, provider);
    }

    @Override
    public void generate() {
        dropSelf(VPUBlocks.CHARCOAL_BLOCK.asBlock());
    }
}