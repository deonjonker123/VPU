package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCopperBlocks;
import com.misterd.vpu.util.VPUBlockStateProperties;
import com.misterd.vpu.util.VerticalSlabType;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.concurrent.CompletableFuture;

public class VPULootTableProvider extends FabricBlockLootTableProvider {
    public VPULootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> provider) {
        super(dataOutput, provider);
    }

    @Override
    public void generate() {
        dropSelf(VPUBlocks.CHARCOAL_BLOCK.asBlock());
        dropSelf(VPUBlocks.SCONCE.asBlock());
        VPUBlocks.COPPER_SCONCES.values().forEach(sconce -> dropSelf(sconce.asBlock()));
        VPUBlocks.WAXED_COPPER_SCONCES.values().forEach(sconce -> dropSelf(sconce.asBlock()));
        add(VPUBlocks.KILN.asBlock(), createNameableBlockEntityTable(VPUBlocks.KILN.asBlock()));
        add(VPUBlocks.FILTERED_HOPPER.asBlock(), createNameableBlockEntityTable(VPUBlocks.FILTERED_HOPPER.asBlock()));
        add(VPUBlocks.FAST_HOPPER.asBlock(), createNameableBlockEntityTable(VPUBlocks.FAST_HOPPER.asBlock()));
        VPUBlocks.CHESTS.values().forEach(chest -> add(chest.asBlock(), createNameableBlockEntityTable(chest.asBlock())));
        VPUBlocks.BARRELS.values().forEach(barrel -> add(barrel.asBlock(), createNameableBlockEntityTable(barrel.asBlock())));
        VPUBlocks.EFFIGIES.values().forEach(effigy -> dropSelf(effigy.asBlock()));
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> add(slab.asBlock(), createVerticalSlabItemTable(slab.asBlock())));
        VPUBlocks.STONE_VERTICAL_SLABS.keySet().forEach(slab -> add(slab.asBlock(), createVerticalSlabItemTable(slab.asBlock())));
        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> {
            add(copper.slab().asBlock(), createVerticalSlabItemTable(copper.slab().asBlock()));
            add(copper.waxedSlab().asBlock(), createVerticalSlabItemTable(copper.waxedSlab().asBlock()));
        });
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> dropSelf(wall.asBlock()));
    }

    private LootTable.Builder createVerticalSlabItemTable(Block slab) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(applyExplosionDecay(slab, LootItem.lootTableItem(slab)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2))
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(VPUBlockStateProperties.VERTICAL_SLAB_TYPE, VerticalSlabType.DOUBLE)))))));
    }
}