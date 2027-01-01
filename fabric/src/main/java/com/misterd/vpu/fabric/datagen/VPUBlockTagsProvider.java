package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.*;
import com.misterd.vpu.tag.VPUBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WoolCarpetBlock;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPUBlockTagsProvider extends FabricTagProvider.BlockTagProvider {
    public VPUBlockTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    private void addDecorTags() {
        var pickaxe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE);
        var campfires = getOrCreateTagBuilder(BlockTags.CAMPFIRES);
        VPUDecorBlocks.BRAZIERS.forEach(brazier -> {
            pickaxe.add(brazier.asBlock());
            campfires.add(brazier.asBlock());
        });
        pickaxe.add(VPUUtilityBlocks.REDSTONE_COG.asBlock());
        pickaxe.add(VPUUtilityBlocks.REDSTONE_CLOCK.asBlock());
        pickaxe.add(VPUUtilityBlocks.XP_BANK.asBlock());
        getOrCreateTagBuilder(BlockTags.CLIMBABLE).add(VPUDecorBlocks.ROPE.asBlock());
        getOrCreateTagBuilder(BlockTags.CANDLES).addOptional(Vanillaplusutils.id(VPUCobblemonBlocks.REPEL_CANDLE_NAME));

        var shulkerBoxes = getOrCreateTagBuilder(BlockTags.SHULKER_BOXES);
        VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().forEach(box -> shulkerBoxes.add(box.asBlock()));
    }

    private void addMowingTags() {
        var brush = getOrCreateTagBuilder(VPUBlockTags.MOWABLE_BRUSH);
        brush.add(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN, Blocks.DEAD_BUSH);
        for (String plant : List.of("bush", "firefly_bush", "red_shrub", "short_dry_grass", "tall_dry_grass", "leaf_litter")) {
            brush.addOptional(ResourceLocation.withDefaultNamespace(plant));
        }

        var flowers = getOrCreateTagBuilder(VPUBlockTags.MOWABLE_FLOWERS);
        flowers.add(Blocks.DANDELION, Blocks.POPPY, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.AZURE_BLUET);
        flowers.add(Blocks.RED_TULIP, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.PINK_TULIP);
        flowers.add(Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.PINK_PETALS);
        flowers.add(Blocks.SUNFLOWER, Blocks.LILAC, Blocks.ROSE_BUSH, Blocks.PEONY);
        for (String flower : List.of("wildflowers", "open_eyeblossom", "closed_eyeblossom")) {
            flowers.addOptional(ResourceLocation.withDefaultNamespace(flower));
        }
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addDecorTags();
        addMowingTags();
        var axe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_AXE);
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> axe.add(slab.asBlock()));
        VPUPostBlocks.WOOD_POSTS.keySet().forEach(post -> axe.add(post.asBlock()));
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.add(wall.asBlock()));
        for (var slabs : List.of(VPUCobblemonBlocks.WOOD_VERTICAL_SLABS, VPUBackportBlocks.WOOD_VERTICAL_SLABS)) {
            slabs.keySet().forEach(slab -> axe.addOptional(Vanillaplusutils.id(slab)));
            slabs.keySet().forEach(slab -> axe.addOptional(Vanillaplusutils.id(VPUPostBlocks.getPostName(slab))));
        }
        VPUCobblemonBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.addOptional(Vanillaplusutils.id(wall)));
        VPUBackportBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.addOptional(Vanillaplusutils.id(wall)));

        var pickaxe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE);
        pickaxe.add(VPUBlocks.CHARCOAL_BLOCK.asBlock());
        pickaxe.add(VPUBlocks.SCONCE.asBlock());
        VPUBlocks.COPPER_SCONCES.values().forEach(sconce -> pickaxe.add(sconce.asBlock()));
        VPUBlocks.WAXED_COPPER_SCONCES.values().forEach(sconce -> pickaxe.add(sconce.asBlock()));
        pickaxe.add(VPUBlocks.KILN.asBlock());
        pickaxe.add(VPUBlocks.FILTERED_HOPPER.asBlock());
        pickaxe.add(VPUBlocks.FAST_HOPPER.asBlock());
        pickaxe.add(VPUBlocks.REINFORCED_CHEST.asBlock());
        pickaxe.add(VPUBlocks.REINFORCED_BARREL.asBlock());

        getOrCreateTagBuilder(BlockTags.GUARDED_BY_PIGLINS)
                .add(VPUBlocks.REINFORCED_CHEST.asBlock())
                .add(VPUBlocks.REINFORCED_BARREL.asBlock());

        VPUBlocks.STONE_VERTICAL_SLABS.keySet().forEach(slab -> pickaxe.add(slab.asBlock()));
        VPUPostBlocks.STONE_POSTS.keySet().forEach(post -> pickaxe.add(post.asBlock()));
        for (var slabs : List.of(VPUCobblemonBlocks.STONE_VERTICAL_SLABS, VPUBackportBlocks.STONE_VERTICAL_SLABS, VPUBackportBlocks.CONCRETE_VERTICAL_SLABS)) {
            slabs.keySet().forEach(slab -> pickaxe.addOptional(Vanillaplusutils.id(slab)));
            slabs.keySet().forEach(slab -> pickaxe.addOptional(Vanillaplusutils.id(VPUPostBlocks.getPostName(slab))));
        }

        var needsStoneTool = getOrCreateTagBuilder(BlockTags.NEEDS_STONE_TOOL);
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

        getOrCreateTagBuilder(VPUBlockTags.PAXEL_MINEABLE)
                .forceAddTag(BlockTags.MINEABLE_WITH_PICKAXE)
                .forceAddTag(BlockTags.MINEABLE_WITH_AXE)
                .forceAddTag(BlockTags.MINEABLE_WITH_SHOVEL);

        var walls = getOrCreateTagBuilder(BlockTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(wall.asBlock()));
        VPUCobblemonBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.addOptional(Vanillaplusutils.id(wall)));
        VPUBackportBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.addOptional(Vanillaplusutils.id(wall)));

        var dampening = getOrCreateTagBuilder(BlockTags.DAMPENS_VIBRATIONS);
        VPUBackportBlocks.WOOL_VERTICAL_SLABS.keySet().forEach(slab -> {
            dampening.addOptional(Vanillaplusutils.id(slab));
            dampening.addOptional(Vanillaplusutils.id(VPUPostBlocks.getPostName(slab)));
        });

        var hoe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_HOE);
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) ->
                (carpet instanceof WoolCarpetBlock ? dampening : hoe).add(wallCarpet.asBlock()));
    }
}