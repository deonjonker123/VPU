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
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addDecorTags();
        var axe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_AXE);
        VPUBlocks.EFFIGIES.values().forEach(effigy -> axe.add(effigy.asBlock()));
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
        VPUBlocks.CHESTS.values().forEach(chest -> pickaxe.add(chest.asBlock()));
        VPUBlocks.BARRELS.values().forEach(barrel -> pickaxe.add(barrel.asBlock()));

        var guarded = getOrCreateTagBuilder(BlockTags.GUARDED_BY_PIGLINS);
        VPUBlocks.CHESTS.values().forEach(chest -> guarded.add(chest.asBlock()));
        VPUBlocks.BARRELS.values().forEach(barrel -> guarded.add(barrel.asBlock()));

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

        getOrCreateTagBuilder(VPUBlockTags.EFFIGY_CARVABLE)
                .add(Blocks.STRIPPED_OAK_LOG)
                .add(Blocks.STRIPPED_SPRUCE_LOG)
                .add(Blocks.STRIPPED_BIRCH_LOG)
                .add(Blocks.STRIPPED_JUNGLE_LOG)
                .add(Blocks.STRIPPED_ACACIA_LOG)
                .add(Blocks.STRIPPED_DARK_OAK_LOG)
                .add(Blocks.STRIPPED_MANGROVE_LOG)
                .add(Blocks.STRIPPED_CHERRY_LOG)
                .add(Blocks.STRIPPED_CRIMSON_STEM)
                .add(Blocks.STRIPPED_WARPED_STEM)
                .addOptional(ResourceLocation.fromNamespaceAndPath(VPUCobblemonBlocks.COBBLEMON, "stripped_apricorn_log"))
                .addOptional(ResourceLocation.fromNamespaceAndPath(VPUCobblemonBlocks.COBBLEMON, "stripped_saccharine_log"));
    }
}