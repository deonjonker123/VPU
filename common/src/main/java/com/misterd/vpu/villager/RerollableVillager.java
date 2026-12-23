package com.misterd.vpu.villager;

public interface RerollableVillager {
    boolean vpu$canReroll();

    void vpu$rerollTrades(int locks);
}