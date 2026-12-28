package com.misterd.vpu.tag;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class VPUItemTags {
    public static final TagKey<Item> KILN_SMELTABLES = TagKey.create(Registries.ITEM, Vanillaplusutils.id("kiln_smeltables"));
    public static final TagKey<Item> CURIOS_CRAFTING_STICK = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("curios", "crafting_stick"));
    public static final TagKey<Item> TRINKETS_CRAFTING_STICK = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("trinkets", "vpu/crafting_stick"));
    public static final TagKey<Item> SPEARS = TagKey.create(Registries.ITEM, ResourceLocation.withDefaultNamespace("spears"));
}