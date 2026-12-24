package com.misterd.vpu.mixin;

import com.misterd.vpu.client.ButtonHotkey;
import com.misterd.vpu.client.VPUKeyMappings;
import com.misterd.vpu.gui.custom.IconButton;
import com.misterd.vpu.villager.TradeReroll;
import com.misterd.vpu.villager.TradeRerollMenu;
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
    private final List<IconButton> vpu$lockButtons = new ArrayList<>();

    @Unique
    private final ButtonHotkey vpu$rerollKey = new ButtonHotkey(VPUKeyMappings.REROLL_TRADES);

    @Unique
    private IconButton vpu$rerollButton;

    protected MerchantScreenMixin(MerchantMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void vpu$addButtons(CallbackInfo ci) {
        vpu$rerollButton = new IconButton(leftPos + 104, topPos + 19, IconButton.REROLL_U, Component.translatable("screen.vpu.merchant.reroll"),
                button -> vpu$clickMenuButton(TradeReroll.REROLL_BUTTON_ID));
        vpu$rerollButton.setTooltip(Tooltip.create(Component.translatable("screen.vpu.merchant.reroll.tooltip")));
        addRenderableWidget(vpu$rerollButton);

        vpu$lockButtons.clear();
        for (int i = 0; i < TradeReroll.VISIBLE_OFFERS; i++) {
            int row = i;
            Component label = Component.translatable("screen.vpu.merchant.lock");
            IconButton button = new IconButton(leftPos - 19, topPos + 19 + row * 20, IconButton.UNLOCKED_U, label,
                    pressed -> vpu$clickMenuButton(TradeReroll.FIRST_LOCK_BUTTON_ID + row + scrollOff));
            button.setTooltip(Tooltip.create(label));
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
            IconButton button = vpu$lockButtons.get(row);
            int offer = row + scrollOff;
            button.visible = canReroll && offer < Math.min(offers, TradeReroll.MAX_LOCKS);
            button.setIcon(rerollMenu.vpu$isLocked(offer) ? IconButton.LOCKED_U : IconButton.UNLOCKED_U);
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