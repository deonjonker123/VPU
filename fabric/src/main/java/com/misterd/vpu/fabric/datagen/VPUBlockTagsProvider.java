package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;

import java.util.concurrent.CompletableFuture;

public class VPUBlockTagsProvider extends FabricTagProvider.BlockTagProvider {
    public VPUBlockTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var axe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_AXE);
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> axe.add(slab.asBlock()));
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.add(wall.asBlock()));
        VPUCobblemonBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> axe.addOptional(Vanillaplusutils.id(slab)));
        VPUCobblemonBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.addOptional(Vanillaplusutils.id(wall)));

        var pickaxe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE);
        pickaxe.add(VPUBlocks.CHARCOAL_BLOCK.asBlock());
        pickaxe.add(VPUBlocks.SCONCE.asBlock());
        pickaxe.add(VPUBlocks.KILN.asBlock());
        VPUBlocks.STONE_VERTICAL_SLABS.keySet().forEach(slab -> pickaxe.add(slab.asBlock()));
        VPUCobblemonBlocks.STONE_VERTICAL_SLABS.keySet().forEach(slab -> pickaxe.addOptional(Vanillaplusutils.id(slab)));

        var walls = getOrCreateTagBuilder(BlockTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(wall.asBlock()));
        VPUCobblemonBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.addOptional(Vanillaplusutils.id(wall)));
    }
}