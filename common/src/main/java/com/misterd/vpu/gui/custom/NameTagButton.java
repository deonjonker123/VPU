package com.misterd.vpu.gui.custom;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public class NameTagButton extends Button {

    private static final WidgetSprites SPRITES = new WidgetSprites(
            Vanillaplusutils.id("name_tag_button"),
            Vanillaplusutils.id("name_tag_button_disabled"),
            Vanillaplusutils.id("name_tag_button_highlighted")
    );

    public NameTagButton(int x, int y, int width, int height, Component label, OnPress onPress) {
        super(x, y, width, height, label, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITES.get(active, isHovered()), getX(), getY(), getWidth(), getHeight());

        Font font = Minecraft.getInstance().font;
        int color = !active ? 0xFFAAAAAA : isHovered() ? 0xFF000000 : 0xFF3F3F3F;
        int offset = active && !isHovered() ? 1 : 0;
        int textX = getX() + (getWidth() - font.width(getMessage())) / 2;
        int textY = getY() + (getHeight() - 9) / 2 + 1 - offset;
        graphics.text(font, getMessage(), textX, textY, color, false);
    }
}
