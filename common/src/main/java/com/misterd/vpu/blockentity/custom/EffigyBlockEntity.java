package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.block.custom.EffigyBlock;
import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.util.EffigyType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class EffigyBlockEntity extends BlockEntity {

    private static final int POSITION_TRIES = 32;

    private int spawnDelay = Vanillaplusutils.config().effigies.ticksBetweenSpawns;

    public EffigyBlockEntity(BlockPos pos, BlockState state) {
        super(VPUBlockEntities.EFFIGY_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EffigyBlockEntity effigy) {
        if (--effigy.spawnDelay > 0) return;
        effigy.spawnDelay = Vanillaplusutils.config().effigies.ticksBetweenSpawns;

        if (level instanceof ServerLevel serverLevel && state.getBlock() instanceof EffigyBlock block) {
            trySpawn(serverLevel, pos, block.getEffigyType());
        }
    }

    private static void trySpawn(ServerLevel level, BlockPos pos, EffigyType type) {
        VanillaplusutilsConfig.Effigies config = Vanillaplusutils.config().effigies;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;

        BlockPos base = findBase(level, pos, config.maxEffigiesPerPole);
        if (base == null) return;
        if (!level.hasNearbyAlivePlayer(base.getX() + 0.5, base.getY() + 0.5, base.getZ() + 0.5, config.playerRange)) return;
        if (isTooCloseToAnotherPole(level, base, config)) return;
        if (isCapReached(level, base, type, config)) return;

        EntityType<?> mob = type.pickMob(level, base);
        for (int i = 0; i < POSITION_TRIES; i++) {
            BlockPos spawnPos = randomPosition(level.getRandom(), base, config.spawnAreaSize);
            if (canSpawnAt(level, spawnPos, mob)) {
                mob.spawn(level, spawnPos, MobSpawnType.SPAWNER);
                return;
            }
        }
    }

    @Nullable
    private static BlockPos findBase(Level level, BlockPos pos, int maxEffigies) {
        for (int i = 1; i <= maxEffigies; i++) {
            BlockPos below = pos.below(i);
            BlockState state = level.getBlockState(below);
            if (state.is(Blocks.MOSSY_COBBLESTONE)) return below;
            if (!EffigyBlock.isEffigy(state)) return null;
        }
        return null;
    }

    private static boolean isTooCloseToAnotherPole(Level level, BlockPos base, VanillaplusutilsConfig.Effigies config) {
        int range = config.minPoleDistance - 1;
        int height = config.maxEffigiesPerPole;
        for (BlockPos pos : BlockPos.betweenClosed(base.offset(-range, -height, -range), base.offset(range, height, range))) {
            if (pos.getX() == base.getX() && pos.getZ() == base.getZ()) continue;
            if (EffigyBlock.isEffigy(level.getBlockState(pos))) return true;
        }
        return false;
    }

    private static boolean isCapReached(Level level, BlockPos base, EffigyType type, VanillaplusutilsConfig.Effigies config) {
        AABB area = new AABB(base).inflate(config.mobCapRadius);
        return level.getEntities((Entity) null, area, entity -> entity.isAlive() && type.matches(entity.getType())).size() >= config.mobCap;
    }

    private static BlockPos randomPosition(RandomSource random, BlockPos base, int size) {
        int area = Math.max(1, size);
        int half = area / 2;
        return base.offset(random.nextInt(area) - half, random.nextInt(area) - half, random.nextInt(area) - half);
    }

    private static boolean canSpawnAt(ServerLevel level, BlockPos pos, EntityType<?> mob) {
        AABB hitbox = mob.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        return level.isLoaded(pos)
                && level.getMaxLocalRawBrightness(pos) == 0
                && level.noCollision(hitbox)
                && !level.containsAnyLiquid(hitbox);
    }
}