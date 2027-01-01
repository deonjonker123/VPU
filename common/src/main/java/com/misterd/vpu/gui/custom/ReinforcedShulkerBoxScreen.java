package com.misterd.vpu.gui.custom;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ReinforcedShulkerBoxScreen extends AbstractContainerScreen<ReinforcedShulkerBoxMenu> {

    private static final ResourceLocation BACKGROUND = Vanillaplusutils.id("textures/gui/reinforced_gui.png");

    private static final int WIDTH = 176;
    private static final int HEIGHT = 225;
    private static final int INVENTORY_LABEL_Y = 130;

    public ReinforcedShulkerBoxScreen(ReinforcedShulkerBoxMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = WIDTH;
        imageHeight = HEIGHT;
        inventoryLabelY = INVENTORY_LABEL_Y;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }
}
