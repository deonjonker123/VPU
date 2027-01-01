package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.resources.Identifier;

@JeiPlugin
public class VPUJeiPlugin implements IModPlugin {

    @Override
    public Identifier getPluginUid() {
        return Vanillaplusutils.id("jei");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MerchantScreen.class, new MerchantScreenHandler());
    }
}
