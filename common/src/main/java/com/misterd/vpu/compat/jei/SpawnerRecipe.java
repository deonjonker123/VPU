package com.misterd.vpu.compat.jei;

public enum SpawnerRecipe {
    PICK_UP(0),
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3),
    REDSTONE_CONTROL(0);

    private final int level;

    SpawnerRecipe(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }
}