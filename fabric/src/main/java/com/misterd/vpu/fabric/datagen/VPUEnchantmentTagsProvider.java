package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.enchantment.VPUEnchantments;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.EnchantmentTags;

import java.util.concurrent.CompletableFuture;

public class VPUEnchantmentTagsProvider extends FabricTagProvider.EnchantmentTagProvider {
    public VPUEnchantmentTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        getOrCreateTagBuilder(EnchantmentTags.TREASURE).addOptional(VPUEnchantments.REAPING.location());
        getOrCreateTagBuilder(EnchantmentTags.ON_RANDOM_LOOT).addOptional(VPUEnchantments.REAPING.location());
        getOrCreateTagBuilder(EnchantmentTags.TRADEABLE).addOptional(VPUEnchantments.REAPING.location());
    }
}