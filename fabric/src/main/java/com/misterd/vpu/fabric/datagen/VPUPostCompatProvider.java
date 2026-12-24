package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBackportBlocks;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class VPUPostCompatProvider extends VPUCompatProvider {
    private static final List<String> CORNERS = List.of("north_west", "north_east", "south_east", "south_west");

    private static final String BLOCKSTATE = """
            {
              "multipart": [
                {"when": {"north_west": "true"}, "apply": {"model": "vpu:block/$name"}},
                {"when": {"north_east": "true"}, "apply": {"model": "vpu:block/$name", "uvlock": true, "y": 90}},
                {"when": {"south_east": "true"}, "apply": {"model": "vpu:block/$name", "uvlock": true, "y": 180}},
                {"when": {"south_west": "true"}, "apply": {"model": "vpu:block/$name", "uvlock": true, "y": 270}}
              ]
            }
            """;

    private static final String MODEL = """
            {
              "parent": "vpu:block/post",
              "textures": {
                "bottom": "$source:block/$texture",
                "side": "$source:block/$texture",
                "top": "$source:block/$texture"
              }
            }
            """;

    private static final String ITEM_MODEL = """
            {"parent": "vpu:block/$name"}
            """;

    private static final String LOOT_TABLE = "{" + CONDITIONS + """
              "type": "minecraft:block",
              "pools": [$pools]
            }
            """;

    private static final String LOOT_POOL = """
            {
              "rolls": 1.0,
              "bonus_rolls": 0.0,
              "conditions": [{
                "condition": "minecraft:block_state_property",
                "block": "vpu:$name",
                "properties": {"$corner": "true"}
              }],
              "entries": [{
                "type": "minecraft:item",
                "name": "vpu:$name",
                "functions": [{"function": "minecraft:explosion_decay"}]
              }]
            }
            """;

    private static final String CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "building",
              "key": {"#": {"item": "$ingredient"}},
              "pattern": ["#", "#", "#"],
              "result": {"count": 6, "id": "vpu:$name"}
            }
            """;

    private static final String STONECUTTING = "{" + CONDITIONS + """
              "type": "minecraft:stonecutting",
              "ingredient": {"item": "$ingredient"},
              "result": {"count": 4, "id": "vpu:$name"}
            }
            """;

    private static final String ADVANCEMENT = "{" + CONDITIONS + """
              "parent": "minecraft:recipes/root",
              "criteria": {
                "has_ingredient": {
                  "trigger": "minecraft:inventory_changed",
                  "conditions": {"items": [{"items": "$ingredient"}]}
                },
                "has_the_recipe": {
                  "trigger": "minecraft:recipe_unlocked",
                  "conditions": {"recipe": "vpu:$recipe"}
                }
              },
              "requirements": [["has_the_recipe", "has_ingredient"]],
              "rewards": {"recipes": ["vpu:$recipe"]}
            }
            """;

    private final String name;
    private final List<Family> families;

    private VPUPostCompatProvider(FabricDataOutput output, String name, String requiredMod, String blockNamespace, List<Family> families) {
        super(output, requiredMod, blockNamespace);
        this.name = name;
        this.families = families;
    }

    public static VPUPostCompatProvider cobblemon(FabricDataOutput output) {
        return new VPUPostCompatProvider(output, "VPU Cobblemon Posts", VPUCobblemonBlocks.COBBLEMON, VPUCobblemonBlocks.COBBLEMON, List.of(
                new Family(VPUCobblemonBlocks.WOOD_VERTICAL_SLABS, "wood/", false),
                new Family(VPUCobblemonBlocks.STONE_VERTICAL_SLABS, "tumblestone/", true)
        ));
    }

    public static VPUPostCompatProvider backport(FabricDataOutput output) {
        return new VPUPostCompatProvider(output, "VPU Vanilla Backport Posts", VPUBackportBlocks.VANILLA_BACKPORT, "minecraft", List.of(
                new Family(VPUBackportBlocks.WOOD_VERTICAL_SLABS, "", false),
                new Family(VPUBackportBlocks.WOOL_VERTICAL_SLABS, "", false),
                new Family(VPUBackportBlocks.STONE_VERTICAL_SLABS, "", true),
                new Family(VPUBackportBlocks.CONCRETE_VERTICAL_SLABS, "", true)
        ));
    }

    @Override
    protected void generate(CachedOutput cache, List<CompletableFuture<?>> files) {
        for (Family family : families) {
            family.slabs().forEach((slab, full) -> {
                String post = VPUPostBlocks.getPostName(slab);
                post(cache, files, post, slab, family.textureFolder() + full);
                if (family.cuttable()) recipe(cache, files, STONECUTTING, post + "_from_" + full + "_stonecutting", post, "$source:" + full);
            });
        }
    }

    private void post(CachedOutput cache, List<CompletableFuture<?>> files, String post, String slab, String texture) {
        PackOutput.Target assets = PackOutput.Target.RESOURCE_PACK;
        String pools = CORNERS.stream().map(corner -> LOOT_POOL.replace("$corner", corner)).collect(Collectors.joining(","));
        files.add(save(cache, assets, "blockstates", post, BLOCKSTATE.replace("$name", post)));
        files.add(save(cache, assets, "models/block", post, MODEL.replace("$texture", texture)));
        files.add(save(cache, assets, "models/item", post, ITEM_MODEL.replace("$name", post)));
        files.add(save(cache, PackOutput.Target.DATA_PACK, "loot_table/blocks", post, LOOT_TABLE.replace("$pools", pools).replace("$name", post)));
        recipe(cache, files, CRAFTING, post, post, "vpu:" + slab);
    }

    private void recipe(CachedOutput cache, List<CompletableFuture<?>> files, String template, String recipe, String post, String ingredient) {
        PackOutput.Target data = PackOutput.Target.DATA_PACK;
        files.add(save(cache, data, "recipe", recipe, template.replace("$name", post).replace("$ingredient", ingredient)));
        files.add(save(cache, data, "advancement/recipes/building_blocks", recipe, ADVANCEMENT.replace("$recipe", recipe).replace("$ingredient", ingredient)));
    }

    @Override
    public String getName() {
        return name;
    }

    private record Family(Map<String, String> slabs, String textureFolder, boolean cuttable) {}
}