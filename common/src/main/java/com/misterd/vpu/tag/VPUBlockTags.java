package com.misterd.vpu.tag;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class VPUBlockTags {
    public static final TagKey<Block> PAXEL_MINEABLE = TagKey.create(Registries.BLOCK, Vanillaplusutils.id("mineable/paxel"));
    public static final TagKey<Block> MOWABLE_BRUSH = TagKey.create(Registries.BLOCK, Vanillaplusutils.id("mowable_brush"));
    public static final TagKey<Block> MOWABLE_FLOWERS = TagKey.create(Registries.BLOCK, Vanillaplusutils.id("mowable_flowers"));
}