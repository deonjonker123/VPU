package com.misterd.vpu.event;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

public class LadderEvents {

    public static void register() {
        BlockCallback.Use.EVENT.register(LadderEvents::onUseBlock);
    }

    private static InteractionEventResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) return InteractionEventResult.DEFAULT;
        if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof LadderBlock)) return InteractionEventResult.DEFAULT;
        BlockState clicked = level.getBlockState(pos);
        if (!clicked.is(item.getBlock())) return InteractionEventResult.DEFAULT;

        Direction direction = player.getXRot() < 0.0F ? Direction.UP : Direction.DOWN;
        BlockPos target = findEnd(level, pos, clicked, direction);
        BlockState ladder = getPlacement(level, player, target, clicked);
        if (ladder == null) return InteractionEventResult.DEFAULT;
        if (!level.mayInteract(player, target)) return InteractionEventResult.DEFAULT;
        if (!player.mayUseItemAt(target, hit.getDirection(), stack)) return InteractionEventResult.DEFAULT;

        if (!level.isClientSide()) {
            level.setBlockAndUpdate(target, ladder);
            level.gameEvent(GameEvent.BLOCK_PLACE, target, GameEvent.Context.of(player, ladder));
            SoundType sound = ladder.getSoundType();
            level.playSound(null, target, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
            stack.consume(1, player);
        }

        return InteractionEventResult.SUCCESS;
    }

    private static BlockPos findEnd(Level level, BlockPos pos, BlockState ladder, Direction direction) {
        BlockPos.MutableBlockPos end = pos.mutable();
        BlockState state = ladder;
        while (state.is(ladder.getBlock()) && state.getValue(LadderBlock.FACING) == ladder.getValue(LadderBlock.FACING)) {
            state = level.getBlockState(end.move(direction));
        }
        return end.immutable();
    }

    @Nullable
    private static BlockState getPlacement(Level level, Player player, BlockPos target, BlockState clicked) {
        if (level.isOutsideBuildHeight(target) || !level.getBlockState(target).canBeReplaced()) return null;

        boolean waterlogged = level.getFluidState(target).getType() == Fluids.WATER;
        BlockState ladder = clicked.setValue(LadderBlock.WATERLOGGED, waterlogged);
        if (!ladder.canSurvive(level, target)) return null;
        return level.isUnobstructed(ladder, target, CollisionContext.of(player)) ? ladder : null;
    }
}