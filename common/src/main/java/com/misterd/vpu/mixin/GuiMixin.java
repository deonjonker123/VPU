package com.misterd.vpu.mixin;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Unique
    private static final ResourceLocation VPU$LOCK_SPRITE = Vanillaplusutils.id("trowel_lock");

    @Unique
    private static final int VPU$LOCK_SIZE = 8;

    @Inject(method = "renderItemHotbar", at = @At("TAIL"))
    private void vpu$drawTrowelLocks(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack trowel = player.getMainHandItem();
        if (!(trowel.getItem() instanceof BuildersTrowelItem)) return;

        int left = graphics.guiWidth() / 2 - 88;
        int top = graphics.guiHeight() - 19;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            if (BuildersTrowelItem.isSlotLocked(trowel, slot)) {
                graphics.blitSprite(VPU$LOCK_SPRITE, left + slot * 20, top, VPU$LOCK_SIZE, VPU$LOCK_SIZE);
            }
        }
        graphics.pose().popPose();
    }
}