package com.misterd.vpu.enchantment;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public class VPUEnchantments {
    public static final ResourceKey<Enchantment> REAPING = ResourceKey.create(Registries.ENCHANTMENT, Vanillaplusutils.id("reaping"));
}