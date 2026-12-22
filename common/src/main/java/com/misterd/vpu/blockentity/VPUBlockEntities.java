package com.misterd.vpu.blockentity;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.blockentity.custom.FastHopperBlockEntity;
import com.misterd.vpu.blockentity.custom.FilteredHopperBlockEntity;
import com.misterd.vpu.blockentity.custom.KilnBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class VPUBlockEntities {
    public static final Supplier<BlockEntityType<KilnBlockEntity>> KILN_BE =
            Vanillaplusutils.blockEntityTypes.register("kiln_be", KilnBlockEntity::new, VPUBlocks.KILN).asSupplier();

    public static final Supplier<BlockEntityType<FilteredHopperBlockEntity>> FILTERED_HOPPER_BE =
            Vanillaplusutils.blockEntityTypes.register("filtered_hopper_be", FilteredHopperBlockEntity::new, VPUBlocks.FILTERED_HOPPER).asSupplier();

    public static final Supplier<BlockEntityType<FastHopperBlockEntity>> FAST_HOPPER_BE =
            Vanillaplusutils.blockEntityTypes.register("fast_hopper_be", FastHopperBlockEntity::new, VPUBlocks.FAST_HOPPER).asSupplier();

    public static void register() {}
}