package com.misterd.vpu.tag;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public class VPUBiomeTags {
    public static final TagKey<Biome> HUSK_EFFIGY_SPAWNS = TagKey.create(Registries.BIOME, Vanillaplusutils.id("husk_effigy_spawns"));
    public static final TagKey<Biome> STRAY_EFFIGY_SPAWNS = TagKey.create(Registries.BIOME, Vanillaplusutils.id("stray_effigy_spawns"));
    public static final TagKey<Biome> BOGGED_EFFIGY_SPAWNS = TagKey.create(Registries.BIOME, Vanillaplusutils.id("bogged_effigy_spawns"));
}