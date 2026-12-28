package com.misterd.vpu.entity.client;

import com.misterd.vpu.entity.custom.DeathSpirit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public class DeathSpiritRenderer extends EntityRenderer<DeathSpirit> {
    private static final float OPACITY = 0.45F;
    private static final float RISE_HEIGHT = 4.0F;
    private static final float RISE_SPIN = 360.0F;

    private final Map<DeathSpirit, GhostPlayer> ghosts = new WeakHashMap<>();

    public DeathSpiritRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(DeathSpirit spirit, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        LocalPlayer owner = Minecraft.getInstance().player;
        if (owner == null) return;

        float rise = spirit.getRise(partialTick);
        if (rise >= 1.0F) return;

        float eased = rise * rise;
        float facing = getYawTowards(spirit, owner.getPosition(partialTick)) + eased * RISE_SPIN;
        GhostPlayer ghost = ghosts.computeIfAbsent(spirit, key -> new GhostPlayer((ClientLevel) key.level(), owner));
        ghost.copyFrom(spirit, facing);

        RenderType bodyType = RenderType.itemEntityTranslucentCull(ghost.getSkin().texture());
        int alpha = Mth.clamp((int) (OPACITY * (1.0F - rise) * 255.0F), 0, 255);
        MultiBufferSource ghostBuffer = type -> {
            VertexConsumer consumer = buffer.getBuffer(type);
            return type == bodyType ? new GhostConsumer(consumer, alpha) : consumer;
        };

        poseStack.pushPose();
        poseStack.translate(0.0F, spirit.getHover(partialTick) + eased * RISE_HEIGHT, 0.0F);
        poseStack.scale(1.0F - eased, 1.0F + eased * 0.5F, 1.0F - eased);
        EntityRenderer<? super GhostPlayer> renderer = entityRenderDispatcher.getRenderer(ghost);
        renderer.render(ghost, facing, partialTick, poseStack, ghostBuffer, packedLight);
        poseStack.popPose();
    }

    private static float getYawTowards(DeathSpirit spirit, Vec3 target) {
        double x = target.x - spirit.getX();
        double z = target.z - spirit.getZ();
        return (float) (Mth.atan2(z, x) * Mth.RAD_TO_DEG) - 90.0F;
    }

    @Override
    protected int getBlockLightLevel(DeathSpirit spirit, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(DeathSpirit spirit) {
        return DefaultPlayerSkin.getDefaultTexture();
    }

    private record GhostConsumer(VertexConsumer consumer, int alpha) implements VertexConsumer {

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            consumer.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int ignored) {
            consumer.setColor(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            consumer.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            consumer.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            consumer.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            consumer.setNormal(x, y, z);
            return this;
        }
    }

    private static class GhostPlayer extends RemotePlayer {
        private GhostPlayer(ClientLevel level, LocalPlayer owner) {
            super(level, owner.getGameProfile());
            entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, owner.getEntityData().get(DATA_PLAYER_MODE_CUSTOMISATION));
        }

        private void copyFrom(DeathSpirit spirit, float yaw) {
            setPos(spirit.position());
            setYRot(yaw);
            setOldPosAndRot();
            yBodyRot = yaw;
            yBodyRotO = yaw;
            yHeadRot = yaw;
            yHeadRotO = yaw;
            tickCount = spirit.tickCount;
        }

        @Override
        public boolean isInvisible() {
            return true;
        }

        @Override
        public boolean isInvisibleTo(Player player) {
            return false;
        }
    }
}