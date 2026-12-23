package com.misterd.vpu.mixin;

import com.misterd.vpu.util.SpawnerUpgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BaseSpawner.class)
public abstract class BaseSpawnerMixin {

    @Shadow
    private SimpleWeightedRandomList<SpawnData> spawnPotentials;

    @Shadow
    private int minSpawnDelay;

    @Shadow
    private int maxSpawnDelay;

    @Shadow
    private int requiredPlayerRange;

    @Inject(method = "setEntityId", at = @At("TAIL"))
    private void vpu$keepChosenMob(CallbackInfo ci) {
        spawnPotentials = SimpleWeightedRandomList.empty();
    }

    @Inject(method = "isNearPlayer", at = @At("HEAD"), cancellable = true)
    private void vpu$stopWhenPowered(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (level.getBlockState(pos).is(Blocks.SPAWNER) && level.hasNeighborSignal(pos)) cir.setReturnValue(false);
    }

    @ModifyArg(method = "clientTick", index = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private ParticleOptions vpu$purpleParticles(ParticleOptions particle) {
        if (particle != ParticleTypes.FLAME) return particle;
        SpawnerUpgrade upgrade = SpawnerUpgrade.of(minSpawnDelay, maxSpawnDelay, requiredPlayerRange);
        return upgrade == null || upgrade == SpawnerUpgrade.NONE ? particle : ParticleTypes.WITCH;
    }
}