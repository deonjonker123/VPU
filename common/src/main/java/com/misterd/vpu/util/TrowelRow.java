package com.misterd.vpu.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public record TrowelRow(Player player, InteractionHand hand, ItemStack trowel, BlockHitResult hit) {

    public void visit(int length, Predicate<BlockHitResult> visitor) {
        if (isBridging()) {
            visitBridge(length, visitor);
            return;
        }

        BlockPos origin = getPlacePos(hit);
        Direction direction = getAimedEdge();
        for (int distance = 0; distance < length; distance++) {
            if (!visitAt(origin, origin.relative(direction, distance), visitor)) return;
        }
    }

    private boolean isBridging() {
        return hit.isInside() && player.level().getBlockState(hit.getBlockPos()).canBeReplaced();
    }

    private void visitBridge(int length, Predicate<BlockHitResult> visitor) {
        BlockPos origin = hit.getBlockPos();
        if (!visitAt(origin, origin, visitor) || hit.getDirection().getAxis().isVertical()) return;

        Direction right = hit.getDirection().getClockWise();
        boolean rightOpen = true;
        boolean leftOpen = true;
        int visited = 1;
        for (int distance = 1; visited < length && (rightOpen || leftOpen); distance++) {
            rightOpen = rightOpen && visitBridgeAt(origin, origin.relative(right, distance), visitor);
            if (rightOpen) visited++;
            if (visited >= length) return;

            leftOpen = leftOpen && visitBridgeAt(origin, origin.relative(right, -distance), visitor);
            if (leftOpen) visited++;
        }
    }

    private boolean visitBridgeAt(BlockPos origin, BlockPos pos, Predicate<BlockHitResult> visitor) {
        BlockPos source = pos.relative(hit.getDirection().getOpposite());
        return !player.level().getBlockState(source).canBeReplaced() && visitAt(origin, pos, visitor);
    }

    private Direction getAimedEdge() {
        Vec3 aim = hit.getLocation().subtract(Vec3.atCenterOf(hit.getBlockPos()));
        return switch (hit.getDirection().getAxis()) {
            case X -> Direction.getApproximateNearest(0.0, aim.y, aim.z);
            case Y -> Direction.getApproximateNearest(aim.x, 0.0, aim.z);
            case Z -> Direction.getApproximateNearest(aim.x, aim.y, 0.0);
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