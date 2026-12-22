package com.misterd.vpu.util;

import net.minecraft.world.level.block.state.properties.EnumProperty;

public class VPUBlockStateProperties {
    public static final EnumProperty<VerticalSlabType> VERTICAL_SLAB_TYPE = EnumProperty.create("type", VerticalSlabType.class);
    public static final EnumProperty<SconceMount> SCONCE_MOUNT = EnumProperty.create("mount", SconceMount.class);
}