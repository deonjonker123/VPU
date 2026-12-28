package com.misterd.vpu.entity.custom;

import com.misterd.vpu.util.Spirits;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class DeathSpirit extends Entity {
    private static final int RISE_TICKS = 40;
    private static final EntityDataAccessor<Boolean> RISING = SynchedEntityData.defineId(DeathSpirit.class, EntityDataSerializers.BOOLEAN);

    private final Map<String, ItemStack> items = new LinkedHashMap<>();
    @Nullable
    private UUID owner;
    private int experience;
    private int riseTicks;

    public DeathSpirit(EntityType<? extends DeathSpirit> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void fill(UUID owner, Map<String, ItemStack> items, int experience) {
        this.owner = owner;
        this.items.putAll(items);
        this.experience = experience;
    }

    public Map<String, ItemStack> takeItems() {
        Map<String, ItemStack> taken = new LinkedHashMap<>(items);
        items.clear();
        return taken;
    }

    public int takeExperience() {
        int taken = experience;
        experience = 0;
        return taken;
    }

    public void dropContents() {
        takeItems().values().forEach(this::spawnAtLocation);
        if (level() instanceof ServerLevel serverLevel) ExperienceOrb.award(serverLevel, position(), takeExperience());
    }

    public void rise() {
        entityData.set(RISING, true);
    }

    public boolean isRising() {
        return entityData.get(RISING);
    }

    public float getRise(float partialTick) {
        return isRising() ? Mth.clamp((riseTicks + partialTick) / RISE_TICKS, 0.0F, 1.0F) : 0.0F;
    }

    public float getHover(float partialTick) {
        return 0.15F + Mth.sin((tickCount + partialTick) / 12.0F) * 0.1F;
    }

    @Override
    public void tick() {
        super.tick();
        if (isRising()) riseTicks++;

        if (!level().isClientSide) {
            if (riseTicks >= RISE_TICKS) discard();
            return;
        }

        if (isRising()) {
            double height = getRise(0.0F) * 4.0;
            level().addParticle(ParticleTypes.SOUL, getRandomX(0.6), getRandomY() + height, getRandomZ(0.6), 0.0, 0.08, 0.0);
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.6), getRandomY() + height, getRandomZ(0.6), 0.0, 0.05, 0.0);
        } else if (random.nextInt(4) == 0) {
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0.0, 0.02, 0.0);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (isRising()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer serverPlayer) {
            if (!player.getUUID().equals(owner)) return InteractionResult.PASS;
            Spirits.collect(serverPlayer, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void kill() {
        if (!level().isClientSide) dropContents();
        super.kill();
    }

    @Override
    public boolean broadcastToPlayer(ServerPlayer player) {
        return player.getUUID().equals(owner);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return isRising() ? super.getBoundingBoxForCulling().expandTowards(0.0, 6.0, 0.0) : super.getBoundingBoxForCulling();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved() && !isRising();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return !isRising() && super.shouldBeSaved();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(RISING, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        experience = tag.getInt("Experience");
        items.clear();
        ListTag itemTags = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < itemTags.size(); i++) {
            CompoundTag itemTag = itemTags.getCompound(i);
            ItemStack.parse(registryAccess(), itemTag.getCompound("Item")).ifPresent(stack -> items.put(itemTag.getString("Slot"), stack));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putInt("Experience", experience);
        ListTag itemTags = new ListTag();
        items.forEach((slot, stack) -> {
            CompoundTag itemTag = new CompoundTag();
            itemTag.putString("Slot", slot);
            itemTag.put("Item", stack.save(registryAccess()));
            itemTags.add(itemTag);
        });
        tag.put("Items", itemTags);
    }
}