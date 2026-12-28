package com.misterd.vpu.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.tag.VPUEntityTags;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

public class HealthBars {
    private static final int HOSTILE = 0xD64848;
    private static final int PET = 0x68BA62;
    private static final int NEUTRAL = 0xDEBE78;
    private static final int LOST = 0xFFECD6;
    private static final int ARMOR = 0xBECDDE;
    private static final int BACKGROUND = 0x000000;

    private static final float HEIGHT = 0.05F;
    private static final float ARMOR_HEIGHT = 0.025F;
    private static final float GAP = 0.02F;
    private static final double OFFSET = 0.2;
    private static final float HOLD_TICKS = 8.0F;
    private static final float DRAIN_TICKS = 8.0F;
    private static final float FADE_TICKS = 10.0F;

    private static final Map<Integer, Bar> BARS = new HashMap<>();

    public static void onDamage(LivingEntity entity, DamageSource source) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !isEnabled() || !canHaveBar(entity)) return;
        if (!config().anyDamage && !isInvolved(player, entity, source)) return;

        Bar bar = BARS.get(entity.getId());
        if (bar == null || bar.entity != entity) {
            bar = new Bar(entity);
            BARS.put(entity.getId(), bar);
        }
        bar.hit();
    }

    public static void draw(Camera camera, MultiBufferSource.BufferSource buffers, DeltaTracker deltaTracker) {
        if (BARS.isEmpty()) return;

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        float duration = Math.max(config().seconds, 1) * 20.0F;
        BARS.values().removeIf(bar -> bar.entity.isRemoved() || bar.entity.level() != minecraft.level || bar.getAge(0.0F) >= duration);
        if (player == null || minecraft.options.hideGui || !isEnabled()) return;

        VertexConsumer consumer = buffers.getBuffer(RenderType.debugQuads());
        for (Bar bar : BARS.values()) {
            LivingEntity entity = bar.entity;
            if (entity.isInvisible() || entity == player.getVehicle()) continue;

            float partialTick = deltaTracker.getGameTimeDeltaPartialTick(!entity.level().tickRateManager().isEntityFrozen(entity));
            float opacity = Mth.clamp((duration - bar.getAge(partialTick)) / FADE_TICKS, 0.0F, 1.0F);
            drawBar(consumer, camera, player, bar, partialTick, opacity);
        }
        buffers.endBatch(RenderType.debugQuads());
    }

    private static void drawBar(VertexConsumer consumer, Camera camera, LocalPlayer player, Bar bar, float partialTick, float opacity) {
        LivingEntity entity = bar.entity;
        Vec3 position = entity.getPosition(partialTick).add(0.0, entity.getBbHeight() + OFFSET, 0.0).subtract(camera.getPosition());
        PoseStack poseStack = new PoseStack();
        poseStack.translate(position.x, position.y, position.z);
        poseStack.mulPose(camera.rotation());
        Matrix4f matrix = poseStack.last().pose();

        float width = Mth.clamp(entity.getBbWidth() * 1.6F, 0.6F, 1.6F);
        float left = -width / 2.0F;
        float health = left + width * bar.getHealth();
        float trail = left + width * bar.getTrail(partialTick);
        int solid = Math.round(255.0F * opacity);
        int faint = Math.round(120.0F * opacity);

        quad(consumer, matrix, left, health, 0.0F, HEIGHT, getColor(player, entity), solid);
        quad(consumer, matrix, health, trail, 0.0F, HEIGHT, LOST, solid);
        quad(consumer, matrix, trail, left + width, 0.0F, HEIGHT, BACKGROUND, faint);

        if (isWearingArmor(entity)) {
            float armor = left + width * Mth.clamp(entity.getArmorValue() / 20.0F, 0.0F, 1.0F);
            quad(consumer, matrix, left, armor, -GAP - ARMOR_HEIGHT, -GAP, ARMOR, solid);
        }
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix, float left, float right, float bottom, float top, int color, int alpha) {
        if (right <= left || alpha <= 0) return;

        int argb = alpha << 24 | color;
        consumer.addVertex(matrix, left, bottom, 0.0F).setColor(argb);
        consumer.addVertex(matrix, right, bottom, 0.0F).setColor(argb);
        consumer.addVertex(matrix, right, top, 0.0F).setColor(argb);
        consumer.addVertex(matrix, left, top, 0.0F).setColor(argb);
    }

    private static int getColor(LocalPlayer player, LivingEntity entity) {
        if (isPet(player, entity)) return PET;
        return entity instanceof Enemy ? HOSTILE : NEUTRAL;
    }

    private static boolean isWearingArmor(LivingEntity entity) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.isArmor() && entity.hasItemInSlot(slot)) return true;
        }
        return false;
    }

    private static boolean canHaveBar(LivingEntity entity) {
        return !(entity instanceof Player) && !(entity instanceof ArmorStand) && !entity.getType().is(VPUEntityTags.BOSSES);
    }

    private static boolean isInvolved(LocalPlayer player, LivingEntity entity, DamageSource source) {
        Entity attacker = source.getEntity();
        return attacker == player || isPet(player, attacker) || isPet(player, entity);
    }

    private static boolean isPet(LocalPlayer player, @Nullable Entity entity) {
        return entity instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID());
    }

    private static boolean isEnabled() {
        return config().enabled && !Balm.isModLoaded("neat");
    }

    private static VanillaplusutilsConfig.HealthBars config() {
        return Vanillaplusutils.config().healthBars;
    }

    private static class Bar {
        private final LivingEntity entity;
        private int hitTick;
        private float trailStart;

        private Bar(LivingEntity entity) {
            this.entity = entity;
            this.hitTick = entity.tickCount;
            this.trailStart = getHealth();
        }

        private void hit() {
            trailStart = getTrail(0.0F);
            hitTick = entity.tickCount;
        }

        private float getAge(float partialTick) {
            return entity.tickCount - hitTick + partialTick;
        }

        private float getHealth() {
            return Mth.clamp(entity.getHealth() / entity.getMaxHealth(), 0.0F, 1.0F);
        }

        private float getTrail(float partialTick) {
            float health = getHealth();
            float progress = Mth.clamp((getAge(partialTick) - HOLD_TICKS) / DRAIN_TICKS, 0.0F, 1.0F);
            return Math.max(health, Mth.lerp(progress, trailStart, health));
        }
    }
}