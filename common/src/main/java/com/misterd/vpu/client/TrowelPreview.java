package com.misterd.vpu.client;

import com.misterd.vpu.compat.bridging.BridgingCompat;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.misterd.vpu.util.TrowelRow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class TrowelPreview {

    private static final GizmoStyle OUTLINE = GizmoStyle.stroke(0x99FFFFFF);

    public static void draw() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !player.mayBuild() || minecraft.gui.hud.isHidden()) return;

        InteractionHand hand = getTrowelHand(player);
        if (hand == null) return;

        if (minecraft.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) drawRow(player, hand, hit);

        BlockHitResult bridge = BridgingCompat.getTarget();
        if (bridge != null) drawRow(player, hand, bridge);
    }

    private static void drawRow(LocalPlayer player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        int length = BuildersTrowelItem.getLength(stack);
        int available = BuildersTrowelItem.getAvailableBlocks(player, stack);
        if (length == 1 || available == 0) return;

        List<BlockPos> positions = new ArrayList<>();
        new TrowelRow(player, hand, stack, hit).visit(length, target -> positions.size() < available
                && BuildersTrowelItem.hasRoom(player, stack, target.getBlockPos())
                && positions.add(target.getBlockPos()));

        for (BlockPos pos : positions) Gizmos.cuboid(new AABB(pos), OUTLINE);
    }

    @Nullable
    private static InteractionHand getTrowelHand(LocalPlayer player) {
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.getItem() instanceof BuildersTrowelItem) return InteractionHand.MAIN_HAND;
        if (mainHand.getItem() instanceof BlockItem) return null;
        return player.getOffhandItem().getItem() instanceof BuildersTrowelItem ? InteractionHand.OFF_HAND : null;
    }
}
