package com.misterd.vpu.enchantment;

import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public record Extraction(int itemSlot, int choices, Holder<Enchantment> enchantment, int level) {

    @Nullable
    public static Extraction find(ItemStack first, ItemStack second, int selection) {
        if (!VPUFeatures.config().enchanting) return null;
        if (first.is(Items.BOOK)) return create(1, second, selection);
        return second.is(Items.BOOK) ? create(0, first, selection) : null;
    }

    @Nullable
    private static Extraction create(int itemSlot, ItemStack item, int selection) {
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(item);
        int minimum = item.is(Items.ENCHANTED_BOOK) ? 2 : 1;
        if (item.getCount() != 1 || enchantments.size() < minimum) return null;

        List<Holder<Enchantment>> choices = new ArrayList<>(enchantments.keySet());
        choices.sort(Comparator.comparing(Holder::getRegisteredName));
        Holder<Enchantment> chosen = choices.get(Math.floorMod(selection, choices.size()));
        return new Extraction(itemSlot, choices.size(), chosen, enchantments.getLevel(chosen));
    }

    public int bookSlot() {
        return 1 - itemSlot;
    }

    public int getCost() {
        int bookMultiplier = Math.max(1, enchantment.value().getAnvilCost() / 2);
        int bonus = enchantment.is(EnchantmentTags.CURSE) ? 3 : enchantment.is(EnchantmentTags.TREASURE) ? 2 : 1;
        return level * bookMultiplier * bonus;
    }

    public boolean canAfford(Player player) {
        return player.hasInfiniteMaterials() || player.experienceLevel >= getCost();
    }

    public ItemStack createBook() {
        return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, level));
    }

    public ItemStack removeFrom(ItemStack item) {
        ItemStack result = item.copy();
        EnchantmentHelper.updateEnchantments(result, enchantments -> enchantments.set(enchantment, 0));
        int penalty = result.getOrDefault(DataComponents.REPAIR_COST, 0);
        result.set(DataComponents.REPAIR_COST, Math.max(0, (penalty - 1) / 2));
        return result;
    }
}