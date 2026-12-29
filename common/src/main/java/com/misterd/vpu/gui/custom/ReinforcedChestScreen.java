package com.misterd.vpu.gui.custom;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ReinforcedChestScreen extends AbstractContainerScreen<ReinforcedChestMenu> {

    private static final ResourceLocation BACKGROUND = Vanillaplusutils.id("textures/gui/reinforced_gui.png");
    private static final ResourceLocation DOUBLE_BACKGROUND = Vanillaplusutils.id("textures/gui/double_reinforced_gui.png");

    private static final int WIDTH = 176;
    private static final int HEIGHT = 225;
    private static final int DOUBLE_WIDTH = 248;
    private static final int DOUBLE_HEIGHT = 250;
    private static final int INVENTORY_LABEL_Y = 130;
    private static final int LABEL_COLOR = 0x404040;

    public ReinforcedChestScreen(ReinforcedChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = menu.isDouble() ? DOUBLE_WIDTH : WIDTH;
        imageHeight = menu.isDouble() ? DOUBLE_HEIGHT : HEIGHT;
        inventoryLabelY = INVENTORY_LABEL_Y;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ResourceLocation background = menu.isDouble() ? DOUBLE_BACKGROUND : BACKGROUND;
        graphics.blit(background, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        if (!menu.isDouble()) graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
    }
}