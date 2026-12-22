package com.misterd.vpu.util;

import net.minecraft.util.StringRepresentable;

public enum SconceMount implements StringRepresentable {
    BLOCK("block"),
    WALL("wall"),
    FENCE("fence");

    private final String name;

    SconceMount(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}