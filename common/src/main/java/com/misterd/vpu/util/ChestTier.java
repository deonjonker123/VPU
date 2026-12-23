package com.misterd.vpu.util;

public enum ChestTier {
    IRON("iron", 6),
    EMERALD("emerald", 9),
    DIAMOND("diamond", 12),
    NETHERITE("netherite", 15);

    public static final int COLUMNS = 9;

    private final String name;
    private final int rows;

    ChestTier(String name, int rows) {
        this.name = name;
        this.rows = rows;
    }

    public String getName() {
        return name;
    }

    public int getRows() {
        return rows;
    }

    public int getSlotCount() {
        return rows * COLUMNS;
    }
}