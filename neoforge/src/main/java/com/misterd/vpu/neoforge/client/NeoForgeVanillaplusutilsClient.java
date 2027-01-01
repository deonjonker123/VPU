package com.misterd.vpu.neoforge.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.client.VanillaplusutilsClient;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = Vanillaplusutils.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeVanillaplusutilsClient {

    public NeoForgeVanillaplusutilsClient(ModContainer modContainer, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modContainer, modEventBus);
        BalmClient.initializeMod(Vanillaplusutils.MOD_ID, context, VanillaplusutilsClient::initialize);
    }
}
