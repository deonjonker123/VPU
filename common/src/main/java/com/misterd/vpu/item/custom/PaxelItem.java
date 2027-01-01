package com.misterd.vpu.item.custom;

import com.misterd.vpu.item.VPUToolMaterials;
import com.misterd.vpu.tag.VPUBlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.phys.BlockHitResult;

public class PaxelItem extends Item {

    public PaxelItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        super(properties.tool(VPUToolMaterials.forPaxel(material), VPUBlockTags.PAXEL_MINEABLE, attackDamage, attackSpeed, 0.0F));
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
            context.getItemInHand().hurtAndBreak(1, player, context.getHand());
        }
        return result;
    }
}