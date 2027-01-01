package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.item.VPUItems;
import com.misterd.vpu.tag.VPUItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class VPUItemTagsProvider extends FabricTagsProvider.ItemTagsProvider {
    public VPUItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    private static ResourceKey<Item> key(Item item) {
        return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addPaxels(ItemTags.PICKAXES);
        addPaxels(ItemTags.AXES);
        addPaxels(ItemTags.SHOVELS);
        addPaxels(ItemTags.CLUSTER_MAX_HARVESTABLES);
        builder(ItemTags.SWORDS).add(key(VPUItems.EMERALD_SWORD.asItem()));
        builder(ItemTags.SPEARS).add(key(VPUItems.EMERALD_SPEAR.asItem()));
        builder(ItemTags.PICKAXES).add(key(VPUItems.EMERALD_PICKAXE.asItem()));
        builder(ItemTags.AXES).add(key(VPUItems.EMERALD_AXE.asItem()));
        builder(ItemTags.SHOVELS).add(key(VPUItems.EMERALD_SHOVEL.asItem()));
        builder(ItemTags.HOES).add(key(VPUItems.EMERALD_HOE.asItem()));
        builder(ItemTags.CLUSTER_MAX_HARVESTABLES).add(key(VPUItems.EMERALD_PICKAXE.asItem()));
        builder(ItemTags.HEAD_ARMOR).add(key(VPUItems.EMERALD_HELMET.asItem()));
        builder(ItemTags.CHEST_ARMOR).add(key(VPUItems.EMERALD_CHESTPLATE.asItem()));
        builder(ItemTags.LEG_ARMOR).add(key(VPUItems.EMERALD_LEGGINGS.asItem()));
        builder(ItemTags.FOOT_ARMOR).add(key(VPUItems.EMERALD_BOOTS.asItem()));
        builder(ItemTags.TRIMMABLE_ARMOR)
                .add(key(VPUItems.EMERALD_HELMET.asItem()))
                .add(key(VPUItems.EMERALD_CHESTPLATE.asItem()))
                .add(key(VPUItems.EMERALD_LEGGINGS.asItem()))
                .add(key(VPUItems.EMERALD_BOOTS.asItem()));

        var woodenSlabs = builder(ItemTags.WOODEN_SLABS);
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> woodenSlabs.add(key(slab.asItem())));

        var walls = builder(ItemTags.WALLS);
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> walls.add(key(wall.asItem())));

        var dampening = builder(ItemTags.DAMPENS_VIBRATIONS);
        VPUBlocks.WOOL_VERTICAL_SLABS.keySet().forEach(slab -> dampening.add(key(slab.asItem())));
        VPUPostBlocks.WOOL_POSTS.keySet().forEach(post -> dampening.add(key(post.asItem())));

        var nonFlammable = builder(ItemTags.NON_FLAMMABLE_WOOD)
                .add(key(VPUBlocks.CRIMSON_VERTICAL_SLAB.asItem()))
                .add(key(VPUBlocks.WARPED_VERTICAL_SLAB.asItem()))
                .add(key(VPUBlocks.CRIMSON_WALL.asItem()))
                .add(key(VPUBlocks.WARPED_WALL.asItem()));
        VPUPostBlocks.WOOD_POSTS.forEach((post, slab) -> {
            if (slab == VPUBlocks.CRIMSON_VERTICAL_SLAB || slab == VPUBlocks.WARPED_VERTICAL_SLAB) nonFlammable.add(key(post.asItem()));
        });

        builder(VPUItemTags.KILN_SMELTABLES)
                .addOptionalTag(ItemTags.SMELTS_TO_GLASS)
                .add(key(Items.COBBLESTONE))
                .add(key(Items.STONE))
                .add(key(Items.STONE_BRICKS))
                .add(key(Items.COBBLED_DEEPSLATE))
                .add(key(Items.DEEPSLATE_BRICKS))
                .add(key(Items.DEEPSLATE_TILES))
                .add(key(Items.POLISHED_BLACKSTONE_BRICKS))
                .add(key(Items.NETHERRACK))
                .add(key(Items.NETHER_BRICKS))
                .add(key(Items.BASALT))
                .add(key(Items.SANDSTONE))
                .add(key(Items.RED_SANDSTONE))
                .add(key(Items.QUARTZ_BLOCK))
                .add(key(Items.CLAY))
                .add(key(Items.CLAY_BALL))
                .addAll(Items.DYED_TERRACOTTA.asList().stream().map(VPUItemTagsProvider::key));
    }

    private void addPaxels(TagKey<Item> tag) {
        builder(tag)
                .add(key(VPUItems.STONE_PAXEL.asItem()))
                .add(key(VPUItems.IRON_PAXEL.asItem()))
                .add(key(VPUItems.EMERALD_PAXEL.asItem()))
                .add(key(VPUItems.DIAMOND_PAXEL.asItem()))
                .add(key(VPUItems.NETHERITE_PAXEL.asItem()));
    }
}