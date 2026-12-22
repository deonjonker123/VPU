package com.misterd.vpu.fabric.client;

import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ClientModInitializer;
import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.client.VanillaplusutilsClient;

public class FabricVanillaplusutilsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Vanillaplusutils.MOD_ID, EmptyLoadContext.INSTANCE, VanillaplusutilsClient::initialize);
    }
}
