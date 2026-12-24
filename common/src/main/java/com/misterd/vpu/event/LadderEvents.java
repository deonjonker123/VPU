package com.misterd.vpu.event;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.UseBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

public class LadderEvents {

    public static void register() {
        Balm.getEvents().onEvent(UseBlockEvent.class, LadderEvents::onUseBlock);
    }

    private static void onUseBlock(UseBlockEvent event) {
        Level level = event.getLevel();
        Player player = event.getPlayer();
        BlockPos pos = event.getHitResult().getBlockPos();
        ItemStack stack = player.getItemInHand(event.getHand());

        if (player.isShiftKeyDown()) return;
        if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof LadderBlock)) return;
        BlockState clicked = level.getBlockState(pos);
        if (!clicked.is(item.getBlock())) return;

        Direction direction = player.getXRot() < 0.0F ? Direction.UP : Direction.DOWN;
        BlockPos target = findEnd(level, pos, clicked, direction);
        BlockState ladder = getPlacement(level, player, target, clicked);
        if (ladder == null) return;
        if (!level.mayInteract(player, target)) return;
        if (!player.mayUseItemAt(target, event.getHitResult().getDirection(), stack)) return;

        if (!level.isClientSide) {
            level.setBlockAndUpdate(target, ladder);
            level.gameEvent(GameEvent.BLOCK_PLACE, target, GameEvent.Context.of(player, ladder));
            SoundType sound = ladder.getSoundType();
            level.playSound(null, target, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
            stack.consume(1, player);
        }

        event.setResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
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