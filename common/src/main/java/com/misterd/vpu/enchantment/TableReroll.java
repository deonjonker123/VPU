package com.misterd.vpu.enchantment;

import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;

public class TableReroll {

    public static final int BUTTON_ID = 3;
    public static final int LAPIS_COST = 1;
    public static final int XP_COST = 10;

    public static boolean canReroll(EnchantmentMenu menu, Player player) {
        if (!VPUFeatures.config().enchanting) return false;
        if (menu.costs[0] <= 0 && menu.costs[1] <= 0 && menu.costs[2] <= 0) return false;
        return player.hasInfiniteMaterials() || menu.getGoldCount() >= LAPIS_COST && hasEnoughPoints(player);
    }

    private static boolean hasEnoughPoints(Player player) {
        if (player.experienceLevel > 1) return true;
        int points = Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
        return points + (player.experienceLevel == 1 ? 7 : 0) >= XP_COST;
    }
}