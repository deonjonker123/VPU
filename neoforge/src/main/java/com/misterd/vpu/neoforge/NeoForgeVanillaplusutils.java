package com.misterd.vpu.neoforge;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.VPUFuels;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(Vanillaplusutils.MOD_ID)
public class NeoForgeVanillaplusutils {

    public NeoForgeVanillaplusutils(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        Balm.initializeMod(Vanillaplusutils.MOD_ID, context, Vanillaplusutils::initialize);
        modEventBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(VPUFuels::register));
    }
}