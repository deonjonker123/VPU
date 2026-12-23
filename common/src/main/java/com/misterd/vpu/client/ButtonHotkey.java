package com.misterd.vpu.client;

import net.blay09.mods.kuma.api.ManagedKeyMapping;
import net.minecraft.client.gui.components.Button;

public class ButtonHotkey {

    private final ManagedKeyMapping keyMapping;
    private boolean held;

    public ButtonHotkey(ManagedKeyMapping keyMapping) {
        this.keyMapping = keyMapping;
    }

    public boolean press(Button button, int keyCode, int scanCode, int modifiers) {
        if (!keyMapping.isActiveAndMatchesKey(keyCode, scanCode, modifiers)) return false;
        if (!held && button.visible && button.active) button.onPress();
        held = true;
        return true;
    }

    public void release(int keyCode, int scanCode, int modifiers) {
        if (keyMapping.matchesKey(keyCode, scanCode, modifiers)) held = false;
    }
}