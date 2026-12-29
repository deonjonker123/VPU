package com.misterd.vpu.blockentity.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.blockentity.custom.ReinforcedShulkerBoxBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ShulkerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ShulkerBoxBlock;

import java.util.EnumMap;
import java.util.Map;

public class ReinforcedShulkerBoxRenderer implements BlockEntityRenderer<ReinforcedShulkerBoxBlockEntity> {

    private static final RenderType UNDYED = vanillaLayer("shulker");
    private static final Map<DyeColor, RenderType> DYED = createDyedLayers();
    private static final RenderType REINFORCEMENT = RenderType.entityCutoutNoCull(Vanillaplusutils.id("textures/entity/shulker_box/reinforced_overlay.png"));

    private final ShulkerModel<?> model;

    public ReinforcedShulkerBoxRenderer(BlockEntityRendererProvider.Context context) {
        model = new ShulkerModel<>(context.bakeLayer(ModelLayers.SHULKER));
    }

    private static RenderType vanillaLayer(String texture) {
        return RenderType.entityCutoutNoCull(ResourceLocation.withDefaultNamespace("textures/entity/shulker/" + texture + ".png"));
    }

    private static Map<DyeColor, RenderType> createDyedLayers() {
        Map<DyeColor, RenderType> layers = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) layers.put(color, vanillaLayer("shulker_" + color.getName()));
        return layers;
    }

    @Override
    public void render(ReinforcedShulkerBoxBlockEntity box, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Direction facing = box.getBlockState().getValue(ShulkerBoxBlock.FACING);
        float progress = box.getProgress(partialTick);
        DyeColor color = box.getColor();

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(0.9995F, 0.9995F, 0.9995F);
        poseStack.mulPose(facing.getRotation());
        poseStack.scale(1.0F, -1.0F, -1.0F);
        poseStack.translate(0.0F, -1.0F, 0.0F);

        ModelPart lid = model.getLid();
        lid.setPos(0.0F, 24.0F - progress * 8.0F, 0.0F);
        lid.yRot = 270.0F * progress * Mth.DEG_TO_RAD;

        RenderType shell = color == null ? UNDYED : DYED.get(color);
        model.renderToBuffer(poseStack, buffer.getBuffer(shell), packedLight, packedOverlay);
        model.renderToBuffer(poseStack, buffer.getBuffer(REINFORCEMENT), packedLight, packedOverlay);
        poseStack.popPose();
    }
}