package com.misterd.vpu.util;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Set;

public class PickaxeTorches {
    private static final Set<Item> TORCHES = Set.of(Items.TORCH, Items.SOUL_TORCH, Items.REDSTONE_TORCH);

    public static InteractionResult place(ItemStack tool, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || context.getHand() != InteractionHand.MAIN_HAND || !tool.is(ItemTags.PICKAXES)) return InteractionResult.PASS;
        if (!VPUFeatures.config().pickaxeTorches || !isOffhandFree(player)) return InteractionResult.PASS;

        ItemStack torch = findTorch(player);
        if (torch.isEmpty()) return InteractionResult.PASS;

        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        UseOnContext torchContext = new UseOnContext(context.getLevel(), player, context.getHand(), torch, hit) {};
        InteractionResult result = torch.useOn(torchContext);
        return result.consumesAction() ? result : InteractionResult.PASS;
    }

    private static boolean isOffhandFree(Player player) {
        ItemStack offhand = player.getOffhandItem();
        return offhand.isEmpty() || offhand.getUseAnimation() == ItemUseAnimation.BLOCK;
    }

    private static ItemStack findTorch(Player player) {
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (TORCHES.contains(stack.getItem())) return stack;
        }
        return ItemStack.EMPTY;
    }
}