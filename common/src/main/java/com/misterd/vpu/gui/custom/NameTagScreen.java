package com.misterd.vpu.gui.custom;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.network.NameTagNamePacket;
import net.blay09.mods.balm.Balm;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class NameTagScreen extends Screen {

    private static final Identifier TEXTURE = Vanillaplusutils.id("textures/gui/name_tag_gui.png");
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
        nameField.setTextColor(0xFFE0E0E0);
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
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation() && getFocused() instanceof EditBox) {
            applyAndClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0.0F, 0.0F, IMAGE_WIDTH, IMAGE_HEIGHT, 256, 256);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
