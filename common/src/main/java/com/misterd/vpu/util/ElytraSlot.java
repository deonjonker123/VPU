package com.misterd.vpu.util;

import net.blay09.mods.balm.Balm;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;

public class ElytraSlot {
    public static final String PACK = "elytra_slot";

    private static final List<String> OTHER_MODS = List.of("elytraslot", "elytra_trinket", "accessoriescompatvanilla");

    public static boolean isActive() {
        return VPUFeatures.config().elytraSlot && OTHER_MODS.stream().noneMatch(Balm.platform()::isModLoaded);
    }

    public static ItemStack getFlying(LivingEntity wearer, ItemStack chest) {
        return canFly(chest) ? chest : findOr(wearer, chest, ElytraSlot::canFly);
    }

    public static ItemStack getVisible(LivingEntity wearer, ItemStack chest) {
        return chest.has(DataComponents.GLIDER) ? chest : findOr(wearer, chest, ElytraSlot::isElytra);
    }

    private static ItemStack findOr(LivingEntity wearer, ItemStack chest, Predicate<ItemStack> filter) {
        if (!(wearer instanceof Player player)) return chest;
        ItemStack elytra = Balm.modSupport().trinkets().findEquipped(player, filter);
        return elytra.isEmpty() || !isActive() ? chest : elytra;
    }

    private static boolean isElytra(ItemStack stack) {
        return stack.is(Items.ELYTRA);
    }

    private static boolean canFly(ItemStack stack) {
        return isElytra(stack) && LivingEntity.canGlideUsing(stack, EquipmentSlot.CHEST);
    }
}