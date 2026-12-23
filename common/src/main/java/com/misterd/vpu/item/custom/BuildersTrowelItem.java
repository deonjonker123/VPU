package com.misterd.vpu.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

public class BuildersTrowelItem extends Item {

    public BuildersTrowelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        List<ItemStack> blocks = getHotbarBlocks(player.getInventory());
        if (blocks.isEmpty()) return InteractionResult.PASS;

        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;

        ItemStack chosen = pickRandom(blocks, level.getRandom());
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        BlockPlaceContext placeContext = new BlockPlaceContext(player, context.getHand(), chosen, hit);

        InteractionResult result = ((BlockItem) chosen.getItem()).place(placeContext);
        if (result.consumesAction()) {
            SoundType sound = level.getBlockState(placeContext.getClickedPos()).getSoundType();
            player.playNotifySound(sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        }
        return result;
    }

    private static List<ItemStack> getHotbarBlocks(Inventory inventory) {
        List<ItemStack> blocks = new ArrayList<>();
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof BlockItem) blocks.add(stack);
        }
        return blocks;
    }

    private static ItemStack pickRandom(List<ItemStack> blocks, RandomSource random) {
        int roll = random.nextInt(blocks.stream().mapToInt(ItemStack::getCount).sum());
        for (ItemStack stack : blocks) {
            roll -= stack.getCount();
            if (roll < 0) return stack;
        }
        return blocks.getFirst();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.vpu.builders_trowel").withStyle(ChatFormatting.GOLD));
    }
}