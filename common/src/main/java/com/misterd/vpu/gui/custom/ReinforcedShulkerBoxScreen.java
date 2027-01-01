package com.misterd.vpu.gui.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ReinforcedShulkerBoxScreen extends AbstractContainerScreen<ReinforcedShulkerBoxMenu> {

    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    private static final int WIDTH = 176;
    private static final int STORAGE_HEIGHT = 125;
    private static final int INVENTORY_HEIGHT = 96;
    private static final int INVENTORY_V = 126;
    private static final int HEIGHT = 222;
    private static final int INVENTORY_LABEL_Y = 128;

    public ReinforcedShulkerBoxScreen(ReinforcedShulkerBoxMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, WIDTH, HEIGHT);
        inventoryLabelY = INVENTORY_LABEL_Y;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0.0F, 0.0F, imageWidth, STORAGE_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos + STORAGE_HEIGHT, 0.0F, INVENTORY_V, imageWidth, INVENTORY_HEIGHT, 256, 256);
    }
}
