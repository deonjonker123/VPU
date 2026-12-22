package com.misterd.vpu.client;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.gui.VPUMenuTypes;
import com.misterd.vpu.gui.custom.FilteredHopperScreen;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.minecraft.client.renderer.RenderType;

public class VanillaplusutilsClient {

    public static void initialize(BalmClientRegistrars registrars) {
        registrars.menuScreens(registrar -> registrar.register(VPUMenuTypes.FILTERED_HOPPER_MENU, FilteredHopperScreen::new));
        registrars.blockRenderTypes(registrar -> {
            registrar.setRenderLayer(VPUBlocks.FILTERED_HOPPER, RenderType.cutoutMipped());
            registrar.setRenderLayer(VPUBlocks.FAST_HOPPER, RenderType.cutoutMipped());
        });
    }
}