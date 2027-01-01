package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.block.VPUPostBlocks.CopperPost;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

public class VPUPostRecipeProvider extends FabricRecipeProvider {
    public VPUPostRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        return new Recipes(registries, output);
    }

    @Override
    public String getName() {
        return "VPU Post Recipes";
    }

    private static class Recipes extends RecipeProvider {
        private Recipes(HolderLookup.Provider registries, RecipeOutput output) {
            super(registries, output);
        }

        @Override
        public void buildRecipes() {
            VPUPostBlocks.WOOD_POSTS.forEach((post, slab) -> post(post, slab));
            VPUPostBlocks.STONE_POSTS.forEach((post, slab) -> cuttablePost(post, slab, VPUBlocks.STONE_VERTICAL_SLABS.get(slab)));
            VPUPostBlocks.COPPER_POSTS.forEach(copper -> copperPost(copper));
            VPUPostBlocks.CUT_COPPER_POSTS.forEach(copper -> copperPost(copper));

            for (int i = 0; i < VPUPostBlocks.COPPER_POSTS.size(); i++) {
                CopperPost copper = VPUPostBlocks.COPPER_POSTS.get(i);
                CopperPost cutCopper = VPUPostBlocks.CUT_COPPER_POSTS.get(i);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, cutCopper.post(), copper.slab().fullBlock(), 16);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, cutCopper.waxedPost(), copper.slab().waxedFullBlock(), 16);
            }
        }

        private void copperPost(CopperPost copper) {
            cuttablePost(copper.post(), copper.slab().slab(), copper.slab().fullBlock());
            cuttablePost(copper.waxedPost(), copper.slab().waxedSlab(), copper.slab().waxedFullBlock());
            shapeless(RecipeCategory.BUILDING_BLOCKS, copper.waxedPost())
                    .requires(copper.post()).requires(Items.HONEYCOMB)
                    .unlockedBy(getHasName(copper.post()), has(copper.post()))
                    .save(output, VPURecipeProvider.key(getItemName(copper.waxedPost()) + "_from_honeycomb"));
        }

        private void post(ItemLike post, ItemLike slab) {
            shaped(RecipeCategory.BUILDING_BLOCKS, post, 6)
                    .pattern("#").pattern("#").pattern("#")
                    .define('#', slab)
                    .unlockedBy(getHasName(slab), has(slab)).save(output);
        }

        private void cuttablePost(ItemLike post, ItemLike slab, ItemLike fullBlock) {
            post(post, slab);
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, post, fullBlock, 4);
        }
    }
}
