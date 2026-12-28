package com.misterd.vpu.util;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.VanillaplusutilsConfig.SpawnerLevel;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class SpawnerUpgrade {
    public static final int MAX_LEVEL = 3;

    public static final int VANILLA_MIN_DELAY = 200;
    public static final int VANILLA_MAX_DELAY = 800;
    public static final int VANILLA_PLAYER_RANGE = 16;
    public static final int VANILLA_MOB_LIMIT = 6;
    public static final int VANILLA_MOBS_PER_SPAWN = 4;

    private static final String LEVEL_TAG = "vpu:upgrade_level";
    private static final String REDSTONE_CONTROL_TAG = "vpu:redstone_control";

    public static int getLevel(CompoundTag tag) {
        return Mth.clamp(tag.getInt(LEVEL_TAG), 0, MAX_LEVEL);
    }

    public static void setLevel(CompoundTag tag, int level) {
        tag.putInt(LEVEL_TAG, level);
    }

    public static boolean canUpgrade(CompoundTag tag) {
        int level = getLevel(tag);
        return level == 0 ? hasVanillaStats(tag) : level < MAX_LEVEL;
    }

    private static boolean hasVanillaStats(CompoundTag tag) {
        return tag.getShort("MinSpawnDelay") == VANILLA_MIN_DELAY
                && tag.getShort("MaxSpawnDelay") == VANILLA_MAX_DELAY
                && tag.getShort("RequiredPlayerRange") == VANILLA_PLAYER_RANGE;
    }

    public static SpawnerLevel getStats(int level) {
        VanillaplusutilsConfig config = Vanillaplusutils.config();
        return switch (level) {
            case 1 -> config.spawnerLevel1;
            case 2 -> config.spawnerLevel2;
            case 3 -> config.spawnerLevel3;
            default -> throw new IllegalArgumentException("Unknown spawner level: " + level);
        };
    }

    public static boolean hasRedstoneControl(CompoundTag tag) {
        return tag.getBoolean(REDSTONE_CONTROL_TAG);
    }

    public static void addRedstoneControl(CompoundTag tag) {
        tag.putBoolean(REDSTONE_CONTROL_TAG, true);
    }

    public static List<Component> tooltip(CompoundTag tag) {
        List<Component> tooltip = new ArrayList<>();
        if (!VPUFeatures.config().spawners) return tooltip;

        int level = getLevel(tag);
        if (level > 0) {
            SpawnerLevel stats = getStats(level);
            tooltip.add(Component.translatable("tooltip.vpu.spawner.upgrade", level, MAX_LEVEL).withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.translatable("tooltip.vpu.spawner.delay", stats.getMinDelay(), stats.getMaxDelay()).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.vpu.spawner.mobs_per_spawn", stats.getMobsPerSpawn()).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.vpu.spawner.range", stats.getPlayerRange()).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.vpu.spawner.mob_limit", stats.getMobLimit()).withStyle(ChatFormatting.GRAY));
        }
        if (hasRedstoneControl(tag)) {
            tooltip.add(Component.translatable("tooltip.vpu.spawner.redstone_control").withStyle(ChatFormatting.RED));
        }
        return tooltip;
    }
}