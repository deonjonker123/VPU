package com.misterd.vpu.enchantment;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record Catalyst(ResourceKey<Enchantment> enchantment, Item item, List<Holder<Potion>> potions) {

    private static final List<Item> POTION_ITEMS = List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);

    public boolean matches(ItemStack stack) {
        if (potions.isEmpty()) return stack.is(item);
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && POTION_ITEMS.contains(stack.getItem()) && potions.stream().anyMatch(contents::is);
    }

    public Optional<Holder.Reference<Enchantment>> getEnchantment(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Registries.ENCHANTMENT).get(enchantment);
    }

    public List<ItemStack> getStacks() {
        if (potions.isEmpty()) return List.of(new ItemStack(item));

        List<ItemStack> stacks = new ArrayList<>();
        for (Item potionItem : POTION_ITEMS) {
            for (Holder<Potion> potion : potions) {
                stacks.add(PotionContents.createItemStack(potionItem, potion));
            }
        }
        return stacks;
    }

    public Component getName() {
        return getStacks().getFirst().getHoverName();
    }
}