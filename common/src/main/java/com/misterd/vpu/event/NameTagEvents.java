package com.misterd.vpu.event;

import com.misterd.vpu.client.VanillaplusutilsClient;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.UseItemEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class NameTagEvents {

    public static void register() {
        Balm.getEvents().onEvent(UseItemEvent.class, NameTagEvents::onUseItem);
    }

    private static void onUseItem(UseItemEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        ItemStack stack = event.getPlayer().getItemInHand(event.getHand());
        if (!stack.is(Items.NAME_TAG)) return;

        if (event.getLevel().isClientSide) VanillaplusutilsClient.openNameTagScreen(stack);

        event.setResult(InteractionResult.SUCCESS);
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
    }
}