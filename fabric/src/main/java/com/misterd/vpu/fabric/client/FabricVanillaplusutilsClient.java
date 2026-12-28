package com.misterd.vpu.fabric.client;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.blockentity.client.TieredChestItemRenderer;
import com.misterd.vpu.client.BackportSpearRenderer;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ClientModInitializer;
import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.client.VanillaplusutilsClient;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;

public class FabricVanillaplusutilsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Vanillaplusutils.MOD_ID, EmptyLoadContext.INSTANCE, VanillaplusutilsClient::initialize);
        VPUBlocks.CHESTS.values().forEach(chest -> BuiltinItemRendererRegistry.INSTANCE.register(chest.asItem(), TieredChestItemRenderer::render));
        BackportSpearRenderer.register();
    }
}
