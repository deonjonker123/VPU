package com.misterd.vpu.blockentity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;

public class ReinforcedItemRenderer {

    private static final Map<Block, BlockEntity> BLOCK_ENTITIES = new HashMap<>();

    public static void render(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockEntity blockEntity = BLOCK_ENTITIES.computeIfAbsent(Block.byItem(stack.getItem()), ReinforcedItemRenderer::createBlockEntity);
        if (blockEntity == null) return;
        Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(blockEntity, poseStack, buffer, packedLight, packedOverlay);
    }

    private static BlockEntity createBlockEntity(Block block) {
        if (!(block instanceof EntityBlock entityBlock)) return null;
        return entityBlock.newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
    }
}