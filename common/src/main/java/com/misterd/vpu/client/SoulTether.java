package com.misterd.vpu.client;

import com.misterd.vpu.entity.custom.DeathSpirit;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SoulTether {
    private static final double RANGE = 24.0;
    private static final int SEGMENTS = 64;
    private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
    private static final Vec3 EAST = new Vec3(1.0, 0.0, 0.0);

    public static void draw(Camera camera, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !player.isAlive() || player.isSpectator() || minecraft.options.hideGui) return;

        List<DeathSpirit> spirits = player.level().getEntitiesOfClass(DeathSpirit.class, player.getBoundingBox().inflate(RANGE));
        if (spirits.isEmpty()) return;

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        spirits.forEach(spirit -> drawTether(builder, camera.getPosition(), player, spirit, partialTick));
        MeshData mesh = builder.build();
        if (mesh == null) return;

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.drawWithShader(mesh);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void drawTether(BufferBuilder builder, Vec3 camera, LocalPlayer player, DeathSpirit spirit, float partialTick) {
        Vec3 from = player.getPosition(partialTick).add(0.0, player.getBbHeight() * 0.55, 0.0).subtract(camera);
        Vec3 to = spirit.getPosition(partialTick).add(0.0, spirit.getHover(partialTick) + 1.1, 0.0).subtract(camera);
        double distance = from.distanceTo(to);
        if (distance > RANGE || distance < 0.3) return;

        float closeness = 1.0F - (float) (distance / RANGE);
        float opacity = (0.25F + closeness * 0.75F) * Mth.clamp(closeness * 8.0F, 0.0F, 1.0F);
        opacity *= Mth.clamp(1.0F - spirit.getRise(partialTick) * 3.0F, 0.0F, 1.0F);
        if (opacity <= 0.0F) return;

        float time = player.tickCount + partialTick;
        Vec3[] strand = createStrand(from, to, distance, time, 0.0F);
        drawStrand(builder, strand, 0.1F, 0.1F, 0.6F, 0.8F, opacity * 0.3F);
        drawStrand(builder, strand, 0.022F, 0.7F, 1.0F, 1.0F, opacity * 0.9F);
        drawStrand(builder, createStrand(from, to, distance, time, Mth.PI), 0.014F, 0.3F, 0.85F, 0.95F, opacity * 0.6F);
    }

    private static Vec3[] createStrand(Vec3 from, Vec3 to, double distance, float time, float phase) {
        Vec3 axis = to.subtract(from).normalize();
        Vec3 side = axis.cross(Math.abs(axis.y) > 0.95 ? EAST : UP).normalize();
        Vec3 lift = side.cross(axis);
        Vec3[] points = new Vec3[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            double progress = (double) i / SEGMENTS;
            double taper = Math.sin(Math.PI * progress);
            double angle = progress * distance * 0.9 - time * 0.1 + phase;
            double sideways = (Math.sin(angle) * 0.2 + Math.sin(angle * 0.45 + 1.7) * 0.12) * taper;
            double upwards = Math.cos(angle * 0.8) * 0.18 * taper;
            points[i] = from.lerp(to, progress).add(side.scale(sideways)).add(lift.scale(upwards));
        }
        return points;
    }

    private static void drawStrand(BufferBuilder builder, Vec3[] points, float width, float red, float green, float blue, float alpha) {
        for (int i = 0; i < SEGMENTS; i++) {
            Vec3 start = points[i];
            Vec3 end = points[i + 1];
            Vec3 startEdge = getEdge(points, i, width);
            Vec3 endEdge = getEdge(points, i + 1, width);
            float startAlpha = alpha * getEndFade(i);
            float endAlpha = alpha * getEndFade(i + 1);
            addVertex(builder, start.add(startEdge), red, green, blue, startAlpha);
            addVertex(builder, start.subtract(startEdge), red, green, blue, startAlpha);
            addVertex(builder, end.subtract(endEdge), red, green, blue, endAlpha);
            addVertex(builder, end.add(endEdge), red, green, blue, endAlpha);
        }
    }

    private static Vec3 getEdge(Vec3[] points, int index, float width) {
        Vec3 direction = points[Math.min(index + 1, SEGMENTS)].subtract(points[Math.max(index - 1, 0)]);
        return direction.cross(points[index]).normalize().scale(width);
    }

    private static float getEndFade(int index) {
        return Mth.clamp(Math.min(index, SEGMENTS - index) / 8.0F, 0.0F, 1.0F);
    }

    private static void addVertex(BufferBuilder builder, Vec3 position, float red, float green, float blue, float alpha) {
        builder.addVertex((float) position.x, (float) position.y, (float) position.z).setColor(red, green, blue, alpha);
    }
}