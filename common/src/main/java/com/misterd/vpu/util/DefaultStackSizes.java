package com.misterd.vpu.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;

import java.util.Set;
import java.util.function.BiConsumer;

public class DefaultStackSizes {
    private static final int SMALL = 16;
    private static final int FULL = 64;

    private static final Set<Item> SMALL_STACKS = Set.of(
            Items.POTION,
            Items.SPLASH_POTION,
            Items.LINGERING_POTION,
            Items.WATER_BUCKET,
            Items.LAVA_BUCKET,
            Items.MILK_BUCKET,
            Items.POWDER_SNOW_BUCKET,
            Items.MUSHROOM_STEW,
            Items.RABBIT_STEW,
            Items.BEETROOT_SOUP,
            Items.SADDLE,
            Items.LEATHER_HORSE_ARMOR,
            Items.COPPER_HORSE_ARMOR,
            Items.IRON_HORSE_ARMOR,
            Items.GOLDEN_HORSE_ARMOR,
            Items.DIAMOND_HORSE_ARMOR,
            Items.NETHERITE_HORSE_ARMOR,
            Items.COPPER_NAUTILUS_ARMOR,
            Items.IRON_NAUTILUS_ARMOR,
            Items.GOLDEN_NAUTILUS_ARMOR,
            Items.DIAMOND_NAUTILUS_ARMOR,
            Items.NETHERITE_NAUTILUS_ARMOR
    );

    private static final Set<Item> FULL_STACKS = Set.of(
            Items.ENDER_PEARL,
            Items.SNOWBALL,
            Items.EGG,
            Items.BLUE_EGG,
            Items.BROWN_EGG,
            Items.HONEY_BOTTLE
    );

    public static void apply(BiConsumer<Item, Integer> modifier) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (!isVanilla(item)) continue;
            if (isSmallStack(item)) modifier.accept(item, SMALL);
            if (isFullStack(item)) modifier.accept(item, FULL);
        }
    }

    private static boolean isVanilla(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(Identifier.DEFAULT_NAMESPACE);
    }

    private static boolean isSmallStack(Item item) {
        return SMALL_STACKS.contains(item) || item instanceof MinecartItem || item instanceof BoatItem || Block.byItem(item) instanceof BedBlock;
    }

    private static boolean isFullStack(Item item) {
        return FULL_STACKS.contains(item) || Block.byItem(item) instanceof SignBlock || item instanceof BannerItem;
    }
}