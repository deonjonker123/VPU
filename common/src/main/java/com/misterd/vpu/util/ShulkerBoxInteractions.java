package com.misterd.vpu.util;

import com.misterd.vpu.block.VPUShulkerBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.dispenser.ShulkerBoxDispenseBehavior;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ShulkerBoxInteractions {

    public static void register() {
        VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().forEach(box -> {
            DispenserBlock.registerBehavior(box, new ShulkerBoxDispenseBehavior());
            if (box != VPUShulkerBlocks.REINFORCED_SHULKER_BOX) {
                CauldronInteraction.WATER.map().put(box.asItem(), ShulkerBoxInteractions::wash);
            }
        });
    }

    private static ItemInteractionResult wash(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (!level.isClientSide) {
            ItemStack washed = stack.transmuteCopy(VPUShulkerBlocks.REINFORCED_SHULKER_BOX, 1);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, washed, false));
            player.awardStat(Stats.CLEAN_SHULKER_BOX);
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}