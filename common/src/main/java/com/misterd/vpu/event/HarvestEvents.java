package com.misterd.vpu.event;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

public class HarvestEvents {
    private static final int RADIUS = 1;

    public static void register() {
        BlockCallback.Use.EVENT.register(HarvestEvents::onUseBlock);
    }

    private static InteractionEventResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        ItemStack stack = player.getItemInHand(hand);

        if (!stack.is(ItemTags.HOES) || !isCrop(level.getBlockState(pos))) return InteractionEventResult.DEFAULT;

        int radius = player.isShiftKeyDown() ? 0 : RADIUS;
        List<BlockPos> crops = new ArrayList<>();
        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-radius, 0, -radius), pos.offset(radius, 0, radius))) {
            if (!isRipe(level.getBlockState(target))) continue;
            if (!level.mayInteract(player, target)) continue;
            if (!player.mayUseItemAt(target, hit.getDirection(), stack)) continue;
            crops.add(target.immutable());
        }
        if (crops.isEmpty()) return InteractionEventResult.DEFAULT;

        if (level instanceof ServerLevel serverLevel) {
            for (BlockPos crop : crops) {
                if (stack.isEmpty()) break;
                harvest(serverLevel, player, crop, stack);
                stack.hurtAndBreak(1, player, hand);
            }
        }

        return InteractionEventResult.SUCCESS;
    }

    private static void harvest(ServerLevel level, Player player, BlockPos pos, ItemStack hoe) {
        BlockState state = level.getBlockState(pos);
        ItemStack seed = state.getCloneItemStack(level, pos, false);
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, player, hoe);
        for (ItemStack drop : drops) {
            if (!drop.is(seed.getItem())) continue;
            drop.shrink(1);
            break;
        }

        BlockState replanted = getReplanted(state);
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        level.setBlockAndUpdate(pos, replanted);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, replanted));
        drops.forEach(drop -> Block.popResource(level, pos, drop));
    }

    private static boolean isCrop(BlockState state) {
        return state.getBlock() instanceof CropBlock || state.getBlock() instanceof NetherWartBlock;
    }

    private static boolean isRipe(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        return state.getBlock() instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE;
    }

    private static BlockState getReplanted(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return crop.getStateForAge(0);
        return state.setValue(NetherWartBlock.AGE, 0);
    }
}