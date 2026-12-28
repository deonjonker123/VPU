package com.misterd.vpu.mixin;

import com.misterd.vpu.VanillaplusutilsConfig.SpawnerLevel;
import com.misterd.vpu.util.SpawnerUpgrade;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BaseSpawner.class)
public abstract class BaseSpawnerMixin {

    @Unique
    private static final int VPU$ATTEMPTS_PER_MOB = 50;

    @Shadow
    private SimpleWeightedRandomList<SpawnData> spawnPotentials;

    @Shadow
    private int spawnDelay;

    @Shadow
    private int minSpawnDelay;

    @Shadow
    private int maxSpawnDelay;

    @Shadow
    private int spawnCount;

    @Shadow
    private int maxNearbyEntities;

    @Shadow
    private int requiredPlayerRange;

    @Unique
    private int vpu$upgradeLevel;

    @Unique
    private boolean vpu$redstoneControl;

    @Unique
    private int vpu$spawnedMobs;

    @Unique
    private boolean vpu$isUpgraded() {
        return vpu$upgradeLevel > 0 && VPUFeatures.config().spawners;
    }

    @Inject(method = "setEntityId", at = @At("TAIL"))
    private void vpu$keepChosenMob(CallbackInfo ci) {
        if (VPUFeatures.config().spawners) spawnPotentials = SimpleWeightedRandomList.empty();
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void vpu$loadUpgrades(Level level, BlockPos pos, CompoundTag tag, CallbackInfo ci) {
        vpu$redstoneControl = SpawnerUpgrade.hasRedstoneControl(tag);
        vpu$upgradeLevel = SpawnerUpgrade.getLevel(tag);
        if (vpu$upgradeLevel == 0) return;

        if (!vpu$isUpgraded()) {
            minSpawnDelay = SpawnerUpgrade.VANILLA_MIN_DELAY;
            maxSpawnDelay = SpawnerUpgrade.VANILLA_MAX_DELAY;
            spawnCount = SpawnerUpgrade.VANILLA_MOBS_PER_SPAWN;
            maxNearbyEntities = SpawnerUpgrade.VANILLA_MOB_LIMIT;
            requiredPlayerRange = SpawnerUpgrade.VANILLA_PLAYER_RANGE;
            return;
        }

        SpawnerLevel stats = SpawnerUpgrade.getStats(vpu$upgradeLevel);
        minSpawnDelay = stats.getMinDelay() * SharedConstants.TICKS_PER_SECOND;
        maxSpawnDelay = stats.getMaxDelay() * SharedConstants.TICKS_PER_SECOND;
        spawnCount = stats.getMobsPerSpawn();
        maxNearbyEntities = stats.getMobLimit();
        requiredPlayerRange = stats.getPlayerRange();
        spawnDelay = Math.min(spawnDelay, maxSpawnDelay);
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void vpu$saveUpgrades(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (vpu$upgradeLevel > 0) SpawnerUpgrade.setLevel(tag, vpu$upgradeLevel);
        if (vpu$redstoneControl) SpawnerUpgrade.addRedstoneControl(tag);
    }

    @Inject(method = "isNearPlayer", at = @At("HEAD"), cancellable = true)
    private void vpu$stopWhenPowered(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (vpu$redstoneControl && VPUFeatures.config().spawners && level.hasNeighborSignal(pos)) cir.setReturnValue(false);
    }

    @Inject(method = "serverTick", at = @At("HEAD"))
    private void vpu$resetSpawnedMobs(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        vpu$spawnedMobs = 0;
    }

    @Inject(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;tryAddFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)Z"))
    private void vpu$countSpawnedMob(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        vpu$spawnedMobs++;
    }

    @Redirect(method = "serverTick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/level/BaseSpawner;spawnCount:I"))
    private int vpu$retryFailedSpawns(BaseSpawner spawner) {
        if (vpu$spawnedMobs == 0 || !vpu$isUpgraded()) return spawnCount;
        return vpu$spawnedMobs >= spawnCount ? 0 : spawnCount * VPU$ATTEMPTS_PER_MOB;
    }

    @Redirect(method = "serverTick", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/level/BaseSpawner;maxNearbyEntities:I"))
    private int vpu$finishStartedSpawn(BaseSpawner spawner) {
        return vpu$spawnedMobs > 0 && vpu$isUpgraded() ? Integer.MAX_VALUE : maxNearbyEntities;
    }

    @ModifyArg(method = "clientTick", index = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private ParticleOptions vpu$purpleParticles(ParticleOptions particle) {
        return particle == ParticleTypes.FLAME && vpu$isUpgraded() ? ParticleTypes.WITCH : particle;
    }
}