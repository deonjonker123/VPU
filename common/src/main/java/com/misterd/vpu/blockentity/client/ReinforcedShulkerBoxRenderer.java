package com.misterd.vpu.blockentity.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.blockentity.custom.ReinforcedShulkerBoxBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ReinforcedShulkerBoxRenderer implements BlockEntityRenderer<ReinforcedShulkerBoxBlockEntity, ShulkerBoxRenderState> {

    private static final SpriteId REINFORCEMENT = Sheets.SHULKER_MAPPER.apply(Vanillaplusutils.id("reinforced_overlay"));
    private static final float REINFORCEMENT_SCALE = 1.0075F;

    private final ShulkerBoxRenderer box;

    public ReinforcedShulkerBoxRenderer(BlockEntityRendererProvider.Context context) {
        box = new ShulkerBoxRenderer(context);
    }

    @Override
    public ShulkerBoxRenderState createRenderState() {
        return box.createRenderState();
    }

    @Override
    public void extractRenderState(ReinforcedShulkerBoxBlockEntity blockEntity, ShulkerBoxRenderState state, float partialTick, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        box.extractRenderState(blockEntity, state, partialTick, cameraPosition, breakProgress);
    }

    @Override
    public void submit(ShulkerBoxRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        box.submit(state, poseStack, collector, camera);

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(REINFORCEMENT_SCALE, REINFORCEMENT_SCALE, REINFORCEMENT_SCALE);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        poseStack.mulPose(ShulkerBoxRenderer.modelTransform(state.direction));
        box.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.progress, null, REINFORCEMENT, 0);
        poseStack.popPose();
    }
}
