package com.misterd.vpu.util;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public enum SpawnerUpgrade {
    NONE(200, 800, 16, 6),
    FIRST(160, 600, 24, 8),
    SECOND(100, 400, 32, 12),
    THIRD(60, 200, 48, 24),
    FOURTH(40, 120, 64, 32),
    FIFTH(20, 60, 64, 32);

    private final int minDelay;
    private final int maxDelay;
    private final int playerRange;
    private final int maxNearbyMobs;

    SpawnerUpgrade(int minDelay, int maxDelay, int playerRange, int maxNearbyMobs) {
        this.minDelay = minDelay;
        this.maxDelay = maxDelay;
        this.playerRange = playerRange;
        this.maxNearbyMobs = maxNearbyMobs;
    }

    @Nullable
    public static SpawnerUpgrade of(int minDelay, int maxDelay, int playerRange) {
        for (SpawnerUpgrade upgrade : values()) {
            if (upgrade.minDelay == minDelay && upgrade.maxDelay == maxDelay && upgrade.playerRange == playerRange) return upgrade;
        }
        return null;
    }

    @Nullable
    public static SpawnerUpgrade of(CompoundTag tag) {
        return of(tag.getShort("MinSpawnDelay"), tag.getShort("MaxSpawnDelay"), tag.getShort("RequiredPlayerRange"));
    }

    public static List<Component> tooltip(CompoundTag tag) {
        SpawnerUpgrade upgrade = of(tag);
        if (upgrade == null || upgrade == NONE) return List.of();

        return List.of(
                Component.translatable("tooltip.vpu.spawner.upgrade", upgrade.ordinal(), FIFTH.ordinal()).withStyle(ChatFormatting.LIGHT_PURPLE),
                Component.translatable("tooltip.vpu.spawner.delay", seconds(upgrade.minDelay), seconds(upgrade.maxDelay)).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.vpu.spawner.range", upgrade.playerRange).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.vpu.spawner.mob_limit", upgrade.maxNearbyMobs).withStyle(ChatFormatting.GRAY)
        );
    }

    private static String seconds(int ticks) {
        return ticks % 20 == 0 ? String.valueOf(ticks / 20) : String.valueOf(ticks / 20.0);
    }

    @Nullable
    public SpawnerUpgrade next() {
        return this == FIFTH ? null : values()[ordinal() + 1];
    }

    public void applyTo(CompoundTag tag) {
        tag.putShort("MinSpawnDelay", (short) minDelay);
        tag.putShort("MaxSpawnDelay", (short) maxDelay);
        tag.putShort("RequiredPlayerRange", (short) playerRange);
        tag.putShort("MaxNearbyEntities", (short) maxNearbyMobs);
        tag.putShort("Delay", (short) Math.min(tag.getShort("Delay"), maxDelay));
    }
}