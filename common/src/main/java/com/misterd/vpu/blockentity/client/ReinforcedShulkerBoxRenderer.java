package com.misterd.vpu.blockentity.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.blockentity.custom.ReinforcedShulkerBoxBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ShulkerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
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
    private static final float REINFORCEMENT_THICKNESS = 0.06F;
    private static final float SCALE = 0.992F;

    private final ShulkerModel<?> shell;
    private final ShulkerModel<?> reinforcement;

    public ReinforcedShulkerBoxRenderer(BlockEntityRendererProvider.Context context) {
        shell = new ShulkerModel<>(context.bakeLayer(ModelLayers.SHULKER));
        reinforcement = new ShulkerModel<>(createReinforcement().bakeRoot());
    }

    private static LayerDefinition createReinforcement() {
        CubeDeformation thickness = new CubeDeformation(REINFORCEMENT_THICKNESS);
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 12.0F, 16.0F, thickness), PartPose.offset(0.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 28).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 8.0F, 16.0F, thickness), PartPose.offset(0.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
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
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.mulPose(facing.getRotation());
        poseStack.scale(1.0F, -1.0F, -1.0F);
        poseStack.translate(0.0F, -1.0F, 0.0F);

        openLid(shell, progress);
        openLid(reinforcement, progress);

        RenderType shellLayer = color == null ? UNDYED : DYED.get(color);
        shell.renderToBuffer(poseStack, buffer.getBuffer(shellLayer), packedLight, packedOverlay);
        reinforcement.renderToBuffer(poseStack, buffer.getBuffer(REINFORCEMENT), packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void openLid(ShulkerModel<?> model, float progress) {
        ModelPart lid = model.getLid();
        lid.setPos(0.0F, 24.0F - progress * 8.0F, 0.0F);
        lid.yRot = 270.0F * progress * Mth.DEG_TO_RAD;
    }
}