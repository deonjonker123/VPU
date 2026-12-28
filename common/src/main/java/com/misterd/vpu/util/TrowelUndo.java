package com.misterd.vpu.util;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.PlayerChangedDimensionEvent;
import net.blay09.mods.balm.api.event.PlayerLogoutEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TrowelUndo {
    private static final int MAX_STEPS = 5;
    private static final double MAX_DISTANCE = 32.0;
    private static final Map<UUID, Deque<Step>> HISTORY = new HashMap<>();

    public record Placement(BlockPos pos, BlockState previous, BlockState state, ItemStack item) {
        private boolean canUndo() {
            return !state.equals(previous) && (!state.hasBlockEntity() || item.getComponentsPatch().isEmpty());
        }
    }

    private record Step(List<Placement> placements, boolean refund) {}

    public static void register() {
        Balm.getEvents().onEvent(PlayerLogoutEvent.class, event -> HISTORY.remove(event.getPlayer().getUUID()));
        Balm.getEvents().onEvent(PlayerChangedDimensionEvent.class, event -> HISTORY.remove(event.getPlayer().getUUID()));
    }

    public static void remember(Player player, List<Placement> placed) {
        List<Placement> placements = placed.stream().filter(Placement::canUndo).toList();
        if (placements.isEmpty()) return;

        Deque<Step> steps = HISTORY.computeIfAbsent(player.getUUID(), id -> new ArrayDeque<>());
        steps.addLast(new Step(placements, !player.hasInfiniteMaterials()));
        if (steps.size() > MAX_STEPS) steps.removeFirst();
    }

    public static void undo(ServerPlayer player) {
        Deque<Step> steps = HISTORY.get(player.getUUID());
        if (steps == null || steps.isEmpty()) {
            sendMessage(player, "undo_empty");
            return;
        }

        Step step = steps.getLast();
        BlockPos first = step.placements().getFirst().pos();
        if (!first.closerToCenterThan(player.position(), MAX_DISTANCE)) {
            sendMessage(player, "undo_far");
            return;
        }

        steps.removeLast();
        ServerLevel level = player.serverLevel();
        int undone = 0;
        for (Placement placement : step.placements().reversed()) {
            if (!undo(level, player, placement)) continue;
            if (step.refund()) player.getInventory().placeItemBackInInventory(placement.item().copy());
            undone++;
        }
        if (undone == 0) {
            sendMessage(player, "undo_changed");
            return;
        }

        SoundType sound = step.placements().getFirst().state().getSoundType();
        level.playSound(null, first, sound.getBreakSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        player.displayClientMessage(Component.translatable("message.vpu.builders_trowel.undo", undone), true);
    }

    private static boolean undo(ServerLevel level, ServerPlayer player, Placement placement) {
        BlockPos pos = placement.pos();
        BlockState state = placement.state();
        if (!level.mayInteract(player, pos) || !isUnchanged(level, pos, state)) return false;

        BlockPos otherHalf = getOtherHalf(pos, state);
        if (otherHalf != null && level.getBlockState(otherHalf).is(state.getBlock())) {
            level.setBlock(otherHalf, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        BlockState previous = placement.previous();
        BlockState restored = previous.is(state.getBlock()) ? previous : previous.getFluidState().createLegacyBlock();
        level.setBlockAndUpdate(pos, restored);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
        return true;
    }

    private static boolean isUnchanged(ServerLevel level, BlockPos pos, BlockState placed) {
        BlockState current = level.getBlockState(pos);
        if (!current.is(placed.getBlock())) return false;
        if (level.getBlockEntity(pos) instanceof Container container && !container.isEmpty()) return false;
        if (placed.getBlock() instanceof LeavesBlock) return true;
        return current.equals(placed) || current.equals(Block.updateFromNeighbourShapes(placed, level, pos));
    }

    @Nullable
    private static BlockPos getOtherHalf(BlockPos pos, BlockState state) {
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) return pos.above();
        if (state.hasProperty(BlockStateProperties.BED_PART)) return pos.relative(BedBlock.getConnectedDirection(state));
        return null;
    }

    private static void sendMessage(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable("message.vpu.builders_trowel." + key), true);
    }
}