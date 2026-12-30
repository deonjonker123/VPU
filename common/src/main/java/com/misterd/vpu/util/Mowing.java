package com.misterd.vpu.util;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.VPUTiers;
import com.misterd.vpu.tag.VPUBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class Mowing {
    private static final int HEIGHT = 2;

    private static boolean mowing;

    @Nullable
    public static TagKey<Block> find(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (mowing || !VPUFeatures.config().mowing) return null;
        if (player.isShiftKeyDown() || !player.getMainHandItem().is(ItemTags.HOES)) return null;

        BlockState state = level.getBlockState(pos);
        if (state.is(VPUBlockTags.MOWABLE_BRUSH)) return VPUBlockTags.MOWABLE_BRUSH;
        if (state.is(VPUBlockTags.MOWABLE_FLOWERS)) return VPUBlockTags.MOWABLE_FLOWERS;
        return null;
    }

    public static void mow(ServerPlayer player, ServerLevel level, BlockPos pos, TagKey<Block> plants) {
        BlockPos origin = pos.immutable();
        ItemStack hoe = player.getMainHandItem();
        int radius = getRadius(hoe);
        boolean mowed = false;

        mowing = true;
        try {
            for (BlockPos target : BlockPos.betweenClosed(origin.offset(-radius, -HEIGHT, -radius), origin.offset(radius, HEIGHT, radius))) {
                mowed |= mowPlant(player, level, target.immutable(), plants);
            }
        } finally {
            mowing = false;
        }
        if (!mowed) return;

        gatherDrops(level, origin, radius);
        if (Vanillaplusutils.config().mowingDurability) hoe.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    private static boolean mowPlant(ServerPlayer player, ServerLevel level, BlockPos pos, TagKey<Block> plants) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(plants) || !level.mayInteract(player, pos)) return false;
        if (!player.gameMode.destroyBlock(pos)) return false;

        level.sendParticles(player, new BlockParticleOption(ParticleTypes.BLOCK, state), false, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.05);
        return true;
    }

    private static void gatherDrops(ServerLevel level, BlockPos origin, int radius) {
        Vec3 center = Vec3.atCenterOf(origin);
        AABB area = new AABB(origin).inflate(radius + 1, HEIGHT + 1, radius + 1);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area, item -> item.tickCount == 0)) {
            item.setPos(center.x, center.y, center.z);
        }
    }

    private static int getRadius(ItemStack hoe) {
        if (!(hoe.getItem() instanceof TieredItem item)) return 3;

        Tier tier = item.getTier();
        if (tier == Tiers.WOOD || tier == Tiers.STONE) return 2;
        if (tier == Tiers.DIAMOND || tier == VPUTiers.EMERALD) return 4;
        if (tier == Tiers.NETHERITE) return 5;
        return 3;
    }
}