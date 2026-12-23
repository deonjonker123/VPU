package com.misterd.vpu.villager;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.Objects;

public class TradeReroll {

    public static final int REROLL_BUTTON_ID = 0;
    public static final int FIRST_LOCK_BUTTON_ID = 1;
    public static final int MAX_LOCKS = 15;
    public static final int MAX_ATTEMPTS = 20;
    public static final int VISIBLE_OFFERS = 7;

    public static boolean isLocked(int locks, int offer) {
        return offer < MAX_LOCKS && (locks & 1 << offer) != 0;
    }

    public static boolean isSameTrade(MerchantOffer first, MerchantOffer second) {
        return first.getResult().is(second.getResult().getItem())
                && first.getBaseCostA().is(second.getBaseCostA().getItem())
                && first.getCostB().is(second.getCostB().getItem())
                && Objects.equals(first.getResult().get(DataComponents.STORED_ENCHANTMENTS), second.getResult().get(DataComponents.STORED_ENCHANTMENTS));
    }
}