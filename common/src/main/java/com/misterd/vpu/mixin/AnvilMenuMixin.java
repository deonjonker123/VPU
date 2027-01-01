package com.misterd.vpu.mixin;

import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends AbstractContainerMenu {

    @Shadow
    @Final
    private DataSlot cost;

    protected AnvilMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @ModifyConstant(method = {"createResult", "createResultInternal"}, constant = @Constant(intValue = 40, ordinal = 2))
    private int vpu$removeCostCap(int cap) {
        return !VPUFeatures.config().enchanting || getSlot(0).getItem().getCount() > 1 ? cap : Integer.MAX_VALUE;
    }

    @Inject(method = {"createResult", "createResultInternal"}, at = @At("TAIL"))
    private void vpu$cheapRename(CallbackInfo ci) {
        if (!VPUFeatures.config().enchanting || getSlot(1).hasItem() || !getSlot(2).hasItem()) return;
        cost.set(1);
    }
}