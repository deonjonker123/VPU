package com.misterd.vpu.fabric;

import com.misterd.vpu.fabric.datagen.*;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class DataGenerators implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

        pack.addProvider(VPUModelProvider::new);
        pack.addProvider(VPUBlockTagsProvider::new);
        pack.addProvider(VPUItemTagsProvider::new);
        pack.addProvider(VPULootTableProvider::new);
        pack.addProvider(VPURecipeProvider::new);
        pack.addProvider(VPUPostRecipeProvider::new);
        pack.addProvider(VPULogRecipeProvider::new);
        pack.addProvider(VPUAdvancementProvider::new);
        pack.addProvider(VPUCobblemonProvider::new);
        pack.addProvider(VPUBackportProvider::new);
        pack.addProvider(VPUPostCompatProvider::cobblemon);
        pack.addProvider(VPUPostCompatProvider::backport);
        pack.addProvider(VPULogCompatProvider::cobblemon);
        pack.addProvider(VPULogCompatProvider::backport);
    }
}