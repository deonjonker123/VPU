package com.misterd.vpu.gui.custom;

import com.misterd.vpu.Vanillaplusutils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class IconButton extends Button {
    public static final int SIZE = 18;
    public static final int UNLOCKED_U = 0;
    public static final int LOCKED_U = 18;
    public static final int REROLL_U = 36;

    private static final ResourceLocation WIDGETS = Vanillaplusutils.id("textures/gui/widgets.png");
    private static final int ICON_V = 18;
    private static final float HOVER_BRIGHTNESS = 1.25F;
    private static final float DISABLED_BRIGHTNESS = 0.5F;

    private int iconU;

    public IconButton(int x, int y, int iconU, Component label, OnPress onPress) {
        super(x, y, SIZE, SIZE, label, onPress, DEFAULT_NARRATION);
        this.iconU = iconU;
    }

    public void setIcon(int iconU) {
        this.iconU = iconU;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float brightness = !active ? DISABLED_BRIGHTNESS : isHovered() ? HOVER_BRIGHTNESS : 1.0F;
        RenderSystem.enableBlend();
        graphics.setColor(brightness, brightness, brightness, 1.0F);
        graphics.blit(WIDGETS, getX(), getY(), iconU, ICON_V, SIZE, SIZE);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}