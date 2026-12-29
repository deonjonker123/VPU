package com.misterd.vpu.fabric.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUShulkerBlocks;
import com.misterd.vpu.blockentity.client.ReinforcedItemRenderer;
import com.misterd.vpu.client.BackportSpearRenderer;
import com.misterd.vpu.client.VanillaplusutilsClient;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.api.client.BalmClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;

public class FabricVanillaplusutilsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Vanillaplusutils.MOD_ID, EmptyLoadContext.INSTANCE, VanillaplusutilsClient::initialize);
        BuiltinItemRendererRegistry.INSTANCE.register(VPUBlocks.REINFORCED_CHEST.asItem(), ReinforcedItemRenderer::render);
        VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().forEach(box ->
                BuiltinItemRendererRegistry.INSTANCE.register(box.asItem(), ReinforcedItemRenderer::render));
        BackportSpearRenderer.register();
    }
}