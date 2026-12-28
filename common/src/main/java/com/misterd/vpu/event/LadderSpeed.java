package com.misterd.vpu.event;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.custom.RopeBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.Vec3;

import java.util.function.BooleanSupplier;

public class LadderSpeed {
    private static final double SLIDE_SPEED = -0.8;
    private static BooleanSupplier slideKey = () -> false;

    public static void setSlideKey(BooleanSupplier key) {
        slideKey = key;
    }

    public static Vec3 ascend(Player player, Vec3 movement) {
        if (!isOnLadder(player)) return movement;

        double climb = movement.y - player.getGravity();
        return new Vec3(movement.x, movement.y + climb * getBoost(), movement.z);
    }

    public static Vec3 descend(Player player, Vec3 movement) {
        if (movement.y >= 0.0 || !isOnLadder(player)) return movement;

        double speed = movement.y * (1.0 + getBoost());
        if (isSliding(player)) speed = Math.min(speed, SLIDE_SPEED);
        return new Vec3(movement.x, speed, movement.z);
    }

    private static boolean isSliding(Player player) {
        return player.isLocalPlayer() && getClimbedBlock(player) instanceof RopeBlock && slideKey.getAsBoolean();
    }

    private static boolean isOnLadder(Player player) {
        if (!player.onClimbable()) return false;
        Block block = getClimbedBlock(player);
        return block instanceof LadderBlock || block instanceof RopeBlock;
    }

    private static Block getClimbedBlock(Player player) {
        return player.level().getBlockState(player.blockPosition()).getBlock();
    }

    private static double getBoost() {
        return Math.max(Vanillaplusutils.config().ladderSpeedPercent, 0) / 100.0;
    }
}