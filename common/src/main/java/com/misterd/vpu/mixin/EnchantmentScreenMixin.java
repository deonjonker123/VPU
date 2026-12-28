package com.misterd.vpu.mixin;

import com.misterd.vpu.client.ButtonHotkey;
import com.misterd.vpu.client.VPUKeyMappings;
import com.misterd.vpu.enchantment.CatalystMenu;
import com.misterd.vpu.enchantment.Catalysts;
import com.misterd.vpu.enchantment.TableReroll;
import com.misterd.vpu.gui.custom.IconButton;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {

    @Shadow
    @Final
    private static ResourceLocation ENCHANTING_TABLE_LOCATION;

    @Unique
    private final ButtonHotkey vpu$rerollKey = new ButtonHotkey(VPUKeyMappings.REROLL_ENCHANTMENTS);

    @Unique
    private IconButton vpu$rerollButton;

    protected EnchantmentScreenMixin(EnchantmentMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Unique
    @Nullable
    private Slot vpu$catalystSlot() {
        return ((CatalystMenu) menu).vpu$getCatalystSlot();
    }

    @Unique
    private boolean vpu$isEnabled() {
        return vpu$catalystSlot() != null;
    }

    @Unique
    private boolean vpu$isCatalystActive() {
        return vpu$isEnabled()
                && Catalysts.getActive(minecraft.level.registryAccess(), menu.getSlot(0).getItem(), vpu$catalystSlot().getItem()).isPresent();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void vpu$addRerollButton(CallbackInfo ci) {
        Component label = Component.translatable("screen.vpu.enchanting.reroll");
        Component cost = Component.translatable("screen.vpu.enchanting.reroll.cost", TableReroll.LAPIS_COST, TableReroll.XP_COST).withStyle(ChatFormatting.GRAY);
        vpu$rerollButton = new IconButton(leftPos + 41, topPos + 34, IconButton.REROLL_U, label,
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

    @Inject(method = "renderBg", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/EnchantmentScreen;renderBook(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void vpu$drawSlots(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        if (!vpu$isEnabled()) return;

        graphics.blit(ENCHANTING_TABLE_LOCATION, leftPos + 14, topPos + 46, 14, 65, 38, 18);
        for (int x = 5; x <= 41; x += 18) {
            graphics.blit(ENCHANTING_TABLE_LOCATION, leftPos + x, topPos + 53, 14, 46, 18, 18);
        }
    }

    @ModifyArg(method = "renderBg", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/EnchantmentScreen;renderBook(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private int vpu$moveBook(int x) {
        return vpu$isEnabled() ? x - 10 : x;
    }

    @Redirect(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/EnchantmentMenu;getGoldCount()I"))
    private int vpu$disableUnaffordableOptions(EnchantmentMenu enchantmentMenu) {
        int lapis = enchantmentMenu.getGoldCount();
        return vpu$isCatalystActive() ? Math.min(lapis, Catalysts.getAffordableOptions(vpu$catalystSlot().getItem().getCount())) : lapis;
    }

    @ModifyArg(method = "render", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderComponentTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V"))
    private List<Component> vpu$showCatalystCost(Font font, List<Component> lines, int mouseX, int mouseY) {
        int option = (mouseY - topPos - 14) / 19;
        if (option < 0 || option > 2 || minecraft.player.hasInfiniteMaterials() || !vpu$isCatalystActive()) return lines;

        ItemStack catalyst = vpu$catalystSlot().getItem();
        int cost = Catalysts.getCost(option);
        List<Component> result = new ArrayList<>(lines);
        result.add(Component.translatable("screen.vpu.enchanting.catalyst_cost", cost, catalyst.getHoverName())
                .withStyle(catalyst.getCount() >= cost ? ChatFormatting.GRAY : ChatFormatting.RED));
        return result;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void vpu$showCatalystList(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!vpu$isEnabled() || hoveredSlot != vpu$catalystSlot() || hoveredSlot.hasItem() || !menu.getCarried().isEmpty()) return;
        graphics.renderComponentTooltip(font, Catalysts.getSlotTooltip(minecraft.level.registryAccess(), menu.getSlot(0).getItem()), mouseX, mouseY);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        ItemStack item = menu.getSlot(0).getItem();
        if (!vpu$isEnabled() || hoveredSlot != vpu$catalystSlot() || item.isEmpty() || vpu$isCatalystActive()) return lines;

        List<Component> result = new ArrayList<>(lines);
        result.add(Component.translatable(item.is(Items.BOOK) ? "tooltip.vpu.catalyst.book" : "tooltip.vpu.catalyst.wrong_item")
                .withStyle(ChatFormatting.RED));
        return result;
    }
}