package com.misterd.vpu.enchantment;

import net.minecraft.world.SimpleContainer;

public class CatalystContainer extends SimpleContainer {

    private final Runnable onChanged;

    public CatalystContainer(Runnable onChanged) {
        super(1);
        this.onChanged = onChanged;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        onChanged.run();
    }
}