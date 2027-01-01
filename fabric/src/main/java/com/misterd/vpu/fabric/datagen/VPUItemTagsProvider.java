package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.item.VPUItems;
import com.misterd.vpu.tag.VPUItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class VPUItemTagsProvider extends FabricTagsProvider.ItemTagsProvider {
    public VPUItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addPaxels(ItemTags.PICKAXES);
        addPaxels(ItemTags.AXES);
        addPaxels(ItemTags.SHOVELS);
        addPaxels(ItemTags.CLUSTER_MAX_HARVESTABLES);
        valueLookupBuilder(ItemTags.SWORDS).add(VPUItems.EMERALD_SWORD.asItem());
        valueLookupBuilder(ItemTags.SPEARS).add(VPUItems.EMERALD_SPEAR.asItem());
        valueLookupBuilder(ItemTags.PICKAXES).add(VPUItems.EMERALD_PICKAXE.asItem());
        valueLookupBuilder(ItemTags.AXES).add(VPUItems.EMERALD_AXE.asItem());
        valueLookupBuilder(ItemTags.SHOVELS).add(VPUItems.EMERALD_SHOVEL.asItem());
        valueLookupBuilder(ItemTags.HOES).add(VPUItems.EMERALD_HOE.asItem());
        valueLookupBuilder(ItemTags.CLUSTER_MAX_HARVESTABLES).add(VPUItems.EMERALD_PICKAXE.asItem());
        valueLookupBuilder(ItemTags.HEAD_ARMOR).add(VPUItems.EMERALD_HELMET.asItem());
        valueLookupBuilder(ItemTags.CHEST_ARMOR).add(VPUItems.EMERALD_CHESTPLATE.asItem());
        valueLookupBuilder(ItemTags.LEG_ARMOR).add(VPUItems.EMERALD_LEGGINGS.asItem());
        valueLookupBuilder(ItemTags.FOOT_ARMOR).add(VPUItems.EMERALD_BOOTS.asItem());
        valueLookupBuilder(ItemTags.TRIMMABLE_ARMOR)
                .add(VPUItems.EMERALD_HELMET.asItem())
                .add(VPUItems.EMERALD_CHESTPLATE.asItem())
                .add(VPUItems.EMERALD_LEGGINGS.asItem())
                .add(VPUItems.EMERALD_BOOTS.asItem());

        var woodenSlabs = valueLookupBuilder(ItemTags.WOODEN_SLABS);
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> woodenSlabs.add(slab.asItem()));

        var walls = valueLookupBuilder(ItemTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(wall.asItem()));

        var nonFlammable = valueLookupBuilder(ItemTags.NON_FLAMMABLE_WOOD)
                .add(VPUBlocks.CRIMSON_VERTICAL_SLAB.asItem())
                .add(VPUBlocks.WARPED_VERTICAL_SLAB.asItem())
                .add(VPUBlocks.CRIMSON_WALL.asItem())
                .add(VPUBlocks.WARPED_WALL.asItem());
        VPUPostBlocks.WOOD_POSTS.forEach((post, slab) -> {
            if (slab == VPUBlocks.CRIMSON_VERTICAL_SLAB || slab == VPUBlocks.WARPED_VERTICAL_SLAB) nonFlammable.add(post.asItem());
        });

        valueLookupBuilder(VPUItemTags.KILN_SMELTABLES)
                .addOptionalTag(ItemTags.SMELTS_TO_GLASS)
                .add(Items.COBBLESTONE)
                .add(Items.STONE)
                .add(Items.STONE_BRICKS)
                .add(Items.COBBLED_DEEPSLATE)
                .add(Items.DEEPSLATE_BRICKS)
                .add(Items.DEEPSLATE_TILES)
                .add(Items.POLISHED_BLACKSTONE_BRICKS)
                .add(Items.NETHERRACK)
                .add(Items.NETHER_BRICKS)
                .add(Items.BASALT)
                .add(Items.SANDSTONE)
                .add(Items.RED_SANDSTONE)
                .add(Items.QUARTZ_BLOCK)
                .add(Items.CLAY)
                .add(Items.CLAY_BALL)
                .add(Items.WHITE_TERRACOTTA)
                .add(Items.ORANGE_TERRACOTTA)
                .add(Items.MAGENTA_TERRACOTTA)
                .add(Items.LIGHT_BLUE_TERRACOTTA)
                .add(Items.YELLOW_TERRACOTTA)
                .add(Items.LIME_TERRACOTTA)
                .add(Items.PINK_TERRACOTTA)
                .add(Items.GRAY_TERRACOTTA)
                .add(Items.LIGHT_GRAY_TERRACOTTA)
                .add(Items.CYAN_TERRACOTTA)
                .add(Items.PURPLE_TERRACOTTA)
                .add(Items.BLUE_TERRACOTTA)
                .add(Items.BROWN_TERRACOTTA)
                .add(Items.GREEN_TERRACOTTA)
                .add(Items.RED_TERRACOTTA)
                .add(Items.BLACK_TERRACOTTA);
    }

    private void addPaxels(TagKey<Item> tag) {
        valueLookupBuilder(tag)
                .add(VPUItems.STONE_PAXEL.asItem())
                .add(VPUItems.IRON_PAXEL.asItem())
                .add(VPUItems.EMERALD_PAXEL.asItem())
                .add(VPUItems.DIAMOND_PAXEL.asItem())
                .add(VPUItems.NETHERITE_PAXEL.asItem());
    }
}