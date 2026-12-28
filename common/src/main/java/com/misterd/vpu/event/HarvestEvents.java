package com.misterd.vpu.event;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.UseBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.ArrayList;
import java.util.List;

public class HarvestEvents {
    private static final int RADIUS = 1;

    public static void register() {
        Balm.getEvents().onEvent(UseBlockEvent.class, HarvestEvents::onUseBlock);
    }

    private static void onUseBlock(UseBlockEvent event) {
        Level level = event.getLevel();
        Player player = event.getPlayer();
        BlockPos pos = event.getHitResult().getBlockPos();
        ItemStack stack = player.getItemInHand(event.getHand());

        if (!stack.is(ItemTags.HOES) || !isCrop(level.getBlockState(pos))) return;

        int radius = player.isShiftKeyDown() ? 0 : RADIUS;
        List<BlockPos> crops = new ArrayList<>();
        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-radius, 0, -radius), pos.offset(radius, 0, radius))) {
            if (!isRipe(level.getBlockState(target))) continue;
            if (!level.mayInteract(player, target)) continue;
            if (!player.mayUseItemAt(target, event.getHitResult().getDirection(), stack)) continue;
            crops.add(target.immutable());
        }
        if (crops.isEmpty()) return;

        if (level instanceof ServerLevel serverLevel) {
            for (BlockPos crop : crops) {
                if (stack.isEmpty()) break;
                harvest(serverLevel, player, crop, stack);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
            }
        }

        event.setResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
    }

    private static void harvest(ServerLevel level, Player player, BlockPos pos, ItemStack hoe) {
        BlockState state = level.getBlockState(pos);
        ItemStack seed = state.getBlock().getCloneItemStack(level, pos, state);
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