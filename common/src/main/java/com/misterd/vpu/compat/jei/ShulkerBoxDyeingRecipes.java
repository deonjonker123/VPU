package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUShulkerBlocks;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

public class ShulkerBoxDyeingRecipes {

    public static List<RecipeHolder<CraftingRecipe>> create() {
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        for (DyeColor color : DyeColor.values()) recipes.add(create(color));
        return recipes;
    }

    private static RecipeHolder<CraftingRecipe> create(DyeColor color) {
        DeferredBlock result = VPUShulkerBlocks.byColor(color);
        Ingredient boxes = Ingredient.of(VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().stream()
                .filter(box -> box != result)
                .toArray(ItemLike[]::new));
        NonNullList<Ingredient> ingredients = NonNullList.of(Ingredient.EMPTY, boxes, Ingredient.of(DyeItem.byColor(color)));
        CraftingRecipe recipe = new ShapelessRecipe("", CraftingBookCategory.MISC, new ItemStack(result), ingredients);
        return new RecipeHolder<>(Vanillaplusutils.id("jei/" + color.getName() + "_reinforced_shulker_box_dyeing"), recipe);
    }
}