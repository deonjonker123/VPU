package com.misterd.vpu.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.client.VanillaplusutilsClient;

@Mod(Vanillaplusutils.MOD_ID)
public class ForgeVanillaplusutils {

    public ForgeVanillaplusutils(FMLJavaModLoadingContext context) {
        final var loadContext = new ForgeLoadContext(context.getModEventBus());
        Balm.initializeMod(Vanillaplusutils.MOD_ID, loadContext, Vanillaplusutils::initialize);
        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(Vanillaplusutils.MOD_ID, loadContext, VanillaplusutilsClient::initialize);
        }
    }

}
