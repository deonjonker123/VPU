package com.misterd.vpu.item.custom;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.util.ChestTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class ChestUpgradeItem extends Item {

    private final ChestTier tier;

    public ChestUpgradeItem(ChestTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public Block getBaseChest() {
        if (tier == ChestTier.IRON) return Blocks.CHEST;
        return VPUBlocks.CHESTS.get(ChestTier.values()[tier.ordinal() - 1]).asBlock();
    }

    public Block getUpgradedChest() {
        return VPUBlocks.CHESTS.get(tier).asBlock();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.vpu.chest_upgrade", getBaseChest().getName(), getUpgradedChest().getName()).withStyle(ChatFormatting.GRAY));
    }
}