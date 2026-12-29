package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUCobblemonBlocks;
import com.misterd.vpu.item.VPUCobblemonItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class VPUCobblemonProvider extends VPUCompatProvider {
    private static final String BERRY_COMPASS = VPUCobblemonItems.BERRY_COMPASS;
    private static final int COMPASS_FRAMES = 32;
    private static final int FIRST_COMPASS_FRAME = 16;

    private static final String COMPASS_MODEL = """
            {
              "parent": "minecraft:item/generated",
              "textures": {"layer0": "vpu:item/$texture"},
              "overrides": [$overrides]
            }
            """;

    private static final String COMPASS_OVERRIDE = """
            {"predicate": {"angle": $angle}, "model": "vpu:item/$model"}
            """;

    private static final String COMPASS_FRAME_MODEL = """
            {
              "parent": "minecraft:item/generated",
              "textures": {"layer0": "vpu:item/$texture"}
            }
            """;

    private static final String COMPASS_CRAFTING = "{" + CONDITIONS + """
              "type": "minecraft:crafting_shaped",
              "category": "equipment",
              "key": {
                "B": {"tag": "cobblemon:berries"},
                "C": {"item": "minecraft:compass"}
              },
              "pattern": [" B ", "BCB", " B "],
              "result": {"count": 1, "id": "vpu:berry_compass"}
            }
            """;

    private static final String COMPASS_ADVANCEMENT = "{" + CONDITIONS + """
              "parent": "minecraft:recipes/root",
              "criteria": {
                "has_berry": {
                  "trigger": "minecraft:inventory_changed",
                  "conditions": {"items": [{"items": "#cobblemon:berries"}]}
                },
                "has_the_recipe": {
                  "trigger": "minecraft:recipe_unlocked",
                  "conditions": {"recipe": "vpu:berry_compass"}
                }
              },
              "requirements": [["has_the_recipe", "has_berry"]],
              "rewards": {"recipes": ["vpu:berry_compass"]}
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
        berryCompass(cache, files);
    }

    private void berryCompass(CachedOutput cache, List<CompletableFuture<?>> files) {
        PackOutput.Target assets = PackOutput.Target.RESOURCE_PACK;
        PackOutput.Target data = PackOutput.Target.DATA_PACK;
        List<String> overrides = new ArrayList<>();
        for (int i = 0; i <= COMPASS_FRAMES; i++) {
            int frame = (FIRST_COMPASS_FRAME + i) % COMPASS_FRAMES;
            float angle = i == 0 ? 0.0F : (2 * i - 1) / (2.0F * COMPASS_FRAMES);
            String model = frame == FIRST_COMPASS_FRAME ? BERRY_COMPASS : frameName(frame);
            overrides.add(COMPASS_OVERRIDE.replace("$angle", String.valueOf(angle)).replace("$model", model));
        }
        files.add(save(cache, assets, "models/item", BERRY_COMPASS, COMPASS_MODEL
                .replace("$texture", frameName(FIRST_COMPASS_FRAME))
                .replace("$overrides", String.join(",", overrides))));

        for (int frame = 0; frame < COMPASS_FRAMES; frame++) {
            if (frame == FIRST_COMPASS_FRAME) continue;
            files.add(save(cache, assets, "models/item", frameName(frame), COMPASS_FRAME_MODEL.replace("$texture", frameName(frame))));
        }

        files.add(save(cache, data, "recipe", BERRY_COMPASS, COMPASS_CRAFTING));
        files.add(save(cache, data, "advancement/recipes/tools", BERRY_COMPASS, COMPASS_ADVANCEMENT));
    }

    private static String frameName(int frame) {
        return String.format(Locale.ROOT, "%s_%02d", BERRY_COMPASS, frame);
    }

    @Override
    public String getName() {
        return "VPU Cobblemon";
    }
}