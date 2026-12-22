package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class VPUCreativeTabs {
    public static final Holder<CreativeModeTab> VPU = Vanillaplusutils.creativeTabs.register("vpu_creativetab",
            builder -> builder.icon(() -> new ItemStack(VPUBlocks.CHARCOAL_BLOCK))
                    .title(Component.translatable("creativetab.vpu"))
                    .displayItems((parameters, output) -> {
                        output.accept(VPUBlocks.CHARCOAL_BLOCK);
                    })).asHolder();

    public static void register() {}
}