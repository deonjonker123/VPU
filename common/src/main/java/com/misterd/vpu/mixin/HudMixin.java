package com.misterd.vpu.mixin;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Unique
    private static final Identifier VPU$LOCK_SPRITE = Vanillaplusutils.id("trowel_lock");

    @Unique
    private static final int VPU$LOCK_SIZE = 8;

    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    private void vpu$drawTrowelLocks(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack trowel = player.getMainHandItem();
        if (!(trowel.getItem() instanceof BuildersTrowelItem)) return;

        int left = graphics.guiWidth() / 2 - 88;
        int top = graphics.guiHeight() - 19;
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            if (BuildersTrowelItem.isSlotLocked(trowel, slot)) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, VPU$LOCK_SPRITE, left + slot * 20, top, VPU$LOCK_SIZE, VPU$LOCK_SIZE);
            }
        }
    }
}
