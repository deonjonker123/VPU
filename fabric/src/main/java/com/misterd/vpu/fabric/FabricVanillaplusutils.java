package com.misterd.vpu.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import com.misterd.vpu.Vanillaplusutils;

public class FabricVanillaplusutils implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(Vanillaplusutils.MOD_ID, EmptyLoadContext.INSTANCE, Vanillaplusutils::initialize);
    }
}
