package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.block.*;
import com.misterd.vpu.block.custom.PostBlock;
import com.misterd.vpu.block.custom.WallCarpetBlock;
import com.misterd.vpu.item.VPUDataComponents;
import com.misterd.vpu.util.VPUBlockStateProperties;
import com.misterd.vpu.util.VerticalSlabType;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VPULootTableProvider extends FabricBlockLootTableProvider {
    private static final List<BooleanProperty> POST_CORNERS = List.of(PostBlock.NORTH_WEST, PostBlock.NORTH_EAST, PostBlock.SOUTH_EAST, PostBlock.SOUTH_WEST);

    public VPULootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> provider) {
        super(dataOutput, provider);
    }

    @Override
    public void generate() {
        dropSelf(VPUBlocks.CHARCOAL_BLOCK.asBlock());
        dropSelf(VPUBlocks.SCONCE.asBlock());
        dropSelf(VPUUtilityBlocks.REDSTONE_COG.asBlock());
        dropSelf(VPUUtilityBlocks.REDSTONE_CLOCK.asBlock());
        add(VPUUtilityBlocks.XP_BANK.asBlock(), createXpBankTable(VPUUtilityBlocks.XP_BANK.asBlock()));
        VPUBlocks.COPPER_SCONCES.values().forEach(sconce -> dropSelf(sconce.asBlock()));
        VPUBlocks.WAXED_COPPER_SCONCES.values().forEach(sconce -> dropSelf(sconce.asBlock()));
        dropSelf(VPUDecorBlocks.ROPE.asBlock());
        VPUDecorBlocks.BRAZIERS.forEach(brazier -> dropSelf(brazier.asBlock()));
        add(VPUBlocks.KILN.asBlock(), createNameableBlockEntityTable(VPUBlocks.KILN.asBlock()));
        add(VPUBlocks.FILTERED_HOPPER.asBlock(), createNameableBlockEntityTable(VPUBlocks.FILTERED_HOPPER.asBlock()));
        add(VPUBlocks.FAST_HOPPER.asBlock(), createNameableBlockEntityTable(VPUBlocks.FAST_HOPPER.asBlock()));
        add(VPUBlocks.REINFORCED_CHEST.asBlock(), createNameableBlockEntityTable(VPUBlocks.REINFORCED_CHEST.asBlock()));
        add(VPUBlocks.REINFORCED_BARREL.asBlock(), createNameableBlockEntityTable(VPUBlocks.REINFORCED_BARREL.asBlock()));
        VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().forEach(box -> add(box.asBlock(), createShulkerBoxDrop(box.asBlock())));
        VPUBlocks.WOOD_VERTICAL_SLABS.keySet().forEach(slab -> add(slab.asBlock(), createVerticalSlabItemTable(slab.asBlock())));
        VPUBlocks.STONE_VERTICAL_SLABS.keySet().forEach(slab -> add(slab.asBlock(), createVerticalSlabItemTable(slab.asBlock())));
        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> {
            add(copper.slab().asBlock(), createVerticalSlabItemTable(copper.slab().asBlock()));
            add(copper.waxedSlab().asBlock(), createVerticalSlabItemTable(copper.waxedSlab().asBlock()));
        });
        VPUPostBlocks.POSTS.keySet().forEach(post -> add(post.asBlock(), createPartsTable(post.asBlock(), post.asBlock(), POST_CORNERS)));
        VPUBlocks.WOOD_WALLS.keySet().forEach(wall -> dropSelf(wall.asBlock()));
        dropSelf(VPUGlassBlocks.TINTED_GLASS_PANE.asBlock());
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) ->
                add(wallCarpet.asBlock(), createPartsTable(wallCarpet.asBlock(), carpet, WallCarpetBlock.SIDES)));
    }

    private LootTable.Builder createXpBankTable(Block bank) {
        return LootTable.lootTable().withPool(applyExplosionCondition(bank, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(bank)
                        .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                                .include(VPUDataComponents.STORED_XP.value())))));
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

    private LootTable.Builder createPartsTable(Block block, Block drop, List<BooleanProperty> parts) {
        LootTable.Builder table = LootTable.lootTable();
        for (BooleanProperty part : parts) {
            table.withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(applyExplosionDecay(drop, LootItem.lootTableItem(drop)))
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                            .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(part, true))));
        }
        return table;
    }
}