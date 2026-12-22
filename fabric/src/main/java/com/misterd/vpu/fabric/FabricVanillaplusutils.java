package com.misterd.vpu.fabric;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.VPUFuels;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;

public class FabricVanillaplusutils implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(Vanillaplusutils.MOD_ID, EmptyLoadContext.INSTANCE, Vanillaplusutils::initialize);
        VPUFuels.register();
    }
}