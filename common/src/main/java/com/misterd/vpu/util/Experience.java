package com.misterd.vpu.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

public class Experience {

    public static int getTotal(Player player) {
        double level = player.experienceLevel;
        double points = level * level + 6.0 * level;
        if (level > 31) {
            points = 4.5 * level * level - 162.5 * level + 2220.0;
        } else if (level > 16) {
            points = 2.5 * level * level - 40.5 * level + 360.0;
        }
        return (int) (points + getProgress(player));
    }

    public static int getProgress(Player player) {
        return Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
    }

    public static MutableComponent getLabel(int experience) {
        return Component.translatable("tooltip.vpu.xp_bank", getLevel(experience), experience);
    }

    private static int getLevel(int experience) {
        int level = 0;
        while (experience >= getCost(level)) {
            experience -= getCost(level);
            level++;
        }
        return level;
    }

    private static int getCost(int level) {
        if (level >= 30) return 112 + (level - 30) * 9;
        if (level >= 15) return 37 + (level - 15) * 5;
        return 7 + level * 2;
    }
}