package com.misterd.vpu.blockentity.client;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.blockentity.custom.ReinforcedChestBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;

public class ReinforcedChestItemRenderer {

    private static ReinforcedChestBlockEntity chest;

    public static void render(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (chest == null) {
            chest = new ReinforcedChestBlockEntity(BlockPos.ZERO,
                    VPUBlocks.REINFORCED_CHEST.asBlock().defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        }
        Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(chest, poseStack, buffer, packedLight, packedOverlay);
    }
}