package com.misterd.vpu.fabric.datagen;

import com.google.gson.JsonParser;
import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPUCobblemonProvider implements DataProvider {
    private static final String CONDITIONS = """
            "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["cobblemon"]}],
            "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "cobblemon"}],
            """;

    private static final String SLAB_BLOCKSTATE = """
            {
              "variants": {
                "type=north": {"model": "vpu:block/$name"},
                "type=south": {"model": "vpu:block/$name", "y": 180},
                "type=east": {"model": "vpu:block/$name", "y": 90},
                "type=west": {"model": "vpu:block/$name", "y": 270},
                "type=double": {"model": "cobblemon:block/$full"}
              }
            }
            """;

    private static final String SLAB_MODEL = """
            {
              "parent": "vpu:block/vertical_slab",
              "textures": {
                "bottom": "cobblemon:block/$folder/$full",
                "side": "cobblemon:block/$folder/$full",
                "top": "cobblemon:block/$folder/$full"
              }
            }
            """;

    private static final String SLAB_LOOT_TABLE = "{" + CONDITIONS + """
              "type": "minecraft:block",
              "pools": [{
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                  "type": "minecraft:item",
                  "name": "vpu:$name",
                  "functions": [
                    {
                      "function": "minecraft:set_count",
                      "add": false,
                      "count": 2.0,
                      "conditions": [{
                        "condition": "minecraft:block_state_property",
                        "block": "vpu:$name",
                        "properties": {"type": "double"}
                      }]
                    },
                    {"function": "minecraft:explosion_decay"}
                  ]
                }]
              }]
            }
            """;

    private static final String SLAB_CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "building",
              "key": {"#": {"item": "cobblemon:$full"}},
              "pattern": ["#", "#", "#"],
              "result": {"count": 6, "id": "vpu:$name"}
            }
            """;

    private static final String SLAB_STONECUTTING = "{" + CONDITIONS + """
              "type": "minecraft:stonecutting",
              "ingredient": {"item": "cobblemon:$full"},
              "result": {"count": 2, "id": "vpu:$name"}
            }
            """;

    private static final String WALL_BLOCKSTATE = """
            {
              "multipart": [
                {"when": {"up": "true"}, "apply": {"model": "vpu:block/$name_post"}},
                {"when": {"north": "low"}, "apply": {"model": "vpu:block/$name_side", "uvlock": true}},
                {"when": {"east": "low"}, "apply": {"model": "vpu:block/$name_side", "uvlock": true, "y": 90}},
                {"when": {"south": "low"}, "apply": {"model": "vpu:block/$name_side", "uvlock": true, "y": 180}},
                {"when": {"west": "low"}, "apply": {"model": "vpu:block/$name_side", "uvlock": true, "y": 270}},
                {"when": {"north": "tall"}, "apply": {"model": "vpu:block/$name_side_tall", "uvlock": true}},
                {"when": {"east": "tall"}, "apply": {"model": "vpu:block/$name_side_tall", "uvlock": true, "y": 90}},
                {"when": {"south": "tall"}, "apply": {"model": "vpu:block/$name_side_tall", "uvlock": true, "y": 180}},
                {"when": {"west": "tall"}, "apply": {"model": "vpu:block/$name_side_tall", "uvlock": true, "y": 270}}
              ]
            }
            """;

    private static final String WALL_MODEL = """
            {
              "parent": "minecraft:block/$parent",
              "textures": {"wall": "cobblemon:block/wood/$full"}
            }
            """;

    private static final String WALL_LOOT_TABLE = "{" + CONDITIONS + """
              "type": "minecraft:block",
              "pools": [{
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "conditions": [{"condition": "minecraft:survives_explosion"}],
                "entries": [{"type": "minecraft:item", "name": "vpu:$name"}]
              }]
            }
            """;

    private static final String WALL_CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "building",
              "key": {"#": {"item": "cobblemon:$full"}},
              "pattern": [" # ", "###"],
              "result": {"count": 4, "id": "vpu:$name"}
            }
            """;

    private static final String ITEM_MODEL = """
            {"parent": "vpu:block/$model"}
            """;

    private static final String ADVANCEMENT = "{" + CONDITIONS + """
              "parent": "minecraft:recipes/root",
              "criteria": {
                "has_block": {
                  "trigger": "minecraft:inventory_changed",
                  "conditions": {"items": [{"items": "cobblemon:$full"}]}
                },
                "has_the_recipe": {
                  "trigger": "minecraft:recipe_unlocked",
                  "conditions": {"recipe": "vpu:$recipe"}
                }
              },
              "requirements": [["has_the_recipe", "has_block"]],
              "rewards": {"recipes": ["vpu:$recipe"]}
            }
            """;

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

    private final FabricDataOutput output;

    public VPUCobblemonProvider(FabricDataOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> files = new ArrayList<>();
        VPUCobblemonBlocks.WOOD_VERTICAL_SLABS.forEach((slab, full) -> verticalSlab(cache, files, slab, full, "wood"));
        VPUCobblemonBlocks.STONE_VERTICAL_SLABS.forEach((slab, full) -> {
            verticalSlab(cache, files, slab, full, "tumblestone");
            recipe(cache, files, SLAB_STONECUTTING, slab + "_from_" + full + "_stonecutting", slab, full);
        });
        VPUCobblemonBlocks.WOOD_WALLS.forEach((wall, planks) -> woodWall(cache, files, wall, planks));
        berryFinder(cache, files);
        return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
    }

    private void verticalSlab(CachedOutput cache, List<CompletableFuture<?>> files, String slab, String full, String folder) {
        PackOutput.Target assets = PackOutput.Target.RESOURCE_PACK;
        files.add(save(cache, assets, "blockstates", slab, fill(SLAB_BLOCKSTATE, slab, full)));
        files.add(save(cache, assets, "models/block", slab, fill(SLAB_MODEL, slab, full).replace("$folder", folder)));
        files.add(save(cache, assets, "models/item", slab, ITEM_MODEL.replace("$model", slab)));
        files.add(save(cache, PackOutput.Target.DATA_PACK, "loot_table/blocks", slab, fill(SLAB_LOOT_TABLE, slab, full)));
        recipe(cache, files, SLAB_CRAFTING, slab, slab, full);
    }

    private void woodWall(CachedOutput cache, List<CompletableFuture<?>> files, String wall, String planks) {
        PackOutput.Target assets = PackOutput.Target.RESOURCE_PACK;
        files.add(save(cache, assets, "blockstates", wall, fill(WALL_BLOCKSTATE, wall, planks)));
        files.add(save(cache, assets, "models/block", wall + "_post", fill(WALL_MODEL, wall, planks).replace("$parent", "template_wall_post")));
        files.add(save(cache, assets, "models/block", wall + "_side", fill(WALL_MODEL, wall, planks).replace("$parent", "template_wall_side")));
        files.add(save(cache, assets, "models/block", wall + "_side_tall", fill(WALL_MODEL, wall, planks).replace("$parent", "template_wall_side_tall")));
        files.add(save(cache, assets, "models/block", wall + "_inventory", fill(WALL_MODEL, wall, planks).replace("$parent", "wall_inventory")));
        files.add(save(cache, assets, "models/item", wall, ITEM_MODEL.replace("$model", wall + "_inventory")));
        files.add(save(cache, PackOutput.Target.DATA_PACK, "loot_table/blocks", wall, fill(WALL_LOOT_TABLE, wall, planks)));
        recipe(cache, files, WALL_CRAFTING, wall, wall, planks);
    }

    private void berryFinder(CachedOutput cache, List<CompletableFuture<?>> files) {
        PackOutput.Target data = PackOutput.Target.DATA_PACK;
        files.add(save(cache, PackOutput.Target.RESOURCE_PACK, "models/item", BERRY_FINDER, BERRY_FINDER_MODEL));
        files.add(save(cache, data, "recipe", BERRY_FINDER, BERRY_FINDER_CRAFTING));
        files.add(save(cache, data, "advancement/recipes/tools", BERRY_FINDER, BERRY_FINDER_ADVANCEMENT));
    }

    private void recipe(CachedOutput cache, List<CompletableFuture<?>> files, String template, String recipe, String name, String full) {
        PackOutput.Target data = PackOutput.Target.DATA_PACK;
        files.add(save(cache, data, "recipe", recipe, fill(template, name, full)));
        files.add(save(cache, data, "advancement/recipes/building_blocks", recipe, fill(ADVANCEMENT, name, full).replace("$recipe", recipe)));
    }

    private static String fill(String template, String name, String full) {
        return template.replace("$name", name).replace("$full", full);
    }

    private CompletableFuture<?> save(CachedOutput cache, PackOutput.Target target, String folder, String name, String json) {
        return DataProvider.saveStable(cache, JsonParser.parseString(json), output.createPathProvider(target, folder).json(Vanillaplusutils.id(name)));
    }

    @Override
    public String getName() {
        return "VPU Cobblemon";
    }
}