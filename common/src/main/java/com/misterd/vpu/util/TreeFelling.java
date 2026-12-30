package com.misterd.vpu.util;

import com.misterd.vpu.compat.separatedleaves.SeparatedLeavesCompat;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.TickPhase;
import net.blay09.mods.balm.api.event.TickType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class TreeFelling {
    private static final int MAX_LOGS = 256;
    private static final int MIN_LEAVES = 5;
    private static final int LEAF_REACH = LeavesBlock.DECAY_DISTANCE - 1;
    private static final int START_DELAY = 4;
    private static final int MAX_LOG_TICKS = 10;
    private static final int MAX_LEAF_TICKS = 8;
    private static final int MAX_WAIT_TICKS = 100;

    private static final List<Job> JOBS = new ArrayList<>();
    private static boolean felling;

    public record Tree(BlockPos origin, Block log, List<BlockPos> logs, boolean fungus) {}

    public static void register() {
        Balm.getEvents().onTickEvent(TickType.Server, TickPhase.Start, server -> JOBS.removeIf(Job::tick));
    }

    @Nullable
    public static Tree find(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (felling || !VPUFeatures.config().treeFelling) return null;
        if (player.isCreative() || player.isShiftKeyDown() || !player.getMainHandItem().is(ItemTags.AXES)) return null;

        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.LOGS)) return null;

        boolean fungus = state.is(BlockTags.CRIMSON_STEMS) || state.is(BlockTags.WARPED_STEMS);
        BlockPos origin = pos.immutable();
        Set<BlockPos> logs = findLogs(level, origin, state.getBlock());
        if (!hasLeaves(level, logs, fungus)) return null;

        logs.remove(origin);
        return new Tree(origin, state.getBlock(), List.copyOf(logs), fungus);
    }

    public static void fell(ServerPlayer player, ServerLevel level, Tree tree) {
        List<BlockPos> logs = new ArrayList<>(tree.logs());
        logs.sort(Comparator.comparingInt((BlockPos log) -> log.getY()).reversed());
        logs = new ArrayList<>(logs.subList(0, Math.min(logs.size(), getUsesLeft(player.getMainHandItem()))));
        sortByHeight(logs);
        JOBS.add(new Job(player, level, tree, logs));
    }

    private static int getUsesLeft(ItemStack tool) {
        if (!tool.is(ItemTags.AXES)) return 0;
        return tool.isDamageableItem() ? Math.max(tool.getMaxDamage() - tool.getDamageValue() - 1, 0) : MAX_LOGS;
    }

    private static void sortByHeight(List<BlockPos> positions) {
        positions.sort(Comparator.comparingInt((BlockPos pos) -> pos.getY()));
    }

    private static Set<BlockPos> findLogs(ServerLevel level, BlockPos origin, Block log) {
        Set<BlockPos> logs = new LinkedHashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        logs.add(origin);
        queue.add(origin);
        while (!queue.isEmpty()) {
            BlockPos current = queue.remove();
            for (BlockPos neighbor : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                if (logs.size() >= MAX_LOGS) return logs;
                if (neighbor.getY() < origin.getY() || !level.getBlockState(neighbor).is(log)) continue;

                BlockPos found = neighbor.immutable();
                if (logs.add(found)) queue.add(found);
            }
        }
        return logs;
    }

    private static boolean hasLeaves(ServerLevel level, Set<BlockPos> logs, boolean fungus) {
        Set<BlockPos> leaves = new HashSet<>();
        for (BlockPos log : logs) {
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = log.relative(direction);
                if (isLeaf(level.getBlockState(neighbor), fungus)) leaves.add(neighbor);
                if (leaves.size() >= MIN_LEAVES) return true;
            }
        }
        return false;
    }

    private static boolean isLeaf(BlockState state, boolean fungus) {
        if (fungus) return state.is(BlockTags.WART_BLOCKS) || state.is(Blocks.SHROOMLIGHT);
        if (!state.is(BlockTags.LEAVES)) return false;
        return !state.hasProperty(LeavesBlock.PERSISTENT) || !state.getValue(LeavesBlock.PERSISTENT);
    }

    private static Set<BlockPos> findLeaves(ServerLevel level, List<BlockPos> felled, Block log, boolean fungus, boolean separated) {
        Set<BlockPos> leaves = new LinkedHashSet<>();
        List<BlockPos> edge = felled;
        for (int step = 0; step < LEAF_REACH; step++) {
            List<BlockPos> next = new ArrayList<>();
            for (BlockPos pos : edge) {
                BlockState support = step == 0 ? log.defaultBlockState() : level.getBlockState(pos);
                for (Direction direction : Direction.values()) {
                    BlockPos neighbor = pos.relative(direction);
                    BlockState state = level.getBlockState(neighbor);
                    if (!isLeaf(state, fungus) || separated && !SeparatedLeavesCompat.connects(state, support)) continue;
                    if (leaves.add(neighbor)) next.add(neighbor);
                }
            }
            edge = next;
        }
        return leaves;
    }

    private static Set<BlockPos> findSupported(ServerLevel level, Set<BlockPos> leaves, boolean separated) {
        List<Set<BlockPos>> layers = new ArrayList<>();
        for (int distance = 0; distance <= LEAF_REACH; distance++) layers.add(new HashSet<>());
        for (BlockPos leaf : leaves) {
            int distance = getOutsideDistance(level, leaf, leaves, separated);
            if (distance <= LEAF_REACH) layers.get(distance).add(leaf);
        }

        Set<BlockPos> supported = new HashSet<>();
        for (int distance = 1; distance <= LEAF_REACH; distance++) {
            for (BlockPos leaf : layers.get(distance)) {
                if (!supported.add(leaf) || distance == LEAF_REACH) continue;
                BlockState support = level.getBlockState(leaf);
                for (Direction direction : Direction.values()) {
                    BlockPos neighbor = leaf.relative(direction);
                    if (!leaves.contains(neighbor)) continue;
                    if (separated && !SeparatedLeavesCompat.connects(level.getBlockState(neighbor), support)) continue;
                    layers.get(distance + 1).add(neighbor);
                }
            }
        }
        return supported;
    }

    private static int getOutsideDistance(ServerLevel level, BlockPos leaf, Set<BlockPos> leaves, boolean separated) {
        int distance = LeavesBlock.DECAY_DISTANCE;
        BlockState leafState = level.getBlockState(leaf);
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = leaf.relative(direction);
            if (leaves.contains(neighbor)) continue;

            BlockState state = level.getBlockState(neighbor);
            if (separated && !SeparatedLeavesCompat.connects(leafState, state)) continue;
            if (state.is(BlockTags.LOGS)) return 1;
            if (state.hasProperty(LeavesBlock.DISTANCE)) distance = Math.min(distance, state.getValue(LeavesBlock.DISTANCE) + 1);
        }
        return distance;
    }

    private static class Job {
        private final ServerPlayer player;
        private final ServerLevel level;
        private final Tree tree;
        private final List<BlockPos> logs;
        private final List<BlockPos> felled = new ArrayList<>();
        private List<BlockPos> leaves;
        private int ticks = -START_DELAY;
        private int waited;
        private int done;

        private Job(ServerPlayer player, ServerLevel level, Tree tree, List<BlockPos> logs) {
            this.player = player;
            this.level = level;
            this.tree = tree;
            this.logs = logs;
            felled.add(tree.origin());
        }

        private boolean tick() {
            if (player.hasDisconnected() || player.isRemoved() || player.serverLevel() != level) return true;
            return leaves == null ? tickLogs() : tickLeaves();
        }

        private boolean tickLogs() {
            if (done < logs.size() && !player.getMainHandItem().is(ItemTags.AXES) && waited++ < MAX_WAIT_TICKS) return false;
            if (++ticks <= 0) return false;

            int target = getTarget(logs.size(), Mth.clamp(logs.size() * 2, 1, MAX_LOG_TICKS));
            while (done < target) {
                if (getUsesLeft(player.getMainHandItem()) == 0) {
                    done = logs.size();
                    break;
                }
                breakLog(logs.get(done++));
            }
            if (done < logs.size()) return false;

            boolean separated = SeparatedLeavesCompat.isActive(level, tree.origin());
            Set<BlockPos> found = findLeaves(level, felled, tree.log(), tree.fungus(), separated);
            found.removeAll(findSupported(level, found, separated));
            leaves = new ArrayList<>(found);
            sortByHeight(leaves);
            ticks = 0;
            done = 0;
            return leaves.isEmpty();
        }

        private boolean tickLeaves() {
            ticks++;
            int target = getTarget(leaves.size(), Mth.clamp(leaves.size() / 4, 1, MAX_LEAF_TICKS));
            if (done < target) level.playSound(null, leaves.get(done), SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 0.5F, 0.8F);
            while (done < target) breakLeaf(leaves.get(done++));
            return done >= leaves.size();
        }

        private int getTarget(int total, int duration) {
            return Math.min(total, Mth.ceil((float) total * ticks / duration));
        }

        private void breakLog(BlockPos log) {
            if (!level.isLoaded(log) || !level.getBlockState(log).is(tree.log()) || !level.mayInteract(player, log)) return;

            felling = true;
            try {
                if (!player.gameMode.destroyBlock(log)) return;
            } finally {
                felling = false;
            }
            felled.add(log);

            Vec3 target = Vec3.atCenterOf(getDropPos(log));
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(log).inflate(0.5), item -> item.tickCount == 0)) {
                item.setPos(target.x, target.y, target.z);
            }
        }

        private void breakLeaf(BlockPos leaf) {
            if (!level.isLoaded(leaf) || !level.mayInteract(player, leaf)) return;

            BlockState state = level.getBlockState(leaf);
            if (!isLeaf(state, tree.fungus())) return;

            List<ItemStack> drops = Block.getDrops(state, level, leaf, null);
            if (!level.removeBlock(leaf, false)) return;

            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), leaf.getX() + 0.5, leaf.getY() + 0.5, leaf.getZ() + 0.5, 4, 0.25, 0.25, 0.25, 0.05);
            BlockPos dropPos = getDropPos(leaf);
            drops.forEach(drop -> Block.popResource(level, dropPos, drop));
        }

        private BlockPos getDropPos(BlockPos broken) {
            BlockPos pos = tree.origin();
            while (pos.getY() < broken.getY() && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
                pos = pos.above();
            }
            return pos;
        }
    }
}