package com.misterd.vpu.mixin;

import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends AbstractContainerScreen<AnvilMenu> {

    protected AnvilScreenMixin(AnvilMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @ModifyConstant(method = "extractLabels", constant = @Constant(intValue = 40))
    private int vpu$hideTooExpensive(int cap) {
        return !VPUFeatures.config().enchanting || menu.getSlot(0).getItem().getCount() > 1 ? cap : Integer.MAX_VALUE;
    }
}
