package com.misterd.vpu.event;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.Vec3;

public class LadderSpeed {

    private static final double DESCENT_SPEED = 0.15;

    public static Vec3 ascend(Player player, Vec3 movement) {
        if (!isOnLadder(player)) return movement;

        double climb = movement.y - player.getGravity();
        return new Vec3(movement.x, movement.y + climb * getBoost(), movement.z);
    }

    public static Vec3 descend(Player player, Vec3 original, Vec3 limited) {
        if (limited.y >= 0.0 || !isOnLadder(player)) return limited;

        return new Vec3(limited.x, Math.max(original.y, -DESCENT_SPEED * (1.0 + getBoost())), limited.z);
    }

    private static boolean isOnLadder(Player player) {
        return player.onClimbable() && player.level().getBlockState(player.blockPosition()).getBlock() instanceof LadderBlock;
    }

    private static double getBoost() {
        return Math.max(Vanillaplusutils.config().ladderSpeedPercent, 0) / 100.0;
    }
}