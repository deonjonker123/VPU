package com.misterd.vpu.client;

import net.blay09.mods.kuma.api.ManagedKeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.KeyEvent;

public class ButtonHotkey {

    private final ManagedKeyMapping keyMapping;
    private boolean held;

    public ButtonHotkey(ManagedKeyMapping keyMapping) {
        this.keyMapping = keyMapping;
    }

    public boolean press(Button button, KeyEvent event) {
        if (!keyMapping.isActiveAndMatchesKey(event)) return false;
        if (!held && button.visible && button.active) button.onPress(event);
        held = true;
        return true;
    }

    public void release(KeyEvent event) {
        if (keyMapping.matchesKey(event.key(), event.scancode(), event.modifiers())) held = false;
    }
}
