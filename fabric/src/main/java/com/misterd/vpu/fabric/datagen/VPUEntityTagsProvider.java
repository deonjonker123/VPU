package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.tag.VPUEntityTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityType;

import java.util.concurrent.CompletableFuture;

public class VPUEntityTagsProvider extends FabricTagProvider.EntityTypeTagProvider {
    public VPUEntityTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        getOrCreateTagBuilder(VPUEntityTags.REAPING_BLACKLIST)
                .add(EntityType.WARDEN)
                .add(EntityType.WITHER)
                .add(EntityType.ENDER_DRAGON)
                .add(EntityType.RAVAGER)
                .add(EntityType.IRON_GOLEM)
                .add(EntityType.VILLAGER)
                .add(EntityType.WANDERING_TRADER)
                .add(EntityType.PHANTOM);
    }
}