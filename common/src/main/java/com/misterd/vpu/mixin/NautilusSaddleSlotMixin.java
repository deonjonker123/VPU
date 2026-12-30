package com.misterd.vpu.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.blackgear.vanillabackport.common.level.inventory.NautilusInventoryMenu$1")
public abstract class NautilusSaddleSlotMixin extends Slot {

    protected NautilusSaddleSlotMixin(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}