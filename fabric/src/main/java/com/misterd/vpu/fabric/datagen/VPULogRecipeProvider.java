package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.recipes.ShapedRecipeBuilder.shaped;

public class VPULogRecipeProvider extends FabricRecipeProvider {
    private static final Map<Block, TagKey<Item>> LOGS = Map.ofEntries(
            Map.entry(Blocks.OAK_PLANKS, ItemTags.OAK_LOGS),
            Map.entry(Blocks.SPRUCE_PLANKS, ItemTags.SPRUCE_LOGS),
            Map.entry(Blocks.BIRCH_PLANKS, ItemTags.BIRCH_LOGS),
            Map.entry(Blocks.JUNGLE_PLANKS, ItemTags.JUNGLE_LOGS),
            Map.entry(Blocks.ACACIA_PLANKS, ItemTags.ACACIA_LOGS),
            Map.entry(Blocks.DARK_OAK_PLANKS, ItemTags.DARK_OAK_LOGS),
            Map.entry(Blocks.PALE_OAK_PLANKS, ItemTags.PALE_OAK_LOGS),
            Map.entry(Blocks.MANGROVE_PLANKS, ItemTags.MANGROVE_LOGS),
            Map.entry(Blocks.CHERRY_PLANKS, ItemTags.CHERRY_LOGS),
            Map.entry(Blocks.CRIMSON_PLANKS, ItemTags.CRIMSON_STEMS),
            Map.entry(Blocks.WARPED_PLANKS, ItemTags.WARPED_STEMS)
    );

    public VPULogRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    public void buildRecipes(RecipeOutput output) {
        anyLogRecipes(output);
        vanillaWoodRecipes(output);
        VPUBlocks.WOOD_VERTICAL_SLABS.forEach((slab, planks) -> verticalSlab(slab, planks, output));
        VPUBlocks.WOOD_WALLS.forEach((wall, planks) -> wall(wall, planks, output));
        VPUPostBlocks.WOOD_POSTS.forEach((post, slab) -> post(post, VPUBlocks.WOOD_VERTICAL_SLABS.get(slab), output));
    }

    private static void anyLogRecipes(RecipeOutput output) {
        save(shaped(RecipeCategory.DECORATIONS, Items.CHEST, 4)
                .pattern("###").pattern("# #").pattern("###"), ItemTags.LOGS, output);

        save(shaped(RecipeCategory.REDSTONE, Items.HOPPER)
                .pattern("I#I").pattern("I#I").pattern(" I ")
                .define('I', Items.IRON_INGOT), ItemTags.LOGS, output);

        save(shaped(RecipeCategory.MISC, Items.STICK, 16)
                .group("sticks")
                .pattern("#").pattern("#"), ItemTags.LOGS, output);

        save(shaped(RecipeCategory.DECORATIONS, Items.LADDER, 24)
                .pattern("# #").pattern("###").pattern("# #"), ItemTags.LOGS, output);
    }

    private static void vanillaWoodRecipes(RecipeOutput output) {
        BlockFamilies.getAllFamilies().filter(family -> LOGS.containsKey(family.getBaseBlock())).forEach(family -> {
            TagKey<Item> logs = LOGS.get(family.getBaseBlock());

            save(shaped(RecipeCategory.BUILDING_BLOCKS, family.get(BlockFamily.Variant.SLAB), 24)
                    .group("wooden_slab")
                    .pattern("###"), logs, output);

            save(shaped(RecipeCategory.REDSTONE, family.get(BlockFamily.Variant.TRAPDOOR), 8)
                    .group("wooden_trapdoor")
                    .pattern("###").pattern("###"), logs, output);
        });
    }

    private static void verticalSlab(ItemLike slab, Block planks, RecipeOutput output) {
        if (!LOGS.containsKey(planks)) return;
        save(shaped(RecipeCategory.BUILDING_BLOCKS, slab, 24)
                .pattern("#").pattern("#").pattern("#"), LOGS.get(planks), output);
    }

    private static void wall(ItemLike wall, Block planks, RecipeOutput output) {
        if (!LOGS.containsKey(planks)) return;
        save(shaped(RecipeCategory.BUILDING_BLOCKS, wall, 16)
                .pattern(" # ").pattern("###"), LOGS.get(planks), output);
    }

    private static void post(ItemLike post, Block planks, RecipeOutput output) {
        if (!LOGS.containsKey(planks)) return;
        save(shaped(RecipeCategory.BUILDING_BLOCKS, post, 48)
                .pattern("# ").pattern("##"), LOGS.get(planks), output);
    }

    private static void save(ShapedRecipeBuilder recipe, TagKey<Item> logs, RecipeOutput output) {
        recipe.define('#', logs)
                .unlockedBy("has_logs", has(logs))
                .save(output, Vanillaplusutils.id(getItemName(recipe.getResult()) + "_from_logs"));
    }

    @Override
    public String getName() {
        return "VPU Log Recipes";
    }
}