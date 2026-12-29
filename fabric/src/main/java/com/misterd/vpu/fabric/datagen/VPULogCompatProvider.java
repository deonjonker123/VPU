package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBackportBlocks;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPULogCompatProvider extends VPUCompatProvider {
    private static final List<LogRecipe> RECIPES = List.of(
            new LogRecipe("$source", "slab", 24, "building", "building_blocks", "wooden_slab", "[\"###\"]"),
            new LogRecipe("$source", "trapdoor", 8, "redstone", "redstone", "wooden_trapdoor", "[\"###\", \"###\"]"),
            new LogRecipe("vpu", "vertical_slab", 24, "building", "building_blocks", "", "[\"#\", \"#\", \"#\"]"),
            new LogRecipe("vpu", "wall", 16, "building", "building_blocks", "", "[\" # \", \"###\"]"),
            new LogRecipe("vpu", "post", 48, "building", "building_blocks", "", "[\"# \", \"##\"]")
    );

    private static final String CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "$category",
              "group": "$group",
              "key": {"#": {"tag": "$source:$wood_logs"}},
              "pattern": $pattern,
              "result": {"count": $count, "id": "$namespace:$name"}
            }
            """;

    private static final String ADVANCEMENT = "{" + CONDITIONS + """
              "parent": "minecraft:recipes/root",
              "criteria": {
                "has_logs": {
                  "trigger": "minecraft:inventory_changed",
                  "conditions": {"items": [{"items": "#$source:$wood_logs"}]}
                },
                "has_the_recipe": {
                  "trigger": "minecraft:recipe_unlocked",
                  "conditions": {"recipe": "vpu:$recipe"}
                }
              },
              "requirements": [["has_the_recipe", "has_logs"]],
              "rewards": {"recipes": ["vpu:$recipe"]}
            }
            """;

    private final String name;
    private final Collection<String> planks;

    private VPULogCompatProvider(FabricDataOutput output, String name, String requiredMod, String blockNamespace, Collection<String> planks) {
        super(output, requiredMod, blockNamespace);
        this.name = name;
        this.planks = planks;
    }

    public static VPULogCompatProvider cobblemon(FabricDataOutput output) {
        return new VPULogCompatProvider(output, "VPU Cobblemon Log Recipes", VPUCobblemonBlocks.COBBLEMON, VPUCobblemonBlocks.COBBLEMON,
                VPUCobblemonBlocks.WOOD_WALLS.values());
    }

    public static VPULogCompatProvider backport(FabricDataOutput output) {
        return new VPULogCompatProvider(output, "VPU Vanilla Backport Log Recipes", VPUBackportBlocks.VANILLA_BACKPORT, "minecraft",
                VPUBackportBlocks.WOOD_WALLS.values());
    }

    @Override
    protected void generate(CachedOutput cache, List<CompletableFuture<?>> files) {
        for (String plank : planks) {
            String wood = plank.replace("_planks", "");
            RECIPES.forEach(recipe -> logRecipe(cache, files, wood, recipe));
        }
    }

    private void logRecipe(CachedOutput cache, List<CompletableFuture<?>> files, String wood, LogRecipe recipe) {
        PackOutput.Target data = PackOutput.Target.DATA_PACK;
        String result = wood + "_" + recipe.shape();
        String recipeName = result + "_from_logs";
        String crafting = CRAFTING
                .replace("$category", recipe.category())
                .replace("$group", recipe.group())
                .replace("$wood", wood)
                .replace("$pattern", recipe.pattern())
                .replace("$count", String.valueOf(recipe.count()))
                .replace("$namespace", recipe.namespace())
                .replace("$name", result);
        String advancement = ADVANCEMENT.replace("$wood", wood).replace("$recipe", recipeName);
        files.add(save(cache, data, "recipe", recipeName, crafting));
        files.add(save(cache, data, "advancement/recipes/" + recipe.folder(), recipeName, advancement));
    }

    @Override
    public String getName() {
        return name;
    }

    private record LogRecipe(String namespace, String shape, int count, String category, String folder, String group, String pattern) {}
}