package com.misterd.vpu.gui.custom;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class IconButton extends Button {
    public static final int SIZE = 18;
    public static final int UNLOCKED_U = 0;
    public static final int LOCKED_U = 18;
    public static final int REROLL_U = 36;

    private static final Identifier WIDGETS = Vanillaplusutils.id("textures/gui/widgets.png");
    private static final int ICON_V = 18;
    private static final int HOVERED_ICON_V = 36;
    private static final int ENABLED_COLOR = 0xFFFFFFFF;
    private static final int DISABLED_COLOR = 0xFF808080;

    private int iconU;

    public IconButton(int x, int y, int iconU, Component label, OnPress onPress) {
        super(x, y, SIZE, SIZE, label, onPress, DEFAULT_NARRATION);
        this.iconU = iconU;
    }

    public void setIcon(int iconU) {
        this.iconU = iconU;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int iconV = active && isHovered() ? HOVERED_ICON_V : ICON_V;
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, getX(), getY(), iconU, iconV, SIZE, SIZE, 256, 256, active ? ENABLED_COLOR : DISABLED_COLOR);
    }
}
