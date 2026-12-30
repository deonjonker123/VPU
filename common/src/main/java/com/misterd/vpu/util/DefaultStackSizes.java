package com.misterd.vpu.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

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
            Items.SADDLE
    );

    private static final Set<Item> FULL_STACKS = Set.of(
            Items.ENDER_PEARL,
            Items.SNOWBALL,
            Items.EGG,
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
        return BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
    }

    private static boolean isSmallStack(Item item) {
        return SMALL_STACKS.contains(item) || item instanceof MinecartItem || item instanceof BoatItem || item instanceof BedItem || isMountArmor(item);
    }

    private static boolean isMountArmor(Item item) {
        return item instanceof ArmorItem armor && armor.getType() == ArmorItem.Type.BODY && !item.components().has(DataComponents.MAX_DAMAGE);
    }

    private static boolean isFullStack(Item item) {
        return FULL_STACKS.contains(item) || item instanceof SignItem || item instanceof BannerItem;
    }
}