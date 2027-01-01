package com.misterd.vpu.mixin;

import com.misterd.vpu.client.ButtonHotkey;
import com.misterd.vpu.client.VPUKeyMappings;
import com.misterd.vpu.gui.custom.IconButton;
import com.misterd.vpu.villager.TradeReroll;
import com.misterd.vpu.villager.TradeRerollMenu;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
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

    @Unique
    private static final int VPU$ROW_HEIGHT = 20;

    @Unique
    private static final int VPU$TRADES_HEIGHT = 139;

    @Shadow
    @Nullable
    private ScrollableLayout tradeArea;

    @Unique
    private final List<IconButton> vpu$lockButtons = new ArrayList<>();

    @Unique
    private final ButtonHotkey vpu$rerollKey = new ButtonHotkey(VPUKeyMappings.REROLL_TRADES);

    @Unique
    private IconButton vpu$rerollButton;

    protected MerchantScreenMixin(MerchantMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        vpu$rerollButton = new IconButton(0, 0, IconButton.REROLL_U, Component.translatable("screen.vpu.merchant.reroll"),
                button -> vpu$clickMenuButton(TradeReroll.REROLL_BUTTON_ID));
        vpu$rerollButton.setTooltip(Tooltip.create(Component.translatable("screen.vpu.merchant.reroll.tooltip")));
        addRenderableWidget(vpu$rerollButton);

        vpu$lockButtons.clear();
        for (int i = 0; i < TradeReroll.MAX_LOCKS; i++) {
            int offer = i;
            Component label = Component.translatable("screen.vpu.merchant.lock");
            IconButton button = new IconButton(0, 0, IconButton.UNLOCKED_U, label,
                    pressed -> vpu$clickMenuButton(TradeReroll.FIRST_LOCK_BUTTON_ID + offer));
            button.setTooltip(Tooltip.create(label));
            vpu$lockButtons.add(addRenderableWidget(button));
        }
        vpu$updateButtons();
    }

    @Inject(method = "extractContents", at = @At("HEAD"))
    private void vpu$followScrolling(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        vpu$updateButtons();
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void vpu$pressRerollKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (vpu$rerollKey.press(vpu$rerollButton, event)) cir.setReturnValue(true);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        vpu$rerollKey.release(event);
        return super.keyReleased(event);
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

        int top = topPos + 18;
        int scroll = tradeArea == null ? 0 : (int) tradeArea.getScrollAmount();

        for (int offer = 0; offer < vpu$lockButtons.size(); offer++) {
            IconButton button = vpu$lockButtons.get(offer);
            int y = top + 1 + offer * VPU$ROW_HEIGHT - scroll;
            button.setPosition(leftPos - 19, y);
            button.setVisible(canReroll && offer < offers && y >= top && y + IconButton.SIZE <= top + VPU$TRADES_HEIGHT);
            button.setIcon(rerollMenu.vpu$isLocked(offer) ? IconButton.LOCKED_U : IconButton.UNLOCKED_U);
        }

        boolean hasUnlockedOffer = false;
        for (int offer = 0; offer < offers; offer++) {
            if (!rerollMenu.vpu$isLocked(offer)) hasUnlockedOffer = true;
        }
        vpu$rerollButton.setPosition(leftPos + 104, topPos + 19);
        vpu$rerollButton.setVisible(canReroll);
        vpu$rerollButton.active = hasUnlockedOffer;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY) {
        return super.hasClickedOutside(mouseX, mouseY)
                && vpu$lockButtons.stream().noneMatch(button -> button.isMouseOver(mouseX, mouseY));
    }
}
