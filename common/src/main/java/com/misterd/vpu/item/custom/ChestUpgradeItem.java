package com.misterd.vpu.item.custom;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUShulkerBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChestUpgradeItem extends Item {

    public ChestUpgradeItem(Properties properties) {
        super(properties);
    }

    @Nullable
    public Block getUpgradedBlock(BlockState state) {
        if (state.is(Blocks.CHEST)) return VPUBlocks.REINFORCED_CHEST.asBlock();
        if (state.is(Blocks.BARREL)) return VPUBlocks.REINFORCED_BARREL.asBlock();
        if (state.getBlock() instanceof ShulkerBoxBlock box && state.is(ShulkerBoxBlock.getBlockByColor(box.getColor()))) {
            return VPUShulkerBlocks.byColor(box.getColor()).asBlock();
        }
        return null;
    }

    private static Component getUpgradeText(Block block, Block upgradedBlock) {
        return Component.translatable("tooltip.vpu.chest_upgrade", block.getName(), upgradedBlock.getName()).withStyle(ChatFormatting.GRAY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(getUpgradeText(Blocks.CHEST, VPUBlocks.REINFORCED_CHEST.asBlock()));
        tooltip.add(getUpgradeText(Blocks.BARREL, VPUBlocks.REINFORCED_BARREL.asBlock()));
        tooltip.add(getUpgradeText(Blocks.SHULKER_BOX, VPUShulkerBlocks.REINFORCED_SHULKER_BOX.asBlock()));
    }
}