package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class VPULogRecipeProvider extends FabricRecipeProvider {
    private static final Map<Block, TagKey<Item>> LOGS = Map.ofEntries(
            Map.entry(Blocks.OAK_PLANKS, ItemTags.OAK_LOGS),
            Map.entry(Blocks.SPRUCE_PLANKS, ItemTags.SPRUCE_LOGS),
            Map.entry(Blocks.BIRCH_PLANKS, ItemTags.BIRCH_LOGS),
            Map.entry(Blocks.JUNGLE_PLANKS, ItemTags.JUNGLE_LOGS),
            Map.entry(Blocks.ACACIA_PLANKS, ItemTags.ACACIA_LOGS),
            Map.entry(Blocks.DARK_OAK_PLANKS, ItemTags.DARK_OAK_LOGS),
            Map.entry(Blocks.PALE_OAK_PLANKS, ItemTags.PALE_OAK_LOGS),
            Map.entry(Blocks.POPLAR_PLANKS, ItemTags.POPLAR_LOGS),
            Map.entry(Blocks.MANGROVE_PLANKS, ItemTags.MANGROVE_LOGS),
            Map.entry(Blocks.CHERRY_PLANKS, ItemTags.CHERRY_LOGS),
            Map.entry(Blocks.CRIMSON_PLANKS, ItemTags.CRIMSON_STEMS),
            Map.entry(Blocks.WARPED_PLANKS, ItemTags.WARPED_STEMS)
    );

    public VPULogRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new Recipes(recipes, advancements);
    }

    @Override
    public String getName() {
        return "VPU Log Recipes";
    }

    private static class Recipes extends RecipeProvider {
        private Recipes(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
            super(recipes, advancements);
        }

        @Override
        public void buildRecipes() {
            anyLogRecipes();
            vanillaWoodRecipes();
            VPUBlocks.WOOD_VERTICAL_SLABS.forEach((slab, planks) -> verticalSlab(slab, planks));
            VPUBlocks.WOOD_WALLS.forEach((wall, planks) -> wall(wall, planks));
            VPUPostBlocks.WOOD_POSTS.forEach((post, slab) -> post(post, VPUBlocks.WOOD_VERTICAL_SLABS.get(slab)));
        }

        private void anyLogRecipes() {
            save(shaped(RecipeCategory.DECORATIONS, Items.CHEST, 4)
                    .pattern("###").pattern("# #").pattern("###"), ItemTags.LOGS);

            save(shaped(RecipeCategory.REDSTONE, Items.HOPPER)
                    .pattern("I#I").pattern("I#I").pattern(" I ")
                    .define('I', Items.IRON_INGOT), ItemTags.LOGS);

            save(shaped(RecipeCategory.MISC, Items.STICK, 16)
                    .group("sticks")
                    .pattern("#").pattern("#"), ItemTags.LOGS);

            save(shaped(RecipeCategory.DECORATIONS, Items.LADDER, 24)
                    .pattern("# #").pattern("###").pattern("# #"), ItemTags.LOGS);
        }

        private void vanillaWoodRecipes() {
            BlockFamilies.getAllFamilies().filter(family -> LOGS.containsKey(family.getBaseBlock())).forEach(family -> {
                TagKey<Item> logs = LOGS.get(family.getBaseBlock());

                save(shaped(RecipeCategory.BUILDING_BLOCKS, family.get(BlockFamily.Variant.SLAB), 24)
                        .group("wooden_slab")
                        .pattern("###"), logs);

                save(shaped(RecipeCategory.REDSTONE, family.get(BlockFamily.Variant.TRAPDOOR), 8)
                        .group("wooden_trapdoor")
                        .pattern("###").pattern("###"), logs);
            });
        }

        private void verticalSlab(ItemLike slab, Block planks) {
            if (!LOGS.containsKey(planks)) return;
            save(shaped(RecipeCategory.BUILDING_BLOCKS, slab, 24)
                    .pattern("#").pattern("#").pattern("#"), LOGS.get(planks));
        }

        private void wall(ItemLike wall, Block planks) {
            if (!LOGS.containsKey(planks)) return;
            save(shaped(RecipeCategory.BUILDING_BLOCKS, wall, 16)
                    .pattern(" # ").pattern("###"), LOGS.get(planks));
        }

        private void post(ItemLike post, Block planks) {
            if (!LOGS.containsKey(planks)) return;
            save(shaped(RecipeCategory.BUILDING_BLOCKS, post, 48)
                    .pattern("# ").pattern("##"), LOGS.get(planks));
        }

        private void save(ShapedRecipeBuilder recipe, TagKey<Item> logs) {
            recipe.define('#', logs)
                    .unlockedBy("has_logs", has(logs))
                    .save(output, VPURecipeProvider.key(recipe.defaultId().identifier().getPath() + "_from_logs"));
        }
    }
}
