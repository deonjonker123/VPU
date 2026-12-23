package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUCobblemonBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPUCobblemonProvider extends VPUCompatProvider {
    private static final String BERRY_FINDER = "berryfinder";

    private static final String BERRY_FINDER_MODEL = """
            {
              "parent": "minecraft:item/handheld",
              "textures": {"layer0": "vpu:item/berryfinder"}
            }
            """;

    private static final String BERRY_FINDER_CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "equipment",
              "key": {
                "B": {"tag": "cobblemon:berries"},
                "C": {"item": "minecraft:compass"}
              },
              "pattern": [" B ", "BCB", " B "],
              "result": {"count": 1, "id": "vpu:berryfinder"}
            }
            """;

    private static final String BERRY_FINDER_ADVANCEMENT = "{" + CONDITIONS + """
              "parent": "minecraft:recipes/root",
              "criteria": {
                "has_berry": {
                  "trigger": "minecraft:inventory_changed",
                  "conditions": {"items": [{"items": "#cobblemon:berries"}]}
                },
                "has_the_recipe": {
                  "trigger": "minecraft:recipe_unlocked",
                  "conditions": {"recipe": "vpu:berryfinder"}
                }
              },
              "requirements": [["has_the_recipe", "has_berry"]],
              "rewards": {"recipes": ["vpu:berryfinder"]}
            }
            """;

    public VPUCobblemonProvider(FabricDataOutput output) {
        super(output, VPUCobblemonBlocks.COBBLEMON, VPUCobblemonBlocks.COBBLEMON);
    }

    @Override
    protected void generate(CachedOutput cache, List<CompletableFuture<?>> files) {
        VPUCobblemonBlocks.WOOD_VERTICAL_SLABS.forEach((slab, full) -> verticalSlab(cache, files, slab, full, "wood/" + full));
        VPUCobblemonBlocks.STONE_VERTICAL_SLABS.forEach((slab, full) -> {
            verticalSlab(cache, files, slab, full, "tumblestone/" + full);
            stonecutting(cache, files, slab, full);
        });
        VPUCobblemonBlocks.WOOD_WALLS.forEach((wall, planks) -> woodWall(cache, files, wall, planks, "wood/" + planks));
        berryFinder(cache, files);
    }

    private void berryFinder(CachedOutput cache, List<CompletableFuture<?>> files) {
        PackOutput.Target data = PackOutput.Target.DATA_PACK;
        files.add(save(cache, PackOutput.Target.RESOURCE_PACK, "models/item", BERRY_FINDER, BERRY_FINDER_MODEL));
        files.add(save(cache, data, "recipe", BERRY_FINDER, BERRY_FINDER_CRAFTING));
        files.add(save(cache, data, "advancement/recipes/tools", BERRY_FINDER, BERRY_FINDER_ADVANCEMENT));
    }

    @Override
    public String getName() {
        return "VPU Cobblemon";
    }
}