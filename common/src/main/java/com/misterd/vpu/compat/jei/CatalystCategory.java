package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.enchantment.Catalyst;
import com.misterd.vpu.enchantment.Catalysts;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;
import java.util.Optional;

public class CatalystCategory extends AbstractRecipeCategory<Catalyst> {

    public static final RecipeType<Catalyst> TYPE = RecipeType.create(Vanillaplusutils.MOD_ID, "catalysts", Catalyst.class);

    public CatalystCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.vpu.catalysts"), guiHelper.createDrawableItemStack(new ItemStack(Items.ENCHANTING_TABLE)), 170, 24);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Catalyst catalyst, IFocusGroup focuses) {
        builder.addInputSlot(4, 4).setStandardSlotBackground().addItemStacks(getItems(catalyst));
        builder.addInputSlot(42, 4).setStandardSlotBackground().addItemStacks(catalyst.getStacks());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Catalyst catalyst, IFocusGroup focuses) {
        builder.addRecipePlusSign(25, 6);
        getEnchantment(catalyst).ifPresent(enchantment ->
                builder.addText(enchantment.value().description(), 104, 10).setPosition(66, 2).setColor(0xFF404040));
        builder.addText(Component.translatable("jei.vpu.catalysts.cost", Catalysts.getCost(0), Catalysts.getCost(1), Catalysts.getCost(2)), 104, 10)
                .setPosition(66, 13).setColor(0xFF808080);
    }

    private static List<ItemStack> getItems(Catalyst catalyst) {
        return getEnchantment(catalyst)
                .map(enchantment -> enchantment.value().definition())
                .map(definition -> definition.primaryItems().orElse(definition.supportedItems()))
                .map(items -> items.stream().map(ItemStack::new).toList())
                .orElse(List.of());
    }

    private static Optional<Holder.Reference<Enchantment>> getEnchantment(Catalyst catalyst) {
        return catalyst.getEnchantment(Minecraft.getInstance().level.registryAccess());
    }
}