package com.misterd.vpu.blockentity;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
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

    public static final Supplier<BlockEntityType<TieredChestBlockEntity>> TIERED_CHEST_BE =
            Vanillaplusutils.blockEntityTypes.register("tiered_chest_be", TieredChestBlockEntity::new, VPUBlocks.CHESTS.values()).asSupplier();

    public static final Supplier<BlockEntityType<TieredBarrelBlockEntity>> TIERED_BARREL_BE =
            Vanillaplusutils.blockEntityTypes.register("tiered_barrel_be", TieredBarrelBlockEntity::new, VPUBlocks.BARRELS.values()).asSupplier();

    public static final Supplier<BlockEntityType<EffigyBlockEntity>> EFFIGY_BE =
            Vanillaplusutils.blockEntityTypes.register("effigy_be", EffigyBlockEntity::new,
                    VPUBlocks.ZOMBIE_EFFIGY, VPUBlocks.SKELETON_EFFIGY, VPUBlocks.CREEPER_EFFIGY, VPUBlocks.SPIDER_EFFIGY).asSupplier();

    public static final Supplier<BlockEntityType<XpBankBlockEntity>> XP_BANK_BE =
            Vanillaplusutils.blockEntityTypes.register("xp_bank_be", XpBankBlockEntity::new, VPUUtilityBlocks.XP_BANK).asSupplier();

    public static void register() {}
}