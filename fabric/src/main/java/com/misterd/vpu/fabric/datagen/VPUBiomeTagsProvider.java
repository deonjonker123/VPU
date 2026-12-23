package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.tag.VPUBiomeTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import java.util.concurrent.CompletableFuture;

public class VPUBiomeTagsProvider extends FabricTagProvider<Biome> {
    public VPUBiomeTagsProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.BIOME, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        getOrCreateTagBuilder(VPUBiomeTags.HUSK_EFFIGY_SPAWNS)
                .add(Biomes.DESERT)
                .add(Biomes.BADLANDS)
                .add(Biomes.ERODED_BADLANDS)
                .add(Biomes.WOODED_BADLANDS)
                .addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "is_desert"))
                .addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "is_badlands"));

        getOrCreateTagBuilder(VPUBiomeTags.STRAY_EFFIGY_SPAWNS)
                .add(Biomes.SNOWY_PLAINS)
                .add(Biomes.ICE_SPIKES)
                .add(Biomes.SNOWY_TAIGA)
                .add(Biomes.SNOWY_BEACH)
                .add(Biomes.SNOWY_SLOPES)
                .add(Biomes.GROVE)
                .add(Biomes.JAGGED_PEAKS)
                .add(Biomes.FROZEN_PEAKS)
                .add(Biomes.FROZEN_RIVER)
                .add(Biomes.FROZEN_OCEAN)
                .add(Biomes.DEEP_FROZEN_OCEAN)
                .addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "is_snowy"));

        getOrCreateTagBuilder(VPUBiomeTags.BOGGED_EFFIGY_SPAWNS)
                .add(Biomes.SWAMP)
                .add(Biomes.MANGROVE_SWAMP)
                .addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "is_swamp"));
    }
}