package com.misterd.vpu.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public record TrowelRow(Player player, InteractionHand hand, ItemStack trowel, BlockHitResult hit) {

    public void visit(int length, Predicate<BlockHitResult> visitor) {
        BlockPos origin = getPlacePos(hit);
        if (!visitAt(origin, origin, visitor)) return;

        List<Direction> directions = getDirections();
        int reach = (length - 1) / directions.size();
        for (int i = 1; i <= reach; i++) {
            int distance = i;
            directions.removeIf(direction -> !visitAt(origin, origin.relative(direction, distance), visitor));
        }
    }

    private List<Direction> getDirections() {
        Direction face = hit.getDirection();
        if (face.getAxis().isVertical()) return new ArrayList<>(List.of(player.getDirection()));

        Direction direction = player.isShiftKeyDown() ? Direction.UP : face.getClockWise();
        return new ArrayList<>(List.of(direction, direction.getOpposite()));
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