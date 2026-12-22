package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class VPUCreativeTabs {
    public static final Holder<CreativeModeTab> VPU = Vanillaplusutils.creativeTabs.register("vpu_creativetab",
            builder -> builder.icon(() -> new ItemStack(Items.CHARCOAL))
                    .title(Component.translatable("creativetab.vpu"))
                    .displayItems((parameters, output) -> {
                    })).asHolder();

    public static void register() {}
}