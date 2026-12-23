package com.misterd.vpu.mixin;

import com.misterd.vpu.client.ButtonHotkey;
import com.misterd.vpu.client.VPUKeyMappings;
import com.misterd.vpu.villager.TradeReroll;
import com.misterd.vpu.villager.TradeRerollMenu;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {

    @Shadow
    int scrollOff;

    @Unique
    private final List<LockIconButton> vpu$lockButtons = new ArrayList<>();

    @Unique
    private final ButtonHotkey vpu$rerollKey = new ButtonHotkey(VPUKeyMappings.REROLL_TRADES);

    @Unique
    private Button vpu$rerollButton;

    protected MerchantScreenMixin(MerchantMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void vpu$addButtons(CallbackInfo ci) {
        vpu$rerollButton = addRenderableWidget(Button.builder(Component.translatable("screen.vpu.merchant.reroll"),
                        button -> vpu$clickMenuButton(TradeReroll.REROLL_BUTTON_ID))
                .bounds(leftPos + 136, topPos + 57, 44, 12)
                .tooltip(Tooltip.create(Component.translatable("screen.vpu.merchant.reroll.tooltip")))
                .build());

        vpu$lockButtons.clear();
        for (int i = 0; i < TradeReroll.VISIBLE_OFFERS; i++) {
            int row = i;
            LockIconButton button = new LockIconButton(leftPos - 21, topPos + 18 + row * 20,
                    pressed -> vpu$clickMenuButton(TradeReroll.FIRST_LOCK_BUTTON_ID + row + scrollOff));
            button.setTooltip(Tooltip.create(Component.translatable("screen.vpu.merchant.lock")));
            vpu$lockButtons.add(addRenderableWidget(button));
        }
        vpu$updateButtons();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        vpu$updateButtons();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return vpu$rerollKey.press(vpu$rerollButton, keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        vpu$rerollKey.release(keyCode, scanCode, modifiers);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Unique
    private void vpu$clickMenuButton(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Unique
    private void vpu$updateButtons() {
        TradeRerollMenu rerollMenu = (TradeRerollMenu) menu;
        boolean canReroll = rerollMenu.vpu$canReroll();
        int offers = menu.getOffers().size();

        for (int row = 0; row < vpu$lockButtons.size(); row++) {
            LockIconButton button = vpu$lockButtons.get(row);
            int offer = row + scrollOff;
            button.visible = canReroll && offer < Math.min(offers, TradeReroll.MAX_LOCKS);
            button.setLocked(rerollMenu.vpu$isLocked(offer));
        }

        boolean hasUnlockedOffer = false;
        for (int offer = 0; offer < offers; offer++) {
            if (!rerollMenu.vpu$isLocked(offer)) hasUnlockedOffer = true;
        }
        vpu$rerollButton.visible = canReroll;
        vpu$rerollButton.active = hasUnlockedOffer;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton)
                && vpu$lockButtons.stream().noneMatch(button -> button.isMouseOver(mouseX, mouseY));
    }
}