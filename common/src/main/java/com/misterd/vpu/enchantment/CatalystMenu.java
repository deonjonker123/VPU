package com.misterd.vpu.enchantment;

import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

public interface CatalystMenu {
    @Nullable
    Slot vpu$getCatalystSlot();
}