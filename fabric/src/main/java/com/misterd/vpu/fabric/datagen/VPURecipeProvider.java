package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.recipes.ShapedRecipeBuilder.shaped;
import static net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless;

public class VPURecipeProvider extends FabricRecipeProvider {
    public VPURecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    public void buildRecipes(RecipeOutput output) {
        shaped(RecipeCategory.MISC, VPUBlocks.CHARCOAL_BLOCK)
                .pattern("CCC").pattern("CCC").pattern("CCC")
                .define('C', Items.CHARCOAL)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL)).save(output);

        shapeless(RecipeCategory.MISC, Items.CHARCOAL, 9)
                .requires(VPUBlocks.CHARCOAL_BLOCK)
                .unlockedBy("has_charcoal_block", has(VPUBlocks.CHARCOAL_BLOCK)).save(output, Vanillaplusutils.id("charcoal_from_charcoal_block"));
    }

    @Override
    public String getName() {
        return Vanillaplusutils.MOD_ID;
    }
}