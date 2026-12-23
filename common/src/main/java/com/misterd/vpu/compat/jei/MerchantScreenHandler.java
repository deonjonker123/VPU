package com.misterd.vpu.compat.jei;

import com.misterd.vpu.villager.TradeReroll;
import com.misterd.vpu.villager.TradeRerollMenu;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.renderer.Rect2i;

import java.util.List;

public class MerchantScreenHandler implements IGuiContainerHandler<MerchantScreen> {

    private static final int SCREEN_WIDTH = 276;
    private static final int SCREEN_HEIGHT = 166;

    @Override
    public List<Rect2i> getGuiExtraAreas(MerchantScreen screen) {
        if (!((TradeRerollMenu) screen.getMenu()).vpu$canReroll()) return List.of();

        int left = (screen.width - SCREEN_WIDTH) / 2;
        int top = (screen.height - SCREEN_HEIGHT) / 2;
        int rows = Math.min(screen.getMenu().getOffers().size(), TradeReroll.VISIBLE_OFFERS);
        return List.of(new Rect2i(left - 21, top + 18, 21, rows * 20));
    }
}