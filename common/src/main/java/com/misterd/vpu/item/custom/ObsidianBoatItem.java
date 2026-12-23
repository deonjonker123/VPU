package com.misterd.vpu.item.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class ObsidianBoatItem extends Item {

    private static final Predicate<Entity> ENTITY_PREDICATE = EntitySelector.NO_SPECTATORS.and(Entity::isPickable);

    private final Supplier<? extends EntityType<? extends Boat>> boatType;

    public ObsidianBoatItem(Supplier<? extends EntityType<? extends Boat>> boatType, Properties properties) {
        super(properties);
        this.boatType = boatType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK || isInsideEntity(level, player)) return InteractionResultHolder.pass(stack);

        Boat boat = boatType.get().create(level);
        if (boat == null) return InteractionResultHolder.fail(stack);

        Vec3 pos = hit.getLocation();
        boat.moveTo(pos.x, pos.y, pos.z, player.getYRot(), 0.0F);
        if (level instanceof ServerLevel serverLevel) {
            EntityType.<Boat>createDefaultStackConfig(serverLevel, stack, player).accept(boat);
        }
        if (!level.noCollision(boat, boat.getBoundingBox())) return InteractionResultHolder.fail(stack);

        if (!level.isClientSide) {
            level.addFreshEntity(boat);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
            stack.consume(1, player);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static boolean isInsideEntity(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        AABB area = player.getBoundingBox().expandTowards(player.getViewVector(1.0F).scale(5.0)).inflate(1.0);
        for (Entity entity : level.getEntities(player, area, ENTITY_PREDICATE)) {
            if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) return true;
        }
        return false;
    }
}