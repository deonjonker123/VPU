package com.misterd.vpu.event;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.enchantment.VPUEnchantments;
import com.misterd.vpu.tag.VPUEntityTags;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class Reaping {

    public static void onDropLoot(LivingEntity entity, DamageSource source) {
        if (!VPUFeatures.config().spawners) return;

        ItemStack weapon = source.getWeaponItem();
        if (weapon == null || !(source.getEntity() instanceof Player player) || entity.getType().is(VPUEntityTags.REAPING_BLACKLIST)) return;

        int level = getLevel(entity, weapon);
        if (level <= 0 || entity.getRandom().nextInt(100) >= level * Vanillaplusutils.config().reapingPercentPerLevel) return;

        SpawnEggItem egg = SpawnEggItem.byId(entity.getType());
        if (egg == null) return;

        entity.spawnAtLocation(egg);
        VPUAdvancements.award(player, VPUAdvancements.REAPING);
    }

    private static int getLevel(LivingEntity entity, ItemStack weapon) {
        return entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .get(VPUEnchantments.REAPING)
                .map(reaping -> EnchantmentHelper.getItemEnchantmentLevel(reaping, weapon))
                .orElse(0);
    }
}