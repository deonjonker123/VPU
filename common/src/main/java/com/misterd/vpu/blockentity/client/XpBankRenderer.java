package com.misterd.vpu.blockentity.client;

import com.misterd.vpu.blockentity.custom.XpBankBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class XpBankRenderer implements BlockEntityRenderer<XpBankBlockEntity> {

    private static final ItemStack BOTTLE = new ItemStack(Items.EXPERIENCE_BOTTLE);
    private static final int SPIN_TICKS = 180;
    private static final float BOB_TICKS = 60.0F;
    private static final double LABEL_RANGE = 16.0;
    private static final float LABEL_SCALE = 0.025F;
    private static final int LABEL_COLOR = 0xFF80FF20;
    private static final int OUTLINE_COLOR = 0xFF000000;

    private final BlockEntityRendererProvider.Context context;

    public XpBankRenderer(BlockEntityRendererProvider.Context context) {
        this.context = context;
    }

    @Override
    public void render(XpBankBlockEntity bank, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = bank.getLevel();
        if (level == null || bank.getExperience() <= 0) return;

        renderBottle(level, partialTick, poseStack, buffer, packedLight);

        Vec3 camera = context.getBlockEntityRenderDispatcher().camera.getPosition();
        if (camera.closerThan(bank.getBlockPos().getCenter(), LABEL_RANGE)) renderLabel(bank, poseStack, buffer);
    }

    private void renderBottle(Level level, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float time = Math.floorMod(level.getGameTime(), SPIN_TICKS) + partialTick;
        float bob = Mth.sin(time * Mth.TWO_PI / BOB_TICKS) * 0.04F;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.34F + bob, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 360.0F / SPIN_TICKS));
        poseStack.scale(1.25F, 1.25F, 1.25F);
        context.getItemRenderer().renderStatic(BOTTLE, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, level, 0);
        poseStack.popPose();
    }

    private void renderLabel(XpBankBlockEntity bank, PoseStack poseStack, MultiBufferSource buffer) {
        Font font = context.getFont();
        FormattedCharSequence text = bank.getLabel().getVisualOrderText();

        poseStack.pushPose();
        poseStack.translate(0.5F, 1.4F, 0.5F);
        poseStack.mulPose(context.getEntityRenderer().cameraOrientation());
        poseStack.scale(LABEL_SCALE, -LABEL_SCALE, LABEL_SCALE);
        font.drawInBatch8xOutline(text, -font.width(text) / 2.0F, 0.0F, LABEL_COLOR, OUTLINE_COLOR,
                poseStack.last().pose(), buffer, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }
}