package com.misterd.vpu.mixin;

import com.misterd.vpu.client.ButtonHotkey;
import com.misterd.vpu.client.VPUKeyMappings;
import com.misterd.vpu.enchantment.TableReroll;
import com.misterd.vpu.gui.custom.IconButton;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {

    @Unique
    private final ButtonHotkey vpu$rerollKey = new ButtonHotkey(VPUKeyMappings.REROLL_ENCHANTMENTS);

    @Unique
    private IconButton vpu$rerollButton;

    protected EnchantmentScreenMixin(EnchantmentMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Unique
    private boolean vpu$isEnabled() {
        return VPUFeatures.config().enchanting;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void vpu$addRerollButton(CallbackInfo ci) {
        Component label = Component.translatable("screen.vpu.enchanting.reroll");
        Component cost = Component.translatable("screen.vpu.enchanting.reroll.cost", TableReroll.LAPIS_COST, TableReroll.XP_COST).withStyle(ChatFormatting.GRAY);
        vpu$rerollButton = new IconButton(leftPos + 41, topPos + 26, IconButton.REROLL_U, label,
                button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, TableReroll.BUTTON_ID));
        vpu$rerollButton.setTooltip(Tooltip.create(Component.empty().append(label).append("\n").append(cost)));
        vpu$rerollButton.visible = vpu$isEnabled();
        vpu$rerollButton.active = TableReroll.canReroll(menu, minecraft.player);
        addRenderableWidget(vpu$rerollButton);
    }

    @Inject(method = "containerTick", at = @At("TAIL"))
    private void vpu$updateRerollButton(CallbackInfo ci) {
        vpu$rerollButton.active = TableReroll.canReroll(menu, minecraft.player);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return vpu$isEnabled() && vpu$rerollKey.press(vpu$rerollButton, keyCode, scanCode, modifiers)
                || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        vpu$rerollKey.release(keyCode, scanCode, modifiers);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @ModifyArg(method = "renderBg", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/EnchantmentScreen;renderBook(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private int vpu$moveBook(int x) {
        return vpu$isEnabled() ? x - 10 : x;
    }
}
