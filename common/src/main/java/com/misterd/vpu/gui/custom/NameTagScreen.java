package com.misterd.vpu.gui.custom;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.network.NameTagNamePacket;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class NameTagScreen extends Screen {

    private static final ResourceLocation TEXTURE = Vanillaplusutils.id("textures/gui/name_tag_gui.png");
    private static final int IMAGE_WIDTH = 176;
    private static final int IMAGE_HEIGHT = 72;

    private String name;
    private int leftPos;
    private int topPos;

    public NameTagScreen(ItemStack stack) {
        super(Component.translatable("screen.vpu.name_tag"));
        Component existingName = stack.get(DataComponents.CUSTOM_NAME);
        this.name = existingName == null ? "" : existingName.getString();
    }

    @Override
    protected void init() {
        leftPos = (width - IMAGE_WIDTH) / 2;
        topPos = (height - IMAGE_HEIGHT) / 2;

        EditBox nameField = new EditBox(font, leftPos + 10, topPos + 23, 158, 14, Component.translatable("screen.vpu.name_tag.field"));
        nameField.setMaxLength(NameTagNamePacket.MAX_LENGTH);
        nameField.setBordered(false);
        nameField.setTextColor(0xE0E0E0);
        nameField.setValue(name);
        nameField.setResponder(value -> name = value);
        addRenderableWidget(nameField);
        setInitialFocus(nameField);

        addRenderableWidget(new NameTagButton(leftPos + 66, topPos + 43, 50, 20,
                Component.translatable("screen.vpu.name_tag.set"), button -> applyAndClose()));
        addRenderableWidget(new NameTagButton(leftPos + 119, topPos + 43, 50, 20,
                Component.translatable("screen.vpu.name_tag.cancel"), button -> onClose()));
    }

    private void applyAndClose() {
        String trimmed = name.trim();
        if (!trimmed.isEmpty()) Balm.networking().sendToServer(new NameTagNamePacket(trimmed));
        onClose();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && getFocused() instanceof EditBox) {
            applyAndClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}