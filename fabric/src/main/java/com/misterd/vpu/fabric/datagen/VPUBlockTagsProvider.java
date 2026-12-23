package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBackportBlocks;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import com.misterd.vpu.block.VPUCopperBlocks;
import com.misterd.vpu.tag.VPUBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class VPUBlockTagsProvider extends FabricTagProvider.BlockTagProvider {
    public VPUBlockTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var axe = getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_AXE);
        VPUBlocks.EFFIGIES.values().forEach(effigy -> axe.add(effigy.asBlock()));
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> axe.add(slab.asBlock()));
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.add(wall.asBlock()));
        VPUCobblemonBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> axe.addOptional(Vanillaplusutils.id(slab)));
        VPUCobblemonBlocks.WOOD_WALLS.keySet().forEach(wall -> axe.addOptional(Vanillaplusutils.id(wall)));
        VPUBackportBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> axe.addOptional(Vanillaplusutils.id(slab)));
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
        VPUCobblemonBlocks.STONE_VERTICAL_SLABS.keySet().forEach(slab -> pickaxe.addOptional(Vanillaplusutils.id(slab)));
        VPUBackportBlocks.STONE_VERTICAL_SLABS.keySet().forEach(slab -> pickaxe.addOptional(Vanillaplusutils.id(slab)));
        VPUBackportBlocks.CONCRETE_VERTICAL_SLABS.keySet().forEach(slab -> pickaxe.addOptional(Vanillaplusutils.id(slab)));

        var needsStoneTool = getOrCreateTagBuilder(BlockTags.NEEDS_STONE_TOOL);
        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> {
            pickaxe.add(copper.slab().asBlock());
            pickaxe.add(copper.waxedSlab().asBlock());
            needsStoneTool.add(copper.slab().asBlock());
            needsStoneTool.add(copper.waxedSlab().asBlock());
        });

        getOrCreateTagBuilder(VPUBlockTags.PAXEL_MINEABLE)
                .forceAddTag(BlockTags.MINEABLE_WITH_PICKAXE)
                .forceAddTag(BlockTags.MINEABLE_WITH_AXE)
                .forceAddTag(BlockTags.MINEABLE_WITH_SHOVEL);

        var walls = getOrCreateTagBuilder(BlockTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(wall.asBlock()));
        VPUCobblemonBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.addOptional(Vanillaplusutils.id(wall)));
        VPUBackportBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.addOptional(Vanillaplusutils.id(wall)));

        var dampening = getOrCreateTagBuilder(BlockTags.DAMPENS_VIBRATIONS);
        VPUBackportBlocks.WOOL_VERTICAL_SLABS.keySet().forEach(slab -> dampening.addOptional(Vanillaplusutils.id(slab)));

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