package com.misterd.vpu.blockentity.client;

import com.misterd.vpu.blockentity.custom.TieredChestBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;

import java.util.HashMap;
import java.util.Map;

public class TieredChestItemRenderer {

    private static final Map<Block, TieredChestBlockEntity> CHESTS = new HashMap<>();

    public static void render(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        TieredChestBlockEntity chest = CHESTS.computeIfAbsent(Block.byItem(stack.getItem()),
                block -> new TieredChestBlockEntity(BlockPos.ZERO, block.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH)));
        Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(chest, poseStack, buffer, packedLight, packedOverlay);
    }
}