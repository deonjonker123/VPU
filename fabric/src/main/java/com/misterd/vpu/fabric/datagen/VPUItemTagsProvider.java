package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;

import java.util.concurrent.CompletableFuture;

public class VPUItemTagsProvider extends FabricTagProvider.ItemTagProvider {
    public VPUItemTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var woodenSlabs = getOrCreateTagBuilder(ItemTags.WOODEN_SLABS);
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> woodenSlabs.add(slab.asItem()));
        VPUCobblemonBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> woodenSlabs.addOptional(Vanillaplusutils.id(slab)));

        var walls = getOrCreateTagBuilder(ItemTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(wall.asItem()));
        VPUCobblemonBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.addOptional(Vanillaplusutils.id(wall)));

        getOrCreateTagBuilder(ItemTags.NON_FLAMMABLE_WOOD)
                .add(VPUBlocks.CRIMSON_VERTICAL_SLAB.asItem())
                .add(VPUBlocks.WARPED_VERTICAL_SLAB.asItem())
                .add(VPUBlocks.CRIMSON_WALL.asItem())
                .add(VPUBlocks.WARPED_WALL.asItem());
    }
}