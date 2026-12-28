package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.*;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.function.Consumer;

public class VPUCreativeTabs {
    public static final Holder<CreativeModeTab> VPU = Vanillaplusutils.creativeTabs.register("vpu_creativetab",
            builder -> builder.icon(() -> new ItemStack(VPUBlocks.CHARCOAL_BLOCK))
                    .title(Component.translatable("creativetab.vpu"))
                    .displayItems((parameters, tab) -> {
                        Consumer<ItemLike> output = hideDisabled(tab);
                        VPUBlocks.CHESTS.values().forEach(output::accept);
                        VPUBlocks.BARRELS.values().forEach(output::accept);
                        output.accept(VPUBlocks.KILN);
                        output.accept(VPUBlocks.FILTERED_HOPPER);
                        output.accept(VPUBlocks.FAST_HOPPER);
                        output.accept(VPUBlocks.SCONCE);
                        VPUBlocks.COPPER_SCONCES.values().forEach(output::accept);
                        VPUBlocks.WAXED_COPPER_SCONCES.values().forEach(output::accept);
                        VPUDecorBlocks.BRAZIERS.forEach(output::accept);
                        output.accept(VPUUtilityBlocks.REDSTONE_COG);
                        output.accept(VPUUtilityBlocks.REDSTONE_CLOCK);
                        output.accept(VPUUtilityBlocks.XP_BANK);
                        VPUBlocks.EFFIGIES.values().forEach(output::accept);
                        output.accept(VPUBlocks.CHARCOAL_BLOCK);
                        output.accept(VPUItems.STONE_PAXEL);
                        output.accept(VPUItems.IRON_PAXEL);
                        output.accept(VPUItems.EMERALD_PAXEL);
                        output.accept(VPUItems.DIAMOND_PAXEL);
                        output.accept(VPUItems.NETHERITE_PAXEL);
                        output.accept(VPUItems.EMERALD_SWORD);
                        output.accept(VPUItems.EMERALD_PICKAXE);
                        output.accept(VPUItems.EMERALD_AXE);
                        output.accept(VPUItems.EMERALD_SHOVEL);
                        output.accept(VPUItems.EMERALD_HOE);
                        output.accept(VPUItems.EMERALD_HELMET);
                        output.accept(VPUItems.EMERALD_CHESTPLATE);
                        output.accept(VPUItems.EMERALD_LEGGINGS);
                        output.accept(VPUItems.EMERALD_BOOTS);
                        output.accept(VPUItems.EMERALD_HORSE_ARMOR);
                        output.accept(VPUItems.BUILDERS_TROWEL);
                        output.accept(VPUItems.CRAFTING_TABLE_ON_A_STICK);
                        output.accept(VPUDecorBlocks.ROPE);
                        output.accept(VPUItems.OBSIDIAN_BOAT);
                        output.accept(VPUItems.OBSIDIAN_CHEST_BOAT);
                        output.accept(VPUItems.IRON_CHEST_UPGRADE);
                        output.accept(VPUItems.EMERALD_CHEST_UPGRADE);
                        output.accept(VPUItems.DIAMOND_CHEST_UPGRADE);
                        output.accept(VPUItems.NETHERITE_CHEST_UPGRADE);
                        output.accept(VPUItems.COAL_BITS);
                        output.accept(VPUItems.CHARCOAL_BITS);
                        VPUCobblemonItems.ITEMS.forEach(output::accept);
                        VPUBackportItems.ITEMS.forEach(output::accept);
                    })).asHolder();

    public static final Holder<CreativeModeTab> VPU_BUILDING = Vanillaplusutils.creativeTabs.register("vpu_building_creativetab",
            builder -> builder.icon(() -> new ItemStack(VPUBlocks.OAK_VERTICAL_SLAB))
                    .title(Component.translatable("creativetab.vpu.building"))
                    .displayItems((parameters, output) -> {
                        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(output::accept);
                        VPUBlocks.STONE_VERTICAL_SLABS.keySet().forEach(output::accept);
                        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> output.accept(copper.slab()));
                        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> output.accept(copper.waxedSlab()));
                        VPUBackportBlocks.VERTICAL_SLABS.forEach(output::accept);
                        VPUCobblemonBlocks.VERTICAL_SLABS.forEach(output::accept);
                        VPUPostBlocks.WOOD_POSTS.keySet().forEach(output::accept);
                        VPUPostBlocks.STONE_POSTS.keySet().forEach(output::accept);
                        VPUPostBlocks.COPPER_POSTS.forEach(copper -> output.accept(copper.post()));
                        VPUPostBlocks.CUT_COPPER_POSTS.forEach(copper -> output.accept(copper.post()));
                        VPUPostBlocks.COPPER_POSTS.forEach(copper -> output.accept(copper.waxedPost()));
                        VPUPostBlocks.CUT_COPPER_POSTS.forEach(copper -> output.accept(copper.waxedPost()));
                        VPUPostBlocks.COMPAT_POSTS.forEach(output::accept);
                        VPUBlocks.WOOD_WALLS.keySet().forEach(output::accept);
                        VPUBackportBlocks.WALLS.forEach(output::accept);
                        VPUCobblemonBlocks.WALLS.forEach(output::accept);
                        output.accept(VPUGlassBlocks.TINTED_GLASS_PANE);
                    })).asHolder();

    private static Consumer<ItemLike> hideDisabled(CreativeModeTab.Output output) {
        return item -> {
            if (VPUFeatures.isEnabled(item.asItem())) output.accept(item);
        };
    }

    public static void register() {}
}