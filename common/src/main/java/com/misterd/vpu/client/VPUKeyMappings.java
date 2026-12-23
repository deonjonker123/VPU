package com.misterd.vpu.client;

import com.misterd.vpu.Vanillaplusutils;
import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.kuma.api.InputBinding;
import net.blay09.mods.kuma.api.KeyConflictContext;
import net.blay09.mods.kuma.api.Kuma;
import net.blay09.mods.kuma.api.ManagedKeyMapping;

public class VPUKeyMappings {

    public static ManagedKeyMapping REROLL_TRADES;
    public static ManagedKeyMapping REROLL_ENCHANTMENTS;

    private static ManagedKeyMapping registerScreenKey(String name, int key) {
        return Kuma.createKeyMapping(Vanillaplusutils.id(name))
                .withContext(KeyConflictContext.SCREEN)
                .withDefault(InputBinding.key(key))
                .build();
    }

    public static void register() {
        REROLL_TRADES = registerScreenKey("reroll_trades", InputConstants.KEY_G);
        REROLL_ENCHANTMENTS = registerScreenKey("reroll_enchantments", InputConstants.KEY_H);
    }
}