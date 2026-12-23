package com.misterd.vpu.event;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;

public class FenceJump {

    public static void onJump(Player player) {
        if (Vanillaplusutils.config().fenceAndWallJumping && isNextToFence(player)) {
            player.setDeltaMovement(player.getDeltaMovement().add(0.0, 0.05, 0.0));
        }
    }

    private static boolean isNextToFence(Player player) {
        BlockPos pos = player.blockPosition();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (isFence(player.level().getBlockState(pos.offset(x, 0, z)))) return true;
            }
        }
        return false;
    }

    private static boolean isFence(BlockState state) {
        return state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof WallBlock
                || state.getBlock() instanceof FenceGateBlock
                || state.is(BlockTags.FENCES)
                || state.is(BlockTags.WALLS)
                || state.is(BlockTags.FENCE_GATES);
    }
}