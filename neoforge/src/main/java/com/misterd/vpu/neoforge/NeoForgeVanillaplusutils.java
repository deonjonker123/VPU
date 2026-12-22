package com.misterd.vpu.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import com.misterd.vpu.Vanillaplusutils;

@Mod(Vanillaplusutils.MOD_ID)
public class NeoForgeVanillaplusutils {

    public NeoForgeVanillaplusutils(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        Balm.initializeMod(Vanillaplusutils.MOD_ID, context, Vanillaplusutils::initialize);
    }
}
