package com.misterd.vpu.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBackportBlocks;
import com.misterd.vpu.item.VPUBackportItems;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

import java.util.function.Supplier;

public class BackportSpearRenderer {
    private static final String RENDER_PACKAGE = "com.blackgear.platform.client.v2.render.";

    public static void register() {
        if (!Balm.isModLoaded(VPUBackportBlocks.VANILLA_BACKPORT)) return;

        ResourceLocation spear = Vanillaplusutils.id(VPUBackportItems.EMERALD_SPEAR);
        Object renderer = VPUBackportItems.create(RENDER_PACKAGE + "HandHeldItemRenderer",
                ModelResourceLocation.inventory(spear),
                ModelResourceLocation.inventory(spear.withSuffix("_in_hand")));
        try {
            Class<?> registry = Class.forName(RENDER_PACKAGE + "ItemRendererRegistry");
            Object instance = ((Supplier<?>) registry.getField("INSTANCE").get(null)).get();
            registry.getMethod("register", ItemLike.class, Class.forName(RENDER_PACKAGE + "ItemRendererRegistry$Renderer"))
                    .invoke(instance, BuiltInRegistries.ITEM.get(spear), renderer);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to register the emerald spear renderer", e);
        }
    }
}