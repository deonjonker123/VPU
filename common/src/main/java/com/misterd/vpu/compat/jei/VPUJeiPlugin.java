package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.enchantment.Catalysts;
import com.misterd.vpu.util.VPUFeatures;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@JeiPlugin
public class VPUJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return Vanillaplusutils.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CatalystCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (VPUFeatures.config().enchanting) registration.addRecipes(CatalystCategory.TYPE, Catalysts.ALL);
        if (VPUFeatures.config().chestsAndBarrels) registration.addRecipes(RecipeTypes.CRAFTING, ShulkerBoxDyeingRecipes.create());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (VPUFeatures.config().enchanting) registration.addRecipeCatalyst(new ItemStack(Items.ENCHANTING_TABLE), CatalystCategory.TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MerchantScreen.class, new MerchantScreenHandler());
    }
}