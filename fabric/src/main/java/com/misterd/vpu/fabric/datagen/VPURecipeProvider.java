package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.*;
import com.misterd.vpu.block.VPUCopperBlocks.CopperSlab;
import com.misterd.vpu.item.VPUItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.recipes.ShapedRecipeBuilder.shaped;
import static net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless;

public class VPURecipeProvider extends FabricRecipeProvider {
    public VPURecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    public void buildRecipes(RecipeOutput output) {
        decorations(output);
        utilities(output);
        shaped(RecipeCategory.MISC, VPUBlocks.CHARCOAL_BLOCK)
                .pattern("CCC").pattern("CCC").pattern("CCC")
                .define('C', Items.CHARCOAL)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL)).save(output);

        shapeless(RecipeCategory.MISC, Items.CHARCOAL, 9)
                .requires(VPUBlocks.CHARCOAL_BLOCK)
                .unlockedBy("has_charcoal_block", has(VPUBlocks.CHARCOAL_BLOCK)).save(output, Vanillaplusutils.id("charcoal_from_charcoal_block"));

        shapeless(RecipeCategory.MISC, VPUItems.COAL_BITS, 8)
                .requires(Items.COAL)
                .unlockedBy("has_coal", has(Items.COAL)).save(output);

        shapeless(RecipeCategory.MISC, VPUItems.CHARCOAL_BITS, 8)
                .requires(Items.CHARCOAL)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL)).save(output);

        shapeless(RecipeCategory.MISC, Items.COAL)
                .requires(VPUItems.COAL_BITS, 8)
                .unlockedBy("has_coal_bits", has(VPUItems.COAL_BITS)).save(output, Vanillaplusutils.id("coal_from_bits"));

        shapeless(RecipeCategory.MISC, Items.CHARCOAL)
                .requires(VPUItems.CHARCOAL_BITS, 8)
                .unlockedBy("has_charcoal_bits", has(VPUItems.CHARCOAL_BITS)).save(output, Vanillaplusutils.id("charcoal_from_bits"));

        shaped(RecipeCategory.MISC, VPUBlocks.KILN)
                .pattern("BBB").pattern("BFB").pattern("SSS")
                .define('B', Items.IRON_INGOT)
                .define('F', Items.FURNACE)
                .define('S', ItemTags.TERRACOTTA)
                .unlockedBy("has_furnace", has(Items.FURNACE)).save(output);

        shaped(RecipeCategory.MISC, VPUBlocks.FILTERED_HOPPER)
                .pattern("ICI")
                .pattern("IHI")
                .pattern(" I ")
                .define('I', Items.IRON_INGOT)
                .define('C', Items.COMPARATOR)
                .define('H', Items.HOPPER)
                .unlockedBy("has_hopper", has(Items.HOPPER)).save(output);

        shaped(RecipeCategory.MISC, VPUBlocks.FAST_HOPPER)
                .pattern("CDC")
                .pattern("CHC")
                .pattern(" C ")
                .define('C', Items.IRON_INGOT)
                .define('D', Items.DIAMOND)
                .define('H', VPUBlocks.FILTERED_HOPPER)
                .unlockedBy("has_filtered_hopper", has(VPUBlocks.FILTERED_HOPPER)).save(output);

        storage(VPUBlocks.IRON_CHEST, Items.CHEST, Items.IRON_INGOT, output);
        storage(VPUBlocks.EMERALD_CHEST, VPUBlocks.IRON_CHEST, Items.EMERALD, output);
        storage(VPUBlocks.DIAMOND_CHEST, VPUBlocks.EMERALD_CHEST, Items.DIAMOND, output);
        netheriteSmithing(output, VPUBlocks.DIAMOND_CHEST.asItem(), RecipeCategory.DECORATIONS, VPUBlocks.NETHERITE_CHEST.asItem());

        storage(VPUBlocks.IRON_BARREL, Items.BARREL, Items.IRON_INGOT, output);
        storage(VPUBlocks.EMERALD_BARREL, VPUBlocks.IRON_BARREL, Items.EMERALD, output);
        storage(VPUBlocks.DIAMOND_BARREL, VPUBlocks.EMERALD_BARREL, Items.DIAMOND, output);
        netheriteSmithing(output, VPUBlocks.DIAMOND_BARREL.asItem(), RecipeCategory.DECORATIONS, VPUBlocks.NETHERITE_BARREL.asItem());

        chestUpgrade(VPUItems.IRON_CHEST_UPGRADE, Items.IRON_INGOT, output);
        chestUpgrade(VPUItems.EMERALD_CHEST_UPGRADE, Items.EMERALD, output);
        chestUpgrade(VPUItems.DIAMOND_CHEST_UPGRADE, Items.DIAMOND, output);
        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(ItemTags.PLANKS),
                        Ingredient.of(Items.NETHERITE_INGOT),
                        RecipeCategory.MISC, VPUItems.NETHERITE_CHEST_UPGRADE.asItem())
                .unlocks("has_netherite_ingot", has(Items.NETHERITE_INGOT))
                .save(output, Vanillaplusutils.id("netherite_chest_upgrade_smithing"));

        sconce(VPUBlocks.SCONCE, Items.IRON_INGOT, output);
        sconce(VPUBlocks.COPPER_SCONCES.get(WeatherState.UNAFFECTED), Items.COPPER_INGOT, output);
        VPUBlocks.COPPER_SCONCES.forEach((state, sconce) -> waxed(VPUBlocks.WAXED_COPPER_SCONCES.get(state), sconce, output));

        shaped(RecipeCategory.TRANSPORTATION, VPUItems.OBSIDIAN_BOAT)
                .pattern("O O").pattern("OOO")
                .define('O', Items.OBSIDIAN)
                .unlockedBy("has_obsidian", has(Items.OBSIDIAN)).save(output);

        shapeless(RecipeCategory.TRANSPORTATION, VPUItems.OBSIDIAN_CHEST_BOAT)
                .requires(VPUItems.OBSIDIAN_BOAT).requires(Items.CHEST)
                .unlockedBy("has_obsidian_boat", has(VPUItems.OBSIDIAN_BOAT)).save(output);

        shaped(RecipeCategory.TOOLS, VPUItems.BUILDERS_TROWEL)
                .pattern("  I").pattern("SI ")
                .define('S', Items.STICK)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT)).save(output);

        shapeless(RecipeCategory.TOOLS, VPUItems.CRAFTING_TABLE_ON_A_STICK)
                .requires(Items.CRAFTING_TABLE)
                .requires(Items.STICK)
                .unlockedBy("has_crafting_table", has(Items.CRAFTING_TABLE)).save(output);

        shaped(RecipeCategory.COMBAT, VPUItems.EMERALD_SWORD)
                .pattern("E").pattern("E").pattern("S")
                .define('E', Items.EMERALD)
                .define('S', Items.STICK)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        shaped(RecipeCategory.TOOLS, VPUItems.EMERALD_PICKAXE)
                .pattern("EEE").pattern(" S ").pattern(" S ")
                .define('E', Items.EMERALD)
                .define('S', Items.STICK)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        shaped(RecipeCategory.TOOLS, VPUItems.EMERALD_AXE)
                .pattern("EE").pattern("ES").pattern(" S")
                .define('E', Items.EMERALD)
                .define('S', Items.STICK)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        shaped(RecipeCategory.TOOLS, VPUItems.EMERALD_SHOVEL)
                .pattern("E").pattern("S").pattern("S")
                .define('E', Items.EMERALD)
                .define('S', Items.STICK)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        shaped(RecipeCategory.TOOLS, VPUItems.EMERALD_HOE)
                .pattern("EE").pattern(" S").pattern(" S")
                .define('E', Items.EMERALD)
                .define('S', Items.STICK)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        shaped(RecipeCategory.COMBAT, VPUItems.EMERALD_HELMET)
                .pattern("EEE").pattern("E E")
                .define('E', Items.EMERALD)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        shaped(RecipeCategory.COMBAT, VPUItems.EMERALD_CHESTPLATE)
                .pattern("E E").pattern("EEE").pattern("EEE")
                .define('E', Items.EMERALD)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        shaped(RecipeCategory.COMBAT, VPUItems.EMERALD_LEGGINGS)
                .pattern("EEE").pattern("E E").pattern("E E")
                .define('E', Items.EMERALD)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        shaped(RecipeCategory.COMBAT, VPUItems.EMERALD_BOOTS)
                .pattern("E E").pattern("E E")
                .define('E', Items.EMERALD)
                .unlockedBy("has_emerald", has(Items.EMERALD)).save(output);

        horseArmor(Items.IRON_HORSE_ARMOR, Items.IRON_INGOT, output);
        horseArmor(Items.GOLDEN_HORSE_ARMOR, Items.GOLD_INGOT, output);
        horseArmor(VPUItems.EMERALD_HORSE_ARMOR, Items.EMERALD, output);
        horseArmor(Items.DIAMOND_HORSE_ARMOR, Items.DIAMOND, output);

        paxel(VPUItems.STONE_PAXEL, Items.STONE_AXE, Items.STONE_PICKAXE, Items.STONE_SHOVEL, output);
        paxel(VPUItems.IRON_PAXEL, Items.IRON_AXE, Items.IRON_PICKAXE, Items.IRON_SHOVEL, output);
        paxel(VPUItems.EMERALD_PAXEL, VPUItems.EMERALD_AXE, VPUItems.EMERALD_PICKAXE, VPUItems.EMERALD_SHOVEL, output);
        paxel(VPUItems.DIAMOND_PAXEL, Items.DIAMOND_AXE, Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL, output);
        paxel(VPUItems.NETHERITE_PAXEL, Items.NETHERITE_AXE, Items.NETHERITE_PICKAXE, Items.NETHERITE_SHOVEL, output);

        VPUBlocks.WOOD_VERTICAL_SLABS.forEach((slab, fullBlock) -> verticalSlab(slab, fullBlock, output));
        VPUBlocks.STONE_VERTICAL_SLABS.forEach((slab, fullBlock) -> cuttableVerticalSlab(slab, fullBlock, output));
        copperVerticalSlabs(output);
        VPUBlocks.WOOD_WALLS.forEach((wall, planks) -> woodWall(wall, planks, output));

        shaped(RecipeCategory.DECORATIONS, VPUGlassBlocks.TINTED_GLASS_PANE, 16)
                .pattern("GGG").pattern("GGG")
                .define('G', Items.TINTED_GLASS)
                .unlockedBy("has_tinted_glass", has(Items.TINTED_GLASS)).save(output);
    }

    private static void copperVerticalSlabs(RecipeOutput output) {
        for (CopperSlab copper : VPUCopperBlocks.VERTICAL_SLABS) {
            cuttableVerticalSlab(copper.slab(), copper.fullBlock(), output);
            cuttableVerticalSlab(copper.waxedSlab(), copper.waxedFullBlock(), output);
            shapeless(RecipeCategory.BUILDING_BLOCKS, copper.waxedSlab())
                    .requires(copper.slab()).requires(Items.HONEYCOMB)
                    .unlockedBy(getHasName(copper.slab()), has(copper.slab()))
                    .save(output, Vanillaplusutils.id(getItemName(copper.waxedSlab()) + "_from_honeycomb"));
        }

        for (int i = 0; i < VPUCopperBlocks.COPPER_VERTICAL_SLABS.size(); i++) {
            CopperSlab copper = VPUCopperBlocks.COPPER_VERTICAL_SLABS.get(i);
            CopperSlab cutCopper = VPUCopperBlocks.CUT_COPPER_VERTICAL_SLABS.get(i);
            stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, cutCopper.slab(), copper.fullBlock(), 8);
            stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, cutCopper.waxedSlab(), copper.waxedFullBlock(), 8);
        }
    }

    private static void storage(ItemLike storage, ItemLike previous, ItemLike material, RecipeOutput output) {
        shaped(RecipeCategory.DECORATIONS, storage)
                .pattern("MMM").pattern("MPM").pattern("MMM")
                .define('M', material)
                .define('P', previous)
                .unlockedBy(getHasName(previous), has(previous)).save(output);
    }

    private static void chestUpgrade(ItemLike upgrade, ItemLike material, RecipeOutput output) {
        shaped(RecipeCategory.MISC, upgrade)
                .pattern("MMM").pattern("MPM").pattern("MMM")
                .define('M', material)
                .define('P', ItemTags.PLANKS)
                .unlockedBy(getHasName(material), has(material)).save(output);
    }

    private static void sconce(ItemLike sconce, ItemLike ingot, RecipeOutput output) {
        shaped(RecipeCategory.DECORATIONS, sconce, 4)
                .pattern("NIN").pattern(" I ")
                .define('N', Items.IRON_NUGGET)
                .define('I', ingot)
                .unlockedBy(getHasName(ingot), has(ingot)).save(output);
    }

    private static void decorations(RecipeOutput output) {
        shaped(RecipeCategory.DECORATIONS, VPUDecorBlocks.ROPE, 3)
                .pattern("S").pattern("S").pattern("S")
                .define('S', Items.STRING)
                .unlockedBy("has_string", has(Items.STRING)).save(output);

        brazier(VPUDecorBlocks.BRAZIER, Items.IRON_INGOT, output);
        brazier(VPUDecorBlocks.COPPER_BRAZIERS.get(WeatherState.UNAFFECTED), Items.COPPER_INGOT, output);
        VPUDecorBlocks.COPPER_BRAZIERS.forEach((state, brazier) -> waxed(VPUDecorBlocks.WAXED_COPPER_BRAZIERS.get(state), brazier, output));
    }

    private static void brazier(ItemLike brazier, ItemLike ingot, RecipeOutput output) {
        shaped(RecipeCategory.DECORATIONS, brazier)
                .pattern("ICI").pattern("III").pattern("N N")
                .define('I', ingot)
                .define('C', ItemTags.COALS)
                .define('N', Items.IRON_NUGGET)
                .unlockedBy(getHasName(ingot), has(ingot)).save(output);
    }

    private static void waxed(ItemLike waxed, ItemLike unwaxed, RecipeOutput output) {
        shapeless(RecipeCategory.DECORATIONS, waxed)
                .requires(unwaxed).requires(Items.HONEYCOMB)
                .unlockedBy(getHasName(unwaxed), has(unwaxed)).save(output);
    }

    private static void paxel(ItemLike paxel, ItemLike axe, ItemLike pickaxe, ItemLike shovel, RecipeOutput output) {
        shaped(RecipeCategory.TOOLS, paxel)
                .pattern("ASP")
                .pattern(" T ")
                .pattern(" T ")
                .define('A', axe)
                .define('P', pickaxe)
                .define('S', shovel)
                .define('T', Items.STICK)
                .unlockedBy(getHasName(pickaxe), has(pickaxe)).save(output);
    }

    private static void horseArmor(ItemLike armor, ItemLike material, RecipeOutput output) {
        shaped(RecipeCategory.COMBAT, armor)
                .pattern("M M").pattern("MMM").pattern("M M")
                .define('M', material)
                .unlockedBy(getHasName(material), has(material)).save(output, Vanillaplusutils.id(getItemName(armor)));
    }

    private static void verticalSlab(ItemLike slab, ItemLike fullBlock, RecipeOutput output) {
        shaped(RecipeCategory.BUILDING_BLOCKS, slab, 6)
                .pattern("#").pattern("#").pattern("#")
                .define('#', fullBlock)
                .unlockedBy(getHasName(fullBlock), has(fullBlock)).save(output);
    }

    private static void cuttableVerticalSlab(ItemLike slab, ItemLike fullBlock, RecipeOutput output) {
        verticalSlab(slab, fullBlock, output);
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, slab, fullBlock, 2);
    }

    private static void woodWall(ItemLike wall, ItemLike planks, RecipeOutput output) {
        shaped(RecipeCategory.BUILDING_BLOCKS, wall, 4)
                .pattern(" # ").pattern("###")
                .define('#', planks)
                .unlockedBy(getHasName(planks), has(planks)).save(output);
    }

    private static void utilities(RecipeOutput output) {
        shaped(RecipeCategory.REDSTONE, VPUUtilityBlocks.REDSTONE_COG, 4)
                .pattern("SRS").pattern("RBR").pattern("SRS")
                .define('S', Items.SMOOTH_STONE)
                .define('R', Items.REDSTONE)
                .define('B', Items.REDSTONE_BLOCK)
                .unlockedBy("has_redstone", has(Items.REDSTONE)).save(output);

        shaped(RecipeCategory.REDSTONE, VPUUtilityBlocks.REDSTONE_CLOCK)
                .pattern("SRS").pattern("RCR").pattern("SRS")
                .define('S', Items.SMOOTH_STONE)
                .define('R', Items.REDSTONE)
                .define('C', Items.CLOCK)
                .unlockedBy("has_redstone", has(Items.REDSTONE)).save(output);

        shaped(RecipeCategory.DECORATIONS, VPUUtilityBlocks.XP_BANK)
                .pattern("BBB").pattern("BGB").pattern("BBB")
                .define('B', Items.IRON_BARS)
                .define('G', Items.GLASS_BOTTLE)
                .unlockedBy("has_iron_bars", has(Items.IRON_BARS)).save(output);
    }

    @Override
    public String getName() {
        return Vanillaplusutils.MOD_ID;
    }
}