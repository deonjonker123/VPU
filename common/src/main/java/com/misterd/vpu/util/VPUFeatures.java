package com.misterd.vpu.util;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.block.custom.BrazierBlock;
import com.misterd.vpu.block.custom.EffigyBlock;
import com.misterd.vpu.block.custom.FilteredHopperBlock;
import com.misterd.vpu.block.custom.RopeBlock;
import com.misterd.vpu.block.custom.TieredBarrelBlock;
import com.misterd.vpu.block.custom.TieredChestBlock;
import com.misterd.vpu.item.custom.ChestUpgradeItem;
import com.misterd.vpu.item.custom.ObsidianBoatItem;
import com.misterd.vpu.item.custom.PaxelItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class VPUFeatures {

    public static VanillaplusutilsConfig.Features config() {
        return Vanillaplusutils.config().features;
    }

    public static boolean isEnabled(Item item) {
        VanillaplusutilsConfig.Features features = config();
        Block block = Block.byItem(item);

        if (item instanceof ChestUpgradeItem || block instanceof TieredChestBlock || block instanceof TieredBarrelBlock) return features.chestsAndBarrels;
        if (block instanceof FilteredHopperBlock) return features.hoppers;
        if (block instanceof EffigyBlock) return features.effigies;
        if (block instanceof RopeBlock) return features.ropes;
        if (block instanceof BrazierBlock) return features.braziers;
        if (item instanceof ObsidianBoatItem) return features.obsidianBoats;
        if (item instanceof PaxelItem && !features.paxels) return false;
        return features.emeraldGear || !isEmeraldGear(item);
    }

    public static boolean isAdvancementEnabled(String name) {
        VanillaplusutilsConfig.Features features = config();
        return switch (name) {
            case VPUAdvancements.CHEST_UPGRADE -> features.chestsAndBarrels;
            case VPUAdvancements.EFFIGY -> features.effigies;
            case VPUAdvancements.REAPING, VPUAdvancements.SPAWNER_PICKUP, VPUAdvancements.SPAWNER_UPGRADE,
                 VPUAdvancements.SPAWNER_MAX, VPUAdvancements.SPAWNER_REDSTONE -> features.spawners;
            case VPUAdvancements.REROLL_ENCHANTMENTS, VPUAdvancements.CATALYST,
                 VPUAdvancements.EXTRACT_ENCHANTMENT, VPUAdvancements.ANVIL_REPAIR -> features.enchanting;
            default -> true;
        };
    }

    private static boolean isEmeraldGear(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return id.getNamespace().equals(Vanillaplusutils.MOD_ID) && id.getPath().startsWith("emerald_");
    }
}