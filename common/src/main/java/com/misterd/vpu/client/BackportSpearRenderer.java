package com.misterd.vpu.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBackportBlocks;
import com.misterd.vpu.item.VPUBackportItems;
import com.mojang.logging.LogUtils;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import org.slf4j.Logger;

import java.util.function.Supplier;

public class BackportSpearRenderer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RENDER_PACKAGE = "com.blackgear.platform.client.v2.render.";

    public static void register() {
        if (!Balm.isModLoaded(VPUBackportBlocks.VANILLA_BACKPORT)) return;

        ResourceLocation spear = Vanillaplusutils.id(VPUBackportItems.EMERALD_SPEAR);
        if (!BuiltInRegistries.ITEM.containsKey(spear)) return;

        try {
            Object renderer = Class.forName(RENDER_PACKAGE + "HandHeldItemRenderer")
                    .getConstructor(ModelResourceLocation.class, ModelResourceLocation.class)
                    .newInstance(ModelResourceLocation.inventory(spear), ModelResourceLocation.inventory(spear.withSuffix("_in_hand")));
            Class<?> registry = Class.forName(RENDER_PACKAGE + "ItemRendererRegistry");
            Object instance = ((Supplier<?>) registry.getField("INSTANCE").get(null)).get();
            registry.getMethod("register", ItemLike.class, Class.forName(RENDER_PACKAGE + "ItemRendererRegistry$Renderer"))
                    .invoke(instance, BuiltInRegistries.ITEM.get(spear), renderer);
        } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.error("Failed to register the emerald spear renderer, it will use its inventory model in hand", e);
        }
    }
}