package com.misterd.vpu.tag;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public class VPUEntityTags {
    public static final TagKey<EntityType<?>> REAPING_BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, Vanillaplusutils.id("reaping_blacklist"));
    public static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("c", "bosses"));
}