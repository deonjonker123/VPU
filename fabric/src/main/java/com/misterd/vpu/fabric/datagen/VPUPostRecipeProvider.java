package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.block.VPUPostBlocks.CopperPost;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.recipes.ShapedRecipeBuilder.shaped;
import static net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless;

public class VPUPostRecipeProvider extends FabricRecipeProvider {
    public VPUPostRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    public void buildRecipes(RecipeOutput output) {
        VPUPostBlocks.WOOD_POSTS.forEach((post, slab) -> post(post, slab, output));
        VPUPostBlocks.STONE_POSTS.forEach((post, slab) -> cuttablePost(post, slab, VPUBlocks.STONE_VERTICAL_SLABS.get(slab), output));
        VPUPostBlocks.COPPER_POSTS.forEach(copper -> copperPost(copper, output));
        VPUPostBlocks.CUT_COPPER_POSTS.forEach(copper -> copperPost(copper, output));

        for (int i = 0; i < VPUPostBlocks.COPPER_POSTS.size(); i++) {
            CopperPost copper = VPUPostBlocks.COPPER_POSTS.get(i);
            CopperPost cutCopper = VPUPostBlocks.CUT_COPPER_POSTS.get(i);
            stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, cutCopper.post(), copper.slab().fullBlock(), 16);
            stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, cutCopper.waxedPost(), copper.slab().waxedFullBlock(), 16);
        }
    }

    private static void copperPost(CopperPost copper, RecipeOutput output) {
        cuttablePost(copper.post(), copper.slab().slab(), copper.slab().fullBlock(), output);
        cuttablePost(copper.waxedPost(), copper.slab().waxedSlab(), copper.slab().waxedFullBlock(), output);
        shapeless(RecipeCategory.BUILDING_BLOCKS, copper.waxedPost())
                .requires(copper.post()).requires(Items.HONEYCOMB)
                .unlockedBy(getHasName(copper.post()), has(copper.post()))
                .save(output, Vanillaplusutils.id(getItemName(copper.waxedPost()) + "_from_honeycomb"));
    }

    private static void post(ItemLike post, ItemLike slab, RecipeOutput output) {
        shaped(RecipeCategory.BUILDING_BLOCKS, post, 6)
                .pattern("#").pattern("#").pattern("#")
                .define('#', slab)
                .unlockedBy(getHasName(slab), has(slab)).save(output);
    }

    private static void cuttablePost(ItemLike post, ItemLike slab, ItemLike fullBlock, RecipeOutput output) {
        post(post, slab, output);
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, post, fullBlock, 4);
    }

    @Override
    public String getName() {
        return "VPU Post Recipes";
    }
}