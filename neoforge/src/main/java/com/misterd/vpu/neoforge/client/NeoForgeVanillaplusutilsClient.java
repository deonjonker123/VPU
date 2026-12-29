package com.misterd.vpu.neoforge.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUShulkerBlocks;
import com.misterd.vpu.client.BackportSpearRenderer;
import com.misterd.vpu.client.VanillaplusutilsClient;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@Mod(value = Vanillaplusutils.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeVanillaplusutilsClient {

    public NeoForgeVanillaplusutilsClient(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        BalmClient.initializeMod(Vanillaplusutils.MOD_ID, context, VanillaplusutilsClient::initialize);
        modEventBus.addListener(RegisterClientExtensionsEvent.class, NeoForgeVanillaplusutilsClient::registerItemExtensions);
        modEventBus.addListener(ModelEvent.RegisterAdditional.class, event -> BackportSpearRenderer.register());
    }

    private static void registerItemExtensions(RegisterClientExtensionsEvent event) {
        ReinforcedItemExtensions extensions = new ReinforcedItemExtensions();
        event.registerItem(extensions, VPUBlocks.REINFORCED_CHEST.asItem());
        VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().forEach(box -> event.registerItem(extensions, box.asItem()));
    }
}