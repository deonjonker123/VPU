package com.misterd.vpu.item.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public class ObsidianBoatItem extends Item {

    private final Supplier<? extends EntityType<? extends AbstractBoat>> boatType;

    public ObsidianBoatItem(Supplier<? extends EntityType<? extends AbstractBoat>> boatType, Properties properties) {
        super(properties);
        this.boatType = boatType;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK || isInsideEntity(level, player)) return InteractionResult.PASS;

        AbstractBoat boat = boatType.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (boat == null) return InteractionResult.FAIL;

        Vec3 pos = hit.getLocation();
        boat.setInitialPos(pos.x, pos.y, pos.z);
        boat.setYRot(player.getYRot());
        if (level instanceof ServerLevel serverLevel) {
            EntityType.<AbstractBoat>createDefaultStackConfig(serverLevel, stack, player).accept(boat);
        }
        if (!level.noCollision(boat, boat.getBoundingBox())) return InteractionResult.FAIL;

        if (!level.isClientSide()) {
            level.addFreshEntity(boat);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
            stack.consume(1, player);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    private static boolean isInsideEntity(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        AABB area = player.getBoundingBox().expandTowards(player.getViewVector(1.0F).scale(5.0)).inflate(1.0);
        for (Entity entity : level.getEntities(player, area, EntitySelector.CAN_BE_PICKED)) {
            if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) return true;
        }
        return false;
    }
}