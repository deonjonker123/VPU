package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.*;
import com.misterd.vpu.tag.VPUBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WoolCarpetBlock;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPUBlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {
    public VPUBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    private void addDecorTags() {
        var pickaxe = valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE);
        var campfires = valueLookupBuilder(BlockTags.CAMPFIRES);
        VPUDecorBlocks.BRAZIERS.forEach(brazier -> {
            pickaxe.add(brazier.asBlock());
            campfires.add(brazier.asBlock());
        });
        pickaxe.add(VPUUtilityBlocks.REDSTONE_COG.asBlock());
        valueLookupBuilder(BlockTags.CLIMBABLE).add(VPUDecorBlocks.ROPE.asBlock());

        var shulkerBoxes = valueLookupBuilder(BlockTags.SHULKER_BOXES);
        VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().forEach(box -> shulkerBoxes.add(box.asBlock()));
    }

    private void addMowingTags() {
        var brush = valueLookupBuilder(VPUBlockTags.MOWABLE_BRUSH);
        brush.add(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN, Blocks.DEAD_BUSH);
        brush.add(Blocks.BUSH, Blocks.FIREFLY_BUSH, Blocks.SHORT_DRY_GRASS, Blocks.TALL_DRY_GRASS, Blocks.LEAF_LITTER);

        var flowers = valueLookupBuilder(VPUBlockTags.MOWABLE_FLOWERS);
        flowers.add(Blocks.DANDELION, Blocks.POPPY, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.AZURE_BLUET);
        flowers.add(Blocks.RED_TULIP, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.PINK_TULIP);
        flowers.add(Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.PINK_PETALS);
        flowers.add(Blocks.SUNFLOWER, Blocks.LILAC, Blocks.ROSE_BUSH, Blocks.PEONY);
        flowers.add(Blocks.WILDFLOWERS, Blocks.OPEN_EYEBLOSSOM, Blocks.CLOSED_EYEBLOSSOM);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addDecorTags();
        addMowingTags();
        var axe = valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE);
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> axe.add(slab.asBlock()));
        VPUPostBlocks.WOOD_POSTS.keySet().forEach(post -> axe.add(post.asBlock()));
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.add(wall.asBlock()));

        var pickaxe = valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE);
        pickaxe.add(VPUBlocks.CHARCOAL_BLOCK.asBlock());
        pickaxe.add(VPUBlocks.SCONCE.asBlock());
        VPUBlocks.COPPER_SCONCES.values().forEach(sconce -> pickaxe.add(sconce.asBlock()));
        VPUBlocks.WAXED_COPPER_SCONCES.values().forEach(sconce -> pickaxe.add(sconce.asBlock()));
        pickaxe.add(VPUBlocks.KILN.asBlock());
        pickaxe.add(VPUBlocks.FILTERED_HOPPER.asBlock());

        VPUBlocks.STONE_VERTICAL_SLABS.keySet().forEach(slab -> pickaxe.add(slab.asBlock()));
        VPUPostBlocks.STONE_POSTS.keySet().forEach(post -> pickaxe.add(post.asBlock()));

        var needsStoneTool = valueLookupBuilder(BlockTags.NEEDS_STONE_TOOL);
        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> {
            pickaxe.add(copper.slab().asBlock());
            pickaxe.add(copper.waxedSlab().asBlock());
            needsStoneTool.add(copper.slab().asBlock());
            needsStoneTool.add(copper.waxedSlab().asBlock());
        });
        for (var posts : List.of(VPUPostBlocks.COPPER_POSTS, VPUPostBlocks.CUT_COPPER_POSTS)) {
            posts.forEach(copper -> {
                pickaxe.add(copper.post().asBlock());
                pickaxe.add(copper.waxedPost().asBlock());
                needsStoneTool.add(copper.post().asBlock());
                needsStoneTool.add(copper.waxedPost().asBlock());
            });
        }

        valueLookupBuilder(VPUBlockTags.PAXEL_MINEABLE)
                .forceAddTag(BlockTags.MINEABLE_WITH_PICKAXE)
                .forceAddTag(BlockTags.MINEABLE_WITH_AXE)
                .forceAddTag(BlockTags.MINEABLE_WITH_SHOVEL);

        var walls = valueLookupBuilder(BlockTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(wall.asBlock()));

        var dampening = valueLookupBuilder(BlockTags.DAMPENS_VIBRATIONS);
        var hoe = valueLookupBuilder(BlockTags.MINEABLE_WITH_HOE);
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) ->
                (carpet instanceof WoolCarpetBlock ? dampening : hoe).add(wallCarpet.asBlock()));
    }
}