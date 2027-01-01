package com.misterd.vpu.tag;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class VPUItemTags {
    public static final TagKey<Item> KILN_SMELTABLES = TagKey.create(Registries.ITEM, Vanillaplusutils.id("kiln_smeltables"));
    public static final TagKey<Item> EMERALD_TOOL_MATERIALS = TagKey.create(Registries.ITEM, Vanillaplusutils.id("emerald_tool_materials"));
    public static final TagKey<Item> REPAIRS_EMERALD_ARMOR = TagKey.create(Registries.ITEM, Vanillaplusutils.id("repairs_emerald_armor"));
}