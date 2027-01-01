package com.misterd.vpu.villager;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.Items;

public class EmeraldLure {

    public static final float FOLLOW_SPEED = 0.6F;

    private static final double RANGE = 10.0;
    private static final double STOP_DISTANCE = 2.5;

    private static final TargetingConditions HOLDING_EMERALD = TargetingConditions.forNonCombat()
            .range(RANGE)
            .ignoreLineOfSight()
            .selector((entity, level) -> entity.isHolding(Items.EMERALD));

    public static boolean tick(ServerLevel level, Villager villager, boolean wasLured) {
        Brain<Villager> brain = villager.getBrain();
        Player player = canBeLured(villager) ? level.getNearestPlayer(HOLDING_EMERALD, villager) : null;

        if (player == null) {
            if (wasLured) {
                brain.eraseMemory(MemoryModuleType.WALK_TARGET);
                brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
            }
            return false;
        }

        brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(player, true));
        if (villager.distanceToSqr(player) < STOP_DISTANCE * STOP_DISTANCE) {
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        } else {
            brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new EntityTracker(player, false), FOLLOW_SPEED, 2));
        }
        return true;
    }

    private static boolean canBeLured(Villager villager) {
        Brain<Villager> brain = villager.getBrain();
        return !villager.isSleeping()
                && !villager.isTrading()
                && !brain.isActive(Activity.PANIC)
                && !brain.hasMemoryValue(MemoryModuleType.BREED_TARGET);
    }
}