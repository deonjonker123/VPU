package com.misterd.vpu.client;

import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.misterd.vpu.util.TrowelRow;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.client.BlockHighlightDrawEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class TrowelPreview {

    public static void register() {
        Balm.getEvents().onEvent(BlockHighlightDrawEvent.class, TrowelPreview::onDrawHighlight);
    }

    private static void onDrawHighlight(BlockHighlightDrawEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof BuildersTrowelItem)) return;

        int length = BuildersTrowelItem.getLength(stack);
        int available = BuildersTrowelItem.getAvailableBlocks(player, stack);
        if (length == 1 || available == 0) return;

        List<BlockPos> positions = new ArrayList<>();
        new TrowelRow(player, InteractionHand.MAIN_HAND, stack, event.getHitResult())
                .visit(length, target -> positions.size() < available && positions.add(target.getBlockPos()));

        Vec3 offset = event.getCamera().getPosition().reverse();
        VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());
        for (BlockPos pos : positions) {
            LevelRenderer.renderLineBox(event.getPoseStack(), consumer, new AABB(pos).move(offset), 1.0F, 1.0F, 1.0F, 0.6F);
        }
    }
}