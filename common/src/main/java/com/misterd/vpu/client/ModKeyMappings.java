package com.misterd.vpu.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.kuma.api.InputBinding;
import net.blay09.mods.kuma.api.Kuma;
import net.blay09.mods.kuma.api.ManagedKeyMapping;
import com.misterd.vpu.Vanillaplusutils;

import static com.misterd.vpu.Vanillaplusutils.id;

public class ModKeyMappings {

    public static ManagedKeyMapping yourKey;

    public static void initialize() {
        yourKey = Kuma.createKeyMapping(id("your_key"))
                .withDefault(InputBinding.key(InputConstants.KEY_B))
                .handleScreenInput(event -> {
                    Vanillaplusutils.logger.info("B was pressed - " + Vanillaplusutils.MOD_ID);
                    return true;
                })
                .build();
    }
}
