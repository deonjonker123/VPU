package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBackportBlocks;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.item.VPUBackportItems;
import com.misterd.vpu.item.VPUItems;
import com.misterd.vpu.tag.VPUItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class VPUItemTagsProvider extends FabricTagProvider.ItemTagProvider {
    public VPUItemTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addPaxels(ItemTags.PICKAXES);
        addPaxels(ItemTags.AXES);
        addPaxels(ItemTags.SHOVELS);
        addPaxels(ItemTags.CLUSTER_MAX_HARVESTABLES);
        getOrCreateTagBuilder(ItemTags.SWORDS).add(VPUItems.EMERALD_SWORD.asItem());
        getOrCreateTagBuilder(ItemTags.PICKAXES).add(VPUItems.EMERALD_PICKAXE.asItem());
        getOrCreateTagBuilder(ItemTags.AXES).add(VPUItems.EMERALD_AXE.asItem());
        getOrCreateTagBuilder(ItemTags.SHOVELS).add(VPUItems.EMERALD_SHOVEL.asItem());
        getOrCreateTagBuilder(ItemTags.HOES).add(VPUItems.EMERALD_HOE.asItem());
        getOrCreateTagBuilder(ItemTags.CLUSTER_MAX_HARVESTABLES).add(VPUItems.EMERALD_PICKAXE.asItem());
        getOrCreateTagBuilder(ItemTags.HEAD_ARMOR).add(VPUItems.EMERALD_HELMET.asItem());
        getOrCreateTagBuilder(ItemTags.CHEST_ARMOR).add(VPUItems.EMERALD_CHESTPLATE.asItem());
        getOrCreateTagBuilder(ItemTags.LEG_ARMOR).add(VPUItems.EMERALD_LEGGINGS.asItem());
        getOrCreateTagBuilder(ItemTags.FOOT_ARMOR).add(VPUItems.EMERALD_BOOTS.asItem());
        getOrCreateTagBuilder(ItemTags.TRIMMABLE_ARMOR)
                .add(VPUItems.EMERALD_HELMET.asItem())
                .add(VPUItems.EMERALD_CHESTPLATE.asItem())
                .add(VPUItems.EMERALD_LEGGINGS.asItem())
                .add(VPUItems.EMERALD_BOOTS.asItem());
        getOrCreateTagBuilder(VPUItemTags.SPEARS).addOptional(Vanillaplusutils.id(VPUBackportItems.EMERALD_SPEAR));
        getOrCreateTagBuilder(VPUItemTags.CURIOS_CRAFTING_STICK).add(VPUItems.CRAFTING_TABLE_ON_A_STICK.asItem());
        getOrCreateTagBuilder(VPUItemTags.TRINKETS_CRAFTING_STICK).add(VPUItems.CRAFTING_TABLE_ON_A_STICK.asItem());

        var woodenSlabs = getOrCreateTagBuilder(ItemTags.WOODEN_SLABS);
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> woodenSlabs.add(slab.asItem()));
        VPUCobblemonBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> woodenSlabs.addOptional(Vanillaplusutils.id(slab)));
        VPUBackportBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> woodenSlabs.addOptional(Vanillaplusutils.id(slab)));

        var walls = getOrCreateTagBuilder(ItemTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(wall.asItem()));
        VPUCobblemonBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.addOptional(Vanillaplusutils.id(wall)));
        VPUBackportBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.addOptional(Vanillaplusutils.id(wall)));

        var dampening = getOrCreateTagBuilder(ItemTags.DAMPENS_VIBRATIONS);
        VPUBackportBlocks.WOOL_VERTICAL_SLABS.keySet().forEach(slab -> {
            dampening.addOptional(Vanillaplusutils.id(slab));
            dampening.addOptional(Vanillaplusutils.id(VPUPostBlocks.getPostName(slab)));
        });

        var nonFlammable = getOrCreateTagBuilder(ItemTags.NON_FLAMMABLE_WOOD)
                .add(VPUBlocks.CRIMSON_VERTICAL_SLAB.asItem())
                .add(VPUBlocks.WARPED_VERTICAL_SLAB.asItem())
                .add(VPUBlocks.CRIMSON_WALL.asItem())
                .add(VPUBlocks.WARPED_WALL.asItem());
        VPUPostBlocks.WOOD_POSTS.forEach((post, slab) -> {
            if (slab == VPUBlocks.CRIMSON_VERTICAL_SLAB || slab == VPUBlocks.WARPED_VERTICAL_SLAB) nonFlammable.add(post.asItem());
        });

        getOrCreateTagBuilder(VPUItemTags.KILN_SMELTABLES)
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
        getOrCreateTagBuilder(tag)
                .add(VPUItems.STONE_PAXEL.asItem())
                .add(VPUItems.IRON_PAXEL.asItem())
                .add(VPUItems.EMERALD_PAXEL.asItem())
                .add(VPUItems.DIAMOND_PAXEL.asItem())
                .add(VPUItems.NETHERITE_PAXEL.asItem());
    }
}