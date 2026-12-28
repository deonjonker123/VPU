package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.enchantment.Catalysts;
import com.misterd.vpu.util.EffigyType;
import com.misterd.vpu.util.VPUFeatures;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

@JeiPlugin
public class VPUJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return Vanillaplusutils.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new CatalystCategory(guiHelper), new EffigyCategory(guiHelper), new SpawnerCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (VPUFeatures.config().enchanting) registration.addRecipes(CatalystCategory.TYPE, Catalysts.ALL);
        if (VPUFeatures.config().effigies) registration.addRecipes(EffigyCategory.TYPE, List.of(EffigyType.values()));
        if (VPUFeatures.config().spawners) registration.addRecipes(SpawnerCategory.TYPE, List.of(SpawnerRecipe.values()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (VPUFeatures.config().enchanting) registration.addRecipeCatalyst(new ItemStack(Items.ENCHANTING_TABLE), CatalystCategory.TYPE);
        if (VPUFeatures.config().effigies) registration.addRecipeCatalyst(new ItemStack(Items.MOSSY_COBBLESTONE), EffigyCategory.TYPE);
        if (VPUFeatures.config().spawners) registration.addRecipeCatalyst(new ItemStack(Items.SPAWNER), SpawnerCategory.TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MerchantScreen.class, new MerchantScreenHandler());
    }
}