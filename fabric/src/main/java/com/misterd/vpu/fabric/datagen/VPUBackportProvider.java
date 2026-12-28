package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBackportBlocks;
import com.misterd.vpu.item.VPUBackportItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPUBackportProvider extends VPUCompatProvider {
    private static final String ITEM_MODEL = """
            {
              "parent": "minecraft:item/$parent",
              "textures": {"layer0": "vpu:item/$name"}
            }
            """;

    private static final String HORSE_ARMOR_CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "equipment",
              "key": {"M": {"item": "minecraft:$material"}},
              "pattern": ["M M", "MMM", "M M"],
              "result": {"count": 1, "id": "$namespace:$name"}
            }
            """;

    private static final String NAUTILUS_ARMOR_CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "equipment",
              "key": {
                "M": {"item": "minecraft:$material"},
                "N": {"item": "minecraft:nautilus_shell"}
              },
              "pattern": ["M M", "MNM", "M M"],
              "result": {"count": 1, "id": "$namespace:$name"}
            }
            """;

    private static final String SPEAR_CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "equipment",
              "key": {
                "M": {"item": "minecraft:$material"},
                "S": {"item": "minecraft:stick"}
              },
              "pattern": ["  M", " S ", "S  "],
              "result": {"count": 1, "id": "$namespace:$name"}
            }
            """;

    private static final String ITEM_ADVANCEMENT = "{" + CONDITIONS + """
              "parent": "minecraft:recipes/root",
              "criteria": {
                "has_$material": {
                  "trigger": "minecraft:inventory_changed",
                  "conditions": {"items": [{"items": "minecraft:$material"}]}
                },
                "has_the_recipe": {
                  "trigger": "minecraft:recipe_unlocked",
                  "conditions": {"recipe": "vpu:$name"}
                }
              },
              "requirements": [["has_the_recipe", "has_$material"]],
              "rewards": {"recipes": ["vpu:$name"]}
            }
            """;

    public VPUBackportProvider(FabricDataOutput output) {
        super(output, VPUBackportBlocks.VANILLA_BACKPORT, "minecraft");
    }

    @Override
    protected void generate(CachedOutput cache, List<CompletableFuture<?>> files) {
        VPUBackportBlocks.WOOD_VERTICAL_SLABS.forEach((slab, full) -> verticalSlab(cache, files, slab, full, full));
        VPUBackportBlocks.WOOL_VERTICAL_SLABS.forEach((slab, full) -> verticalSlab(cache, files, slab, full, full));
        VPUBackportBlocks.STONE_VERTICAL_SLABS.forEach((slab, full) -> {
            verticalSlab(cache, files, slab, full, full);
            stonecutting(cache, files, slab, full);
        });
        VPUBackportBlocks.CONCRETE_VERTICAL_SLABS.forEach((slab, full) -> {
            verticalSlab(cache, files, slab, full, full);
            stonecutting(cache, files, slab, full);
        });
        VPUBackportBlocks.WOOD_WALLS.forEach((wall, planks) -> woodWall(cache, files, wall, planks, planks));

        itemModel(cache, files, VPUBackportItems.EMERALD_NAUTILUS_ARMOR, "generated");
        itemModel(cache, files, VPUBackportItems.EMERALD_SPEAR, "handheld");
        itemModel(cache, files, VPUBackportItems.EMERALD_SPEAR + "_in_hand", "spear_in_hand");

        itemRecipe(cache, files, HORSE_ARMOR_CRAFTING, "minecraft", "copper_horse_armor", "copper_ingot");
        itemRecipe(cache, files, NAUTILUS_ARMOR_CRAFTING, "minecraft", "copper_nautilus_armor", "copper_ingot");
        itemRecipe(cache, files, NAUTILUS_ARMOR_CRAFTING, "minecraft", "iron_nautilus_armor", "iron_ingot");
        itemRecipe(cache, files, NAUTILUS_ARMOR_CRAFTING, "minecraft", "golden_nautilus_armor", "gold_ingot");
        itemRecipe(cache, files, NAUTILUS_ARMOR_CRAFTING, "vpu", VPUBackportItems.EMERALD_NAUTILUS_ARMOR, "emerald");
        itemRecipe(cache, files, NAUTILUS_ARMOR_CRAFTING, "minecraft", "diamond_nautilus_armor", "diamond");
        itemRecipe(cache, files, SPEAR_CRAFTING, "vpu", VPUBackportItems.EMERALD_SPEAR, "emerald");
    }

    private void itemModel(CachedOutput cache, List<CompletableFuture<?>> files, String name, String parent) {
        files.add(save(cache, PackOutput.Target.RESOURCE_PACK, "models/item", name, ITEM_MODEL.replace("$parent", parent).replace("$name", name)));
    }

    private void itemRecipe(CachedOutput cache, List<CompletableFuture<?>> files, String template, String namespace, String name, String material) {
        PackOutput.Target data = PackOutput.Target.DATA_PACK;
        String recipe = template.replace("$namespace", namespace).replace("$name", name).replace("$material", material);
        String advancement = ITEM_ADVANCEMENT.replace("$name", name).replace("$material", material);
        files.add(save(cache, data, "recipe", name, recipe));
        files.add(save(cache, data, "advancement/recipes/combat", name, advancement));
    }

    @Override
    public String getName() {
        return "VPU Vanilla Backport";
    }
}