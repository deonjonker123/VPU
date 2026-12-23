package com.misterd.vpu.enchantment;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Catalysts {

    private static final int[] COSTS = {3, 5, 7};

    public static final List<Catalyst> ALL = List.of(
            of(Enchantments.SHARPNESS, Items.DIAMOND),
            of(Enchantments.SMITE, Items.BONE_BLOCK),
            of(Enchantments.BANE_OF_ARTHROPODS, Items.FERMENTED_SPIDER_EYE),
            of(Enchantments.FIRE_ASPECT, Items.BLAZE_POWDER),
            of(Enchantments.KNOCKBACK, Items.PISTON),
            of(Enchantments.LOOTING, Items.RABBIT_FOOT),
            of(Enchantments.SWEEPING_EDGE, Items.QUARTZ_BLOCK),

            potion(Enchantments.PROTECTION, List.of(Potions.REGENERATION, Potions.LONG_REGENERATION, Potions.STRONG_REGENERATION)),
            potion(Enchantments.FIRE_PROTECTION, List.of(Potions.FIRE_RESISTANCE, Potions.LONG_FIRE_RESISTANCE)),
            potion(Enchantments.BLAST_PROTECTION, List.of(Potions.STRENGTH, Potions.LONG_STRENGTH, Potions.STRONG_STRENGTH)),
            potion(Enchantments.PROJECTILE_PROTECTION, List.of(Potions.SWIFTNESS, Potions.LONG_SWIFTNESS, Potions.STRONG_SWIFTNESS)),
            potion(Enchantments.FEATHER_FALLING, List.of(Potions.SLOW_FALLING, Potions.LONG_SLOW_FALLING)),
            of(Enchantments.THORNS, Items.CACTUS),
            potion(Enchantments.RESPIRATION, List.of(Potions.WATER_BREATHING, Potions.LONG_WATER_BREATHING)),
            potion(Enchantments.AQUA_AFFINITY, List.of(Potions.TURTLE_MASTER, Potions.LONG_TURTLE_MASTER, Potions.STRONG_TURTLE_MASTER)),
            of(Enchantments.DEPTH_STRIDER, Items.PRISMARINE_CRYSTALS),

            of(Enchantments.EFFICIENCY, Items.REDSTONE_BLOCK),
            of(Enchantments.FORTUNE, Items.EMERALD_BLOCK),
            of(Enchantments.SILK_TOUCH, Items.GLASS),
            of(Enchantments.UNBREAKING, Items.OBSIDIAN),

            of(Enchantments.POWER, Items.GLOWSTONE_DUST),
            of(Enchantments.PUNCH, Items.SLIME_BALL),
            of(Enchantments.FLAME, Items.FIRE_CHARGE),
            of(Enchantments.INFINITY, Items.GHAST_TEAR),
            of(Enchantments.MULTISHOT, Items.FIREWORK_ROCKET),
            of(Enchantments.PIERCING, Items.ARROW),
            of(Enchantments.QUICK_CHARGE, Items.SUGAR),

            of(Enchantments.LOYALTY, Items.LEAD),
            of(Enchantments.RIPTIDE, Items.WIND_CHARGE),
            of(Enchantments.CHANNELING, Items.LIGHTNING_ROD),
            of(Enchantments.IMPALING, Items.PRISMARINE_SHARD),

            of(Enchantments.LUCK_OF_THE_SEA, Items.HEART_OF_THE_SEA),
            of(Enchantments.LURE, Items.NAUTILUS_SHELL),

            of(Enchantments.DENSITY, Items.IRON_BLOCK),
            of(Enchantments.BREACH, Items.BREEZE_ROD)
    );

    private static Catalyst of(ResourceKey<Enchantment> enchantment, Item item) {
        return new Catalyst(enchantment, item, List.of());
    }

    private static Catalyst potion(ResourceKey<Enchantment> enchantment, List<Holder<Potion>> potions) {
        return new Catalyst(enchantment, Items.POTION, potions);
    }

    public static Optional<Catalyst> find(ItemStack stack) {
        return ALL.stream().filter(catalyst -> catalyst.matches(stack)).findFirst();
    }

    public static Optional<Holder.Reference<Enchantment>> getActive(HolderLookup.Provider registries, ItemStack item, ItemStack catalyst) {
        return find(catalyst)
                .flatMap(found -> found.getEnchantment(registries))
                .filter(enchantment -> appliesTo(enchantment, item));
    }

    private static boolean appliesTo(Holder<Enchantment> enchantment, ItemStack item) {
        return !item.is(Items.BOOK) && enchantment.value().isPrimaryItem(item);
    }

    public static int getCost(int option) {
        return COSTS[option];
    }

    public static int getAffordableOptions(int catalysts) {
        int options = 0;
        while (options < COSTS.length && catalysts >= COSTS[options]) options++;
        return options;
    }

    public static List<EnchantmentInstance> apply(Holder<Enchantment> enchantment, List<EnchantmentInstance> rolled, ItemStack item, int cost, int seed) {
        List<EnchantmentInstance> result = new ArrayList<>();
        result.add(new EnchantmentInstance(enchantment, rollLevel(enchantment.value(), item, cost, seed)));
        rolled.stream().filter(other -> Enchantment.areCompatible(enchantment, other.enchantment)).forEach(result::add);
        return result;
    }

    private static int rollLevel(Enchantment enchantment, ItemStack item, int cost, int seed) {
        RandomSource random = RandomSource.create(seed);
        int bonus = item.getItem().getEnchantmentValue() / 4 + 1;
        int power = cost + 1 + random.nextInt(bonus) + random.nextInt(bonus);
        float spread = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
        power = Math.max(1, Math.round(power + power * spread));

        for (int level = enchantment.getMaxLevel(); level > enchantment.getMinLevel(); level--) {
            if (power >= enchantment.getMinCost(level)) return level;
        }
        return enchantment.getMinLevel();
    }

    public static List<Component> getSlotTooltip(HolderLookup.Provider registries, ItemStack item) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("tooltip.vpu.catalyst"));

        if (item.isEmpty()) {
            lines.add(Component.translatable("tooltip.vpu.catalyst.no_item").withStyle(ChatFormatting.GRAY));
            return lines;
        }
        if (item.is(Items.BOOK)) {
            lines.add(Component.translatable("tooltip.vpu.catalyst.book").withStyle(ChatFormatting.RED));
            return lines;
        }
        if (item.isEnchantable()) {
            for (Catalyst catalyst : ALL) {
                catalyst.getEnchantment(registries)
                        .filter(enchantment -> appliesTo(enchantment, item))
                        .ifPresent(enchantment -> lines.add(Component.translatable("tooltip.vpu.catalyst.entry",
                                enchantment.value().description(), catalyst.getName()).withStyle(ChatFormatting.GRAY)));
            }
        }
        if (lines.size() == 1) lines.add(Component.translatable("tooltip.vpu.catalyst.none").withStyle(ChatFormatting.GRAY));
        return lines;
    }
}