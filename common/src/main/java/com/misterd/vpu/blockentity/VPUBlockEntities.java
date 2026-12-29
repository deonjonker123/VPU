package com.misterd.vpu.blockentity;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUShulkerBlocks;
import com.misterd.vpu.block.VPUUtilityBlocks;
import com.misterd.vpu.blockentity.custom.*;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class VPUBlockEntities {
    public static final Supplier<BlockEntityType<KilnBlockEntity>> KILN_BE =
            Vanillaplusutils.blockEntityTypes.register("kiln_be", KilnBlockEntity::new, VPUBlocks.KILN).asSupplier();

    public static final Supplier<BlockEntityType<FilteredHopperBlockEntity>> FILTERED_HOPPER_BE =
            Vanillaplusutils.blockEntityTypes.register("filtered_hopper_be", FilteredHopperBlockEntity::new, VPUBlocks.FILTERED_HOPPER).asSupplier();

    public static final Supplier<BlockEntityType<FastHopperBlockEntity>> FAST_HOPPER_BE =
            Vanillaplusutils.blockEntityTypes.register("fast_hopper_be", FastHopperBlockEntity::new, VPUBlocks.FAST_HOPPER).asSupplier();

    public static final Supplier<BlockEntityType<ReinforcedChestBlockEntity>> REINFORCED_CHEST_BE =
            Vanillaplusutils.blockEntityTypes.register("reinforced_chest_be", ReinforcedChestBlockEntity::new, VPUBlocks.REINFORCED_CHEST).asSupplier();

    public static final Supplier<BlockEntityType<ReinforcedBarrelBlockEntity>> REINFORCED_BARREL_BE =
            Vanillaplusutils.blockEntityTypes.register("reinforced_barrel_be", ReinforcedBarrelBlockEntity::new, VPUBlocks.REINFORCED_BARREL).asSupplier();

    public static final Supplier<BlockEntityType<ReinforcedShulkerBoxBlockEntity>> REINFORCED_SHULKER_BOX_BE =
            Vanillaplusutils.blockEntityTypes.register("reinforced_shulker_box_be", ReinforcedShulkerBoxBlockEntity::new, VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet()).asSupplier();

    public static final Supplier<BlockEntityType<XpBankBlockEntity>> XP_BANK_BE =
            Vanillaplusutils.blockEntityTypes.register("xp_bank_be", XpBankBlockEntity::new, VPUUtilityBlocks.XP_BANK).asSupplier();

    public static void register() {}
}