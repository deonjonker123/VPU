package com.misterd.vpu.gui.custom;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ReinforcedShulkerBoxScreen extends AbstractContainerScreen<ReinforcedShulkerBoxMenu> {

    private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

    private static final int WIDTH = 176;
    private static final int STORAGE_HEIGHT = 125;
    private static final int INVENTORY_HEIGHT = 96;
    private static final int INVENTORY_V = 126;
    private static final int HEIGHT = 222;
    private static final int INVENTORY_LABEL_Y = 128;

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
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, STORAGE_HEIGHT);
        graphics.blit(BACKGROUND, leftPos, topPos + STORAGE_HEIGHT, 0, INVENTORY_V, imageWidth, INVENTORY_HEIGHT);
    }
}
