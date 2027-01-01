package com.misterd.vpu.mixin;

import com.misterd.vpu.enchantment.Extraction;
import com.misterd.vpu.enchantment.ExtractionInputSlot;
import com.misterd.vpu.enchantment.ExtractionMenu;
import com.misterd.vpu.enchantment.ExtractionResultSlot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin extends AbstractContainerMenu implements ExtractionMenu {

    @Shadow
    @Final
    private Container resultSlots;

    @Shadow
    @Final
    private Container repairSlots;

    @Shadow
    @Final
    private ContainerLevelAccess access;

    @Unique
    private DataSlot vpu$selection;

    protected GrindstoneMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void vpu$allowExtraction(int containerId, Inventory playerInventory, ContainerLevelAccess access, CallbackInfo ci) {
        vpu$selection = addDataSlot(DataSlot.standalone());
        vpu$replaceSlot(0, new ExtractionInputSlot(slots.get(0)));
        vpu$replaceSlot(1, new ExtractionInputSlot(slots.get(1)));
        vpu$replaceSlot(2, new ExtractionResultSlot(slots.get(2), repairSlots, access, this));
    }

    @Unique
    private void vpu$replaceSlot(int index, Slot slot) {
        slot.index = index;
        slots.set(index, slot);
    }

    @Override
    @Nullable
    public Extraction vpu$getExtraction() {
        return Extraction.find(repairSlots.getItem(0), repairSlots.getItem(1), vpu$selection.get());
    }

    @Inject(method = "slotsChanged", at = @At("TAIL"))
    private void vpu$showExtraction(Container inventory, CallbackInfo ci) {
        Extraction extraction = inventory == repairSlots ? vpu$getExtraction() : null;
        if (extraction == null) return;
        resultSlots.setItem(0, extraction.createBook());
        broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        Extraction extraction = vpu$getExtraction();
        if (id != NEXT_BUTTON_ID || extraction == null) return super.clickMenuButton(player, id);
        vpu$selection.set((vpu$selection.get() + 1) % extraction.choices());
        slotsChanged(repairSlots);
        return true;
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void vpu$quickMoveExtraction(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (index != 2 || vpu$getExtraction() == null) return;

        Slot slot = slots.get(index);
        ItemStack taken = slot.getItem().copy();
        if (!taken.isEmpty() && moveItemStackTo(slot.getItem(), 3, 39, true)) slot.onTake(player, taken);
        cir.setReturnValue(ItemStack.EMPTY);
    }
}