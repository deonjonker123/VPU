package com.misterd.vpu.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public record TrowelRow(Player player, InteractionHand hand, ItemStack trowel, BlockHitResult hit) {

    public void visit(int length, Predicate<BlockHitResult> visitor) {
        BlockPos origin = getPlacePos(hit);
        Direction direction = getAimedEdge();
        for (int distance = 0; distance < length; distance++) {
            if (!visitAt(origin, origin.relative(direction, distance), visitor)) return;
        }
    }

    private Direction getAimedEdge() {
        Vec3 aim = hit.getLocation().subtract(Vec3.atCenterOf(hit.getBlockPos()));
        return switch (hit.getDirection().getAxis()) {
            case X -> Direction.getNearest(0.0, aim.y, aim.z);
            case Y -> Direction.getNearest(aim.x, 0.0, aim.z);
            case Z -> Direction.getNearest(aim.x, aim.y, 0.0);
        };
    }

    private boolean visitAt(BlockPos origin, BlockPos pos, Predicate<BlockHitResult> visitor) {
        if (player.level().isOutsideBuildHeight(pos)) return false;

        Vec3 location = hit.getLocation().add(Vec3.atLowerCornerOf(pos.subtract(origin)));
        BlockHitResult target = new BlockHitResult(location, hit.getDirection(), pos, hit.isInside());
        return getPlacePos(target).equals(pos) && visitor.test(target);
    }

    private BlockPos getPlacePos(BlockHitResult target) {
        return new BlockPlaceContext(player, hand, trowel, target).getClickedPos();
    }
}