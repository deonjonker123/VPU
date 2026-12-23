package com.misterd.vpu.item.custom;

import com.misterd.vpu.item.PaxelTier;
import com.misterd.vpu.tag.VPUBlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;

public class PaxelItem extends DiggerItem {

    public PaxelItem(Tier tier, Properties properties) {
        super(new PaxelTier(tier), VPUBlockTags.PAXEL_MINEABLE, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        InteractionResult result = useAs(Items.IRON_AXE, context);
        return result == InteractionResult.PASS ? useAs(Items.IRON_SHOVEL, context) : result;
    }

    private static InteractionResult useAs(Item tool, UseOnContext context) {
        Player player = context.getPlayer();
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        UseOnContext toolContext = new UseOnContext(context.getLevel(), player, context.getHand(), new ItemStack(tool), hit) {};

        InteractionResult result = tool.useOn(toolContext);
        if (result.consumesAction() && player != null) {
            context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
        }
        return result;
    }
}