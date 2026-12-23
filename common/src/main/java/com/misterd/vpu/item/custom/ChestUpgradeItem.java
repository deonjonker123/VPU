package com.misterd.vpu.item.custom;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.util.ChestTier;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class ChestUpgradeItem extends Item {

    private final ChestTier tier;

    public ChestUpgradeItem(ChestTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    @Nullable
    public Block getUpgradedBlock(BlockState state) {
        if (state.is(getBaseBlock(Blocks.CHEST, VPUBlocks.CHESTS))) return VPUBlocks.CHESTS.get(tier).asBlock();
        if (state.is(getBaseBlock(Blocks.BARREL, VPUBlocks.BARRELS))) return VPUBlocks.BARRELS.get(tier).asBlock();
        return null;
    }

    private Block getBaseBlock(Block vanillaBlock, Map<ChestTier, DeferredBlock> tieredBlocks) {
        if (tier == ChestTier.IRON) return vanillaBlock;
        return tieredBlocks.get(ChestTier.values()[tier.ordinal() - 1]).asBlock();
    }

    private Component getUpgradeText(Block vanillaBlock, Map<ChestTier, DeferredBlock> tieredBlocks) {
        return Component.translatable("tooltip.vpu.chest_upgrade",
                getBaseBlock(vanillaBlock, tieredBlocks).getName(), tieredBlocks.get(tier).asBlock().getName()).withStyle(ChatFormatting.GRAY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(getUpgradeText(Blocks.CHEST, VPUBlocks.CHESTS));
        tooltip.add(getUpgradeText(Blocks.BARREL, VPUBlocks.BARRELS));
    }
}