package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.VPUFeatures;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class VPUJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return Vanillaplusutils.id("jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (VPUFeatures.config().shulkerBoxes) registration.addRecipes(RecipeTypes.CRAFTING, ShulkerBoxDyeingRecipes.create());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MerchantScreen.class, new MerchantScreenHandler());
    }
}
