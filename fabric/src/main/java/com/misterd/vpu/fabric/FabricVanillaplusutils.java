package com.misterd.vpu.fabric;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.VPUFuels;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;

public class FabricVanillaplusutils implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(Vanillaplusutils.MOD_ID, EmptyLoadContext.INSTANCE, Vanillaplusutils::initialize);
        VPUFuels.register();
        DefaultItemComponentEvents.MODIFY.register(FabricVanillaplusutils::modifyComponents);
    }

    private static void modifyComponents(DefaultItemComponentEvents.ModifyContext context) {
        context.modify(Items.POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        context.modify(Items.SPLASH_POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        context.modify(Items.LINGERING_POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
    }
}