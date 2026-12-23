package com.misterd.vpu.tag;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class VPUBlockTags {
    public static final TagKey<Block> EFFIGY_CARVABLE = TagKey.create(Registries.BLOCK, Vanillaplusutils.id("effigy_carvable"));
    public static final TagKey<Block> PAXEL_MINEABLE = TagKey.create(Registries.BLOCK, Vanillaplusutils.id("mineable/paxel"));
}