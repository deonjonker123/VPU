package com.misterd.vpu.blockentity.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.custom.TieredChestBlock;
import com.misterd.vpu.blockentity.custom.TieredChestBlockEntity;
import com.misterd.vpu.util.ChestTier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.EnumMap;
import java.util.Map;

public class TieredChestRenderer implements BlockEntityRenderer<TieredChestBlockEntity> {

    private static final Map<ChestTier, Map<ChestType, Material>> MATERIALS = createMaterials();

    private final Map<ChestType, ChestParts> parts = new EnumMap<>(ChestType.class);

    public TieredChestRenderer(BlockEntityRendererProvider.Context context) {
        parts.put(ChestType.SINGLE, ChestParts.of(context.bakeLayer(ModelLayers.CHEST)));
        parts.put(ChestType.LEFT, ChestParts.of(context.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT)));
        parts.put(ChestType.RIGHT, ChestParts.of(context.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT)));
    }

    private static Map<ChestTier, Map<ChestType, Material>> createMaterials() {
        Map<ChestTier, Map<ChestType, Material>> materials = new EnumMap<>(ChestTier.class);
        for (ChestTier tier : ChestTier.values()) {
            Map<ChestType, Material> byType = new EnumMap<>(ChestType.class);
            for (ChestType type : ChestType.values()) {
                String suffix = type == ChestType.SINGLE ? "" : "_" + type.getSerializedName();
                byType.put(type, new Material(Sheets.CHEST_SHEET, Vanillaplusutils.id("entity/chest/" + tier.getName() + suffix)));
            }
            materials.put(tier, byType);
        }
        return materials;
    }

    @Override
    public void render(TieredChestBlockEntity chest, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = chest.getLevel();
        BlockState state = chest.getBlockState();
        ChestType type = state.getValue(ChestBlock.TYPE);

        DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> neighbors;
        if (level != null && state.getBlock() instanceof TieredChestBlock block) {
            neighbors = block.combine(state, level, chest.getBlockPos(), true);
        } else {
            neighbors = DoubleBlockCombiner.Combiner::acceptNone;
        }

        float closed = 1.0F - neighbors.apply(ChestBlock.opennessCombiner(chest)).get(partialTick);
        float openness = 1.0F - closed * closed * closed;
        int light = neighbors.apply(new BrightnessCombiner<>()).applyAsInt(packedLight);

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.getValue(ChestBlock.FACING).toYRot()));
        poseStack.translate(-0.5F, -0.5F, -0.5F);

        VertexConsumer consumer = MATERIALS.get(chest.getTier()).get(type).buffer(buffer, RenderType::entityCutout);
        parts.get(type).render(poseStack, consumer, openness, light, packedOverlay);
        poseStack.popPose();
    }

    private record ChestParts(ModelPart lid, ModelPart lock, ModelPart bottom) {

        static ChestParts of(ModelPart root) {
            return new ChestParts(root.getChild("lid"), root.getChild("lock"), root.getChild("bottom"));
        }

        void render(PoseStack poseStack, VertexConsumer consumer, float openness, int light, int overlay) {
            lid.xRot = -(openness * ((float) Math.PI / 2F));
            lock.xRot = lid.xRot;
            lid.render(poseStack, consumer, light, overlay);
            lock.render(poseStack, consumer, light, overlay);
            bottom.render(poseStack, consumer, light, overlay);
        }
    }
}