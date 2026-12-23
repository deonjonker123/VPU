package com.misterd.vpu.villager;

import net.minecraft.world.inventory.DataSlot;

public class RerollableDataSlot extends DataSlot {

    private final RerollableVillager villager;

    public RerollableDataSlot(RerollableVillager villager) {
        this.villager = villager;
    }

    @Override
    public int get() {
        return villager.vpu$canReroll() ? 1 : 0;
    }

    @Override
    public void set(int value) {
    }
}