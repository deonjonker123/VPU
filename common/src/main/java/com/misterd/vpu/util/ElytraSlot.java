package com.misterd.vpu.util;

import net.blay09.mods.balm.api.Balm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Predicate;

public class ElytraSlot {
    public static final String PACK = "elytra_slot";

    private static final List<String> OTHER_MODS = List.of("elytraslot", "elytra_trinket", "accessoriescompatvanilla");

    public static boolean isActive() {
        return VPUFeatures.config().elytraSlot && OTHER_MODS.stream().noneMatch(Balm::isModLoaded);
    }

    public static ItemStack getFlying(LivingEntity wearer, ItemStack chest) {
        return canFly(chest) ? chest : findOr(wearer, chest, ElytraSlot::canFly);
    }

    public static ItemStack getVisible(LivingEntity wearer, ItemStack chest) {
        return chest.getItem() instanceof ElytraItem ? chest : findOr(wearer, chest, ElytraSlot::isElytra);
    }

    private static ItemStack findOr(LivingEntity wearer, ItemStack chest, Predicate<ItemStack> filter) {
        if (!(wearer instanceof Player player)) return chest;
        ItemStack elytra = Balm.getModSupport().trinkets().findEquipped(player, filter);
        return elytra.isEmpty() || !isActive() ? chest : elytra;
    }

    private static boolean isElytra(ItemStack stack) {
        return stack.is(Items.ELYTRA);
    }

    private static boolean canFly(ItemStack stack) {
        return isElytra(stack) && ElytraItem.isFlyEnabled(stack);
    }
}