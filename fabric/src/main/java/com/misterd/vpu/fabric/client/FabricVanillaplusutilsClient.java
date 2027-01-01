package com.misterd.vpu.fabric.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.client.VanillaplusutilsClient;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ClientModInitializer;

public class FabricVanillaplusutilsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Vanillaplusutils.MOD_ID, FabricLoadContext.INSTANCE, VanillaplusutilsClient::initialize);
    }
}
