package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;

public class VPUModelProvider extends FabricModelProvider {
    public VPUModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators gen) {
        gen.createTrivialCube(VPUBlocks.CHARCOAL_BLOCK.asBlock());
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {
    }
}