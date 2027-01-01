package com.misterd.vpu.mixin;

import com.misterd.vpu.enchantment.Extraction;
import com.misterd.vpu.enchantment.ExtractionMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.GrindstoneMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GrindstoneScreen.class)
public abstract class GrindstoneScreenMixin extends AbstractContainerScreen<GrindstoneMenu> {

    @Unique
    private Button vpu$nextButton;

    protected GrindstoneScreenMixin(GrindstoneMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        vpu$nextButton = addRenderableWidget(Button.builder(Component.translatable("screen.vpu.grindstone.next"),
                        button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ExtractionMenu.NEXT_BUTTON_ID))
                .bounds(leftPos + 113, topPos + 16, 50, 14)
                .tooltip(Tooltip.create(Component.translatable("screen.vpu.grindstone.next.tooltip")))
                .build());
        vpu$updateNextButton();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        vpu$updateNextButton();
    }

    @Unique
    private void vpu$updateNextButton() {
        Extraction extraction = ((ExtractionMenu) menu).vpu$getExtraction();
        vpu$nextButton.visible = extraction != null && extraction.choices() > 1;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        Extraction extraction = ((ExtractionMenu) menu).vpu$getExtraction();
        if (extraction == null) return;

        Component cost = Component.translatable("container.repair.cost", extraction.getCost());
        int x = imageWidth - 10 - font.width(cost);
        graphics.fill(x - 2, 58, imageWidth - 8, 70, 0x4F000000);
        graphics.text(font, cost, x, 60, extraction.canAfford(minecraft.player) ? 0xFF80FF20 : 0xFFFF6060);
    }
}
