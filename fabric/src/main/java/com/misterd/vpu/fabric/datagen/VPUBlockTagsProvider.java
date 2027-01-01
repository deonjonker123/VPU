package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.*;
import com.misterd.vpu.tag.VPUBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WoolCarpetBlock;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class VPUBlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {
    public VPUBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    private static ResourceKey<Block> key(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }

    private static Stream<ResourceKey<Block>> keys(Block... blocks) {
        return Stream.of(blocks).map(VPUBlockTagsProvider::key);
    }

    private void addDecorTags() {
        var pickaxe = builder(BlockTags.MINEABLE_WITH_PICKAXE);
        var campfires = builder(BlockTags.CAMPFIRES);
        VPUDecorBlocks.BRAZIERS.forEach(brazier -> {
            pickaxe.add(key(brazier.asBlock()));
            campfires.add(key(brazier.asBlock()));
        });
        pickaxe.add(key(VPUUtilityBlocks.REDSTONE_COG.asBlock()));
        builder(BlockTags.CLIMBABLE).add(key(VPUDecorBlocks.ROPE.asBlock()));

        var shulkerBoxes = builder(BlockTags.SHULKER_BOXES);
        VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().forEach(box -> shulkerBoxes.add(key(box.asBlock())));
    }

    private void addMowingTags() {
        var brush = builder(VPUBlockTags.MOWABLE_BRUSH);
        brush.addAll(keys(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN, Blocks.DEAD_BUSH, Blocks.RED_SHRUB));
        brush.addAll(keys(Blocks.BUSH, Blocks.FIREFLY_BUSH, Blocks.SHORT_DRY_GRASS, Blocks.TALL_DRY_GRASS, Blocks.LEAF_LITTER));

        var flowers = builder(VPUBlockTags.MOWABLE_FLOWERS);
        flowers.addAll(keys(Blocks.DANDELION, Blocks.POPPY, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.AZURE_BLUET));
        flowers.addAll(keys(Blocks.RED_TULIP, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.PINK_TULIP));
        flowers.addAll(keys(Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.PINK_PETALS));
        flowers.addAll(keys(Blocks.SUNFLOWER, Blocks.LILAC, Blocks.ROSE_BUSH, Blocks.PEONY));
        flowers.addAll(keys(Blocks.WILDFLOWERS, Blocks.OPEN_EYEBLOSSOM, Blocks.CLOSED_EYEBLOSSOM));
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addDecorTags();
        addMowingTags();
        var axe = builder(BlockTags.MINEABLE_WITH_AXE);
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> axe.add(key(slab.asBlock())));
        VPUPostBlocks.WOOD_POSTS.keySet().forEach(post -> axe.add(key(post.asBlock())));
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.add(key(wall.asBlock())));

        var pickaxe = builder(BlockTags.MINEABLE_WITH_PICKAXE);
        pickaxe.add(key(VPUBlocks.CHARCOAL_BLOCK.asBlock()));
        pickaxe.add(key(VPUBlocks.SCONCE.asBlock()));
        VPUBlocks.COPPER_SCONCES.values().forEach(sconce -> pickaxe.add(key(sconce.asBlock())));
        VPUBlocks.WAXED_COPPER_SCONCES.values().forEach(sconce -> pickaxe.add(key(sconce.asBlock())));
        pickaxe.add(key(VPUBlocks.KILN.asBlock()));
        pickaxe.add(key(VPUBlocks.FILTERED_HOPPER.asBlock()));

        var shovel = builder(BlockTags.MINEABLE_WITH_SHOVEL);
        VPUBlocks.STONE_VERTICAL_SLABS.forEach((slab, fullBlock) ->
                (fullBlock == Blocks.SNOW_BRICKS ? shovel : pickaxe).add(key(slab.asBlock())));
        VPUPostBlocks.STONE_POSTS.keySet().forEach(post ->
                (VPUPostBlocks.POSTS.get(post) == Blocks.SNOW_BRICKS ? shovel : pickaxe).add(key(post.asBlock())));

        var needsStoneTool = builder(BlockTags.NEEDS_STONE_TOOL);
        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> {
            pickaxe.add(key(copper.slab().asBlock()));
            pickaxe.add(key(copper.waxedSlab().asBlock()));
            needsStoneTool.add(key(copper.slab().asBlock()));
            needsStoneTool.add(key(copper.waxedSlab().asBlock()));
        });
        for (var posts : List.of(VPUPostBlocks.COPPER_POSTS, VPUPostBlocks.CUT_COPPER_POSTS)) {
            posts.forEach(copper -> {
                pickaxe.add(key(copper.post().asBlock()));
                pickaxe.add(key(copper.waxedPost().asBlock()));
                needsStoneTool.add(key(copper.post().asBlock()));
                needsStoneTool.add(key(copper.waxedPost().asBlock()));
            });
        }

        builder(VPUBlockTags.PAXEL_MINEABLE)
                .forceAddTag(BlockTags.MINEABLE_WITH_PICKAXE)
                .forceAddTag(BlockTags.MINEABLE_WITH_AXE)
                .forceAddTag(BlockTags.MINEABLE_WITH_SHOVEL);

        var walls = builder(BlockTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(key(wall.asBlock())));

        var dampening = builder(BlockTags.DAMPENS_VIBRATIONS);
        var woolSlabs = builder(BlockTags.WOOL_SLABS);
        VPUBlocks.WOOL_VERTICAL_SLABS.keySet().forEach(slab -> woolSlabs.add(key(slab.asBlock())));

        var shears = builder(BlockTags.SHEARS_MAJOR_BREAKING_SPEED);
        VPUPostBlocks.WOOL_POSTS.keySet().forEach(post -> {
            dampening.add(key(post.asBlock()));
            shears.add(key(post.asBlock()));
        });

        var hoe = builder(BlockTags.MINEABLE_WITH_HOE);
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) ->
                (carpet instanceof WoolCarpetBlock ? dampening : hoe).add(key(wallCarpet.asBlock())));
    }
}