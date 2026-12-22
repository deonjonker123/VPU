package com.misterd.vpu;

import net.blay09.mods.balm.api.Balm;
import net.minecraft.resources.ResourceLocation;
import net.blay09.mods.balm.core.BalmRegistrars;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.misterd.vpu.block.ModBlocks;
import com.misterd.vpu.item.ModItems;

public class Vanillaplusutils {

    public static final Logger logger = LoggerFactory.getLogger(Vanillaplusutils.class);

    public static final String MOD_ID = "vpu";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static VanillaplusutilsConfig config() {
        return Balm.getConfig().getActiveConfig(VanillaplusutilsConfig.class);
    }

    public static void initialize(BalmRegistrars registrars) {
        Balm.getConfig().registerConfig(VanillaplusutilsConfig.class);

        registrars.blocks(ModBlocks::initialize);
        registrars.items(ModItems::initialize);
        registrars.creativeModeTabs(ModItems::initialize);
    }

}
