package com.misterd.vpu.gui.custom;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class TieredChestScreen extends AbstractContainerScreen<TieredChestMenu> {

    private static final ResourceLocation BACKGROUND = Vanillaplusutils.id("textures/gui/chest_gui.png");
    private static final ResourceLocation BACKGROUND_SCROLL = Vanillaplusutils.id("textures/gui/chest_gui_scroll.png");
    private static final ResourceLocation WIDGETS = Vanillaplusutils.id("textures/gui/widgets.png");

    private static final int SLOT_SIZE = TieredChestMenu.SLOT_SIZE;
    private static final int WIDTH = 176;
    private static final int WIDTH_SCROLL = 186;
    private static final int BASE_HEIGHT = 124;

    private static final int MIDDLE_V = 19;
    private static final int MIDDLE_HEIGHT = 130;
    private static final int BOTTOM_V = 149;
    private static final int BOTTOM_HEIGHT = 107;
    private static final int INVENTORY_V = 173;
    private static final int INVENTORY_LABEL_OFFSET = 11;

    private static final int ROW_X = 7;
    private static final int ROW_Y = 18;
    private static final int ROW_WIDTH = 162;

    private static final int TRACK_X = 173;
    private static final int TRACK_WIDTH = 6;
    private static final int HANDLE_X = 174;
    private static final int HANDLE_Y = 19;
    private static final int HANDLE_U = 162;
    private static final int HANDLE_V = 0;
    private static final int HANDLE_WIDTH = 4;
    private static final int HANDLE_HEIGHT = 8;

    private int visibleRows;
    private boolean scrollable;
    private boolean dragging;

    public TieredChestScreen(TieredChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        visibleRows = Mth.clamp((height - BASE_HEIGHT) / SLOT_SIZE, 1, menu.getRowCount());
        scrollable = visibleRows < menu.getRowCount();
        imageWidth = scrollable ? WIDTH_SCROLL : WIDTH;
        imageHeight = BASE_HEIGHT + visibleRows * SLOT_SIZE;

        int inventoryY = bottomY() + INVENTORY_V - BOTTOM_V;
        inventoryLabelY = inventoryY - INVENTORY_LABEL_OFFSET;
        menu.setLayout(visibleRows, inventoryY);
        super.init();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ResourceLocation background = scrollable ? BACKGROUND_SCROLL : BACKGROUND;
        int bottomY = bottomY();

        graphics.blit(background, leftPos, topPos, 0, 0, imageWidth, MIDDLE_V);
        for (int y = MIDDLE_V; y < bottomY; y += MIDDLE_HEIGHT) {
            graphics.blit(background, leftPos, topPos + y, 0, MIDDLE_V, imageWidth, Math.min(MIDDLE_HEIGHT, bottomY - y));
        }
        graphics.blit(background, leftPos, topPos + bottomY, 0, BOTTOM_V, imageWidth, BOTTOM_HEIGHT);

        for (int row = 0; row < visibleRows; row++) {
            graphics.blit(WIDGETS, leftPos + ROW_X, topPos + ROW_Y + row * SLOT_SIZE, 0, 0, ROW_WIDTH, SLOT_SIZE);
        }
        if (scrollable) {
            graphics.blit(WIDGETS, leftPos + HANDLE_X, topPos + handleY(), HANDLE_U, HANDLE_V, HANDLE_WIDTH, HANDLE_HEIGHT);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollable && scrollY != 0 && !hasShiftDown()) {
            menu.setScrollRow(menu.getScrollRow() - (int) Math.signum(scrollY));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (scrollable && button == 0 && isOverTrack(mouseX, mouseY)) {
            dragging = true;
            scrollToMouse(mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            scrollToMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging && button == 0) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private int bottomY() {
        return ROW_Y + visibleRows * SLOT_SIZE - 1;
    }

    private int handleTravel() {
        return bottomY() - HANDLE_HEIGHT - HANDLE_Y;
    }

    private int handleY() {
        int hiddenRows = menu.getHiddenRows();
        return hiddenRows == 0 ? HANDLE_Y : HANDLE_Y + menu.getScrollRow() * handleTravel() / hiddenRows;
    }

    private boolean isOverTrack(double mouseX, double mouseY) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        return x >= TRACK_X && x < TRACK_X + TRACK_WIDTH && y >= ROW_Y && y <= bottomY();
    }

    private void scrollToMouse(double mouseY) {
        double start = topPos + HANDLE_Y + HANDLE_HEIGHT / 2.0;
        double progress = Mth.clamp((mouseY - start) / handleTravel(), 0.0, 1.0);
        menu.setScrollRow((int) Math.round(progress * menu.getHiddenRows()));
    }
}