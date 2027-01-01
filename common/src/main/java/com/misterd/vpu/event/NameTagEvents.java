package com.misterd.vpu.event;

import com.misterd.vpu.client.VanillaplusutilsClient;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.blay09.mods.balm.platform.event.callback.ItemCallback;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class NameTagEvents {

    public static void register() {
        ItemCallback.Use.EVENT.register(NameTagEvents::onUseItem);
    }

    private static InteractionEventResult onUseItem(Player player, Level level, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionEventResult.DEFAULT;

        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.NAME_TAG)) return InteractionEventResult.DEFAULT;

        if (level.isClientSide()) VanillaplusutilsClient.openNameTagScreen(stack);

        return InteractionEventResult.SUCCESS;
    }
}