package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.*;
import com.misterd.vpu.block.VPUCopperBlocks.CopperSlab;
import com.misterd.vpu.item.VPUItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.TransmuteRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;

import java.util.concurrent.CompletableFuture;

public class VPURecipeProvider extends FabricRecipeProvider {
    public VPURecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new Recipes(recipes, advancements);
    }

    @Override
    public String getName() {
        return Vanillaplusutils.MOD_ID;
    }

    static ResourceKey<Recipe<?>> key(String name) {
        return ResourceKey.create(Registries.RECIPE, Vanillaplusutils.id(name));
    }

    private static class Recipes extends RecipeProvider {
        private Recipes(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
            super(recipes, advancements);
        }

        @Override
        public void buildRecipes() {
            decorations();
            utilities();
            shaped(RecipeCategory.MISC, VPUBlocks.CHARCOAL_BLOCK)
                    .pattern("CCC").pattern("CCC").pattern("CCC")
                    .define('C', Items.CHARCOAL)
                    .unlockedBy("has_charcoal", has(Items.CHARCOAL)).save(output);

            shapeless(RecipeCategory.MISC, Items.CHARCOAL, 9)
                    .requires(VPUBlocks.CHARCOAL_BLOCK)
                    .unlockedBy("has_charcoal_block", has(VPUBlocks.CHARCOAL_BLOCK)).save(output, key("charcoal_from_charcoal_block"));

            shapeless(RecipeCategory.MISC, VPUItems.COAL_BITS, 8)
                    .requires(Items.COAL)
                    .unlockedBy("has_coal", has(Items.COAL)).save(output);

            shapeless(RecipeCategory.MISC, VPUItems.CHARCOAL_BITS, 8)
                    .requires(Items.CHARCOAL)
                    .unlockedBy("has_charcoal", has(Items.CHARCOAL)).save(output);

            shapeless(RecipeCategory.MISC, Items.COAL)
                    .requires(VPUItems.COAL_BITS, 8)
                    .unlockedBy("has_coal_bits", has(VPUItems.COAL_BITS)).save(output, key("coal_from_bits"));

            shapeless(RecipeCategory.MISC, Items.CHARCOAL)
                    .requires(VPUItems.CHARCOAL_BITS, 8)
                    .unlockedBy("has_charcoal_bits", has(VPUItems.CHARCOAL_BITS)).save(output, key("charcoal_from_bits"));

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

            sconce(VPUBlocks.SCONCE, Items.IRON_INGOT);
            sconce(VPUBlocks.COPPER_SCONCES.get(WeatherState.UNAFFECTED), Items.COPPER_INGOT);
            VPUBlocks.COPPER_SCONCES.forEach((state, sconce) -> waxed(VPUBlocks.WAXED_COPPER_SCONCES.get(state), sconce));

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

            shaped(RecipeCategory.COMBAT, VPUItems.EMERALD_SPEAR)
                    .pattern("  E").pattern(" S ").pattern("S  ")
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

            horseArmor(Items.COPPER_HORSE_ARMOR, Items.COPPER_INGOT);
            horseArmor(Items.IRON_HORSE_ARMOR, Items.IRON_INGOT);
            horseArmor(Items.GOLDEN_HORSE_ARMOR, Items.GOLD_INGOT);
            horseArmor(VPUItems.EMERALD_HORSE_ARMOR, Items.EMERALD);
            horseArmor(Items.DIAMOND_HORSE_ARMOR, Items.DIAMOND);

            nautilusArmor(Items.COPPER_NAUTILUS_ARMOR, Items.COPPER_INGOT);
            nautilusArmor(Items.IRON_NAUTILUS_ARMOR, Items.IRON_INGOT);
            nautilusArmor(Items.GOLDEN_NAUTILUS_ARMOR, Items.GOLD_INGOT);
            nautilusArmor(VPUItems.EMERALD_NAUTILUS_ARMOR, Items.EMERALD);
            nautilusArmor(Items.DIAMOND_NAUTILUS_ARMOR, Items.DIAMOND);

            paxel(VPUItems.STONE_PAXEL, Items.STONE_AXE, Items.STONE_PICKAXE, Items.STONE_SHOVEL);
            paxel(VPUItems.IRON_PAXEL, Items.IRON_AXE, Items.IRON_PICKAXE, Items.IRON_SHOVEL);
            paxel(VPUItems.EMERALD_PAXEL, VPUItems.EMERALD_AXE, VPUItems.EMERALD_PICKAXE, VPUItems.EMERALD_SHOVEL);
            paxel(VPUItems.DIAMOND_PAXEL, Items.DIAMOND_AXE, Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL);
            paxel(VPUItems.NETHERITE_PAXEL, Items.NETHERITE_AXE, Items.NETHERITE_PICKAXE, Items.NETHERITE_SHOVEL);

            VPUBlocks.WOOD_VERTICAL_SLABS.forEach((slab, fullBlock) -> verticalSlab(slab, fullBlock));
            VPUBlocks.WOOL_VERTICAL_SLABS.forEach((slab, fullBlock) -> verticalSlab(slab, fullBlock));
            VPUBlocks.STONE_VERTICAL_SLABS.forEach((slab, fullBlock) -> {
                if (fullBlock == Blocks.SNOW_BRICKS) verticalSlab(slab, fullBlock);
                else cuttableVerticalSlab(slab, fullBlock);
            });
            copperVerticalSlabs();
            VPUBlocks.WOOD_WALLS.forEach((wall, planks) -> woodWall(wall, planks));

            shaped(RecipeCategory.DECORATIONS, VPUGlassBlocks.TINTED_GLASS_PANE, 16)
                    .pattern("GGG").pattern("GGG")
                    .define('G', Items.TINTED_GLASS)
                    .unlockedBy("has_tinted_glass", has(Items.TINTED_GLASS)).save(output);
        }

        private void copperVerticalSlabs() {
            for (CopperSlab copper : VPUCopperBlocks.VERTICAL_SLABS) {
                cuttableVerticalSlab(copper.slab(), copper.fullBlock());
                cuttableVerticalSlab(copper.waxedSlab(), copper.waxedFullBlock());
                shapeless(RecipeCategory.BUILDING_BLOCKS, copper.waxedSlab())
                        .requires(copper.slab()).requires(Items.HONEYCOMB)
                        .unlockedBy(getHasName(copper.slab()), has(copper.slab()))
                        .save(output, key(getItemName(copper.waxedSlab()) + "_from_honeycomb"));
            }

            for (int i = 0; i < VPUCopperBlocks.COPPER_VERTICAL_SLABS.size(); i++) {
                CopperSlab copper = VPUCopperBlocks.COPPER_VERTICAL_SLABS.get(i);
                CopperSlab cutCopper = VPUCopperBlocks.CUT_COPPER_VERTICAL_SLABS.get(i);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, cutCopper.slab(), copper.fullBlock(), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, cutCopper.waxedSlab(), copper.waxedFullBlock(), 8);
            }
        }

        private void storage(ItemLike storage, ItemLike previous, ItemLike material) {
            shaped(RecipeCategory.DECORATIONS, storage)
                    .pattern("MMM").pattern("MPM").pattern("MMM")
                    .define('M', material)
                    .define('P', previous)
                    .unlockedBy(getHasName(previous), has(previous)).save(output);
        }

        private void sconce(ItemLike sconce, ItemLike ingot) {
            shaped(RecipeCategory.DECORATIONS, sconce, 4)
                    .pattern("NIN").pattern(" I ")
                    .define('N', Items.IRON_NUGGET)
                    .define('I', ingot)
                    .unlockedBy(getHasName(ingot), has(ingot)).save(output);
        }

        private void decorations() {
            shaped(RecipeCategory.DECORATIONS, VPUDecorBlocks.ROPE, 3)
                    .pattern("S").pattern("S").pattern("S")
                    .define('S', Items.STRING)
                    .unlockedBy("has_string", has(Items.STRING)).save(output);

            brazier(VPUDecorBlocks.BRAZIER, Items.IRON_INGOT);
            brazier(VPUDecorBlocks.COPPER_BRAZIERS.get(WeatherState.UNAFFECTED), Items.COPPER_INGOT);
            VPUDecorBlocks.COPPER_BRAZIERS.forEach((state, brazier) -> waxed(VPUDecorBlocks.WAXED_COPPER_BRAZIERS.get(state), brazier));
        }

        private void brazier(ItemLike brazier, ItemLike ingot) {
            shaped(RecipeCategory.DECORATIONS, brazier)
                    .pattern("ICI").pattern("III").pattern("N N")
                    .define('I', ingot)
                    .define('C', ItemTags.COALS)
                    .define('N', Items.IRON_NUGGET)
                    .unlockedBy(getHasName(ingot), has(ingot)).save(output);
        }

        private void waxed(ItemLike waxed, ItemLike unwaxed) {
            shapeless(RecipeCategory.DECORATIONS, waxed)
                    .requires(unwaxed).requires(Items.HONEYCOMB)
                    .unlockedBy(getHasName(unwaxed), has(unwaxed)).save(output);
        }

        private void paxel(ItemLike paxel, ItemLike axe, ItemLike pickaxe, ItemLike shovel) {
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

        private void horseArmor(ItemLike armor, ItemLike material) {
            shaped(RecipeCategory.COMBAT, armor)
                    .pattern("M M").pattern("MMM").pattern("M M")
                    .define('M', material)
                    .unlockedBy(getHasName(material), has(material)).save(output, key(getItemName(armor)));
        }

        private void nautilusArmor(ItemLike armor, ItemLike material) {
            shaped(RecipeCategory.COMBAT, armor)
                    .pattern("M M").pattern("MNM").pattern("M M")
                    .define('M', material)
                    .define('N', Items.NAUTILUS_SHELL)
                    .unlockedBy(getHasName(material), has(material)).save(output, key(getItemName(armor)));
        }

        private void verticalSlab(ItemLike slab, ItemLike fullBlock) {
            shaped(RecipeCategory.BUILDING_BLOCKS, slab, 6)
                    .pattern("#").pattern("#").pattern("#")
                    .define('#', fullBlock)
                    .unlockedBy(getHasName(fullBlock), has(fullBlock)).save(output);
        }

        private void cuttableVerticalSlab(ItemLike slab, ItemLike fullBlock) {
            verticalSlab(slab, fullBlock);
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, slab, fullBlock, 2);
        }

        private void woodWall(ItemLike wall, ItemLike planks) {
            shaped(RecipeCategory.BUILDING_BLOCKS, wall, 4)
                    .pattern(" # ").pattern("###")
                    .define('#', planks)
                    .unlockedBy(getHasName(planks), has(planks)).save(output);
        }

        private void shulkerBoxDyeing() {
            Ingredient boxes = Ingredient.of(VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.keySet().stream().map(ItemLike::asItem));
            for (DyeColor color : DyeColor.values()) {
                Item dye = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(color.getName() + "_dye"));
                Item box = VPUShulkerBlocks.byColor(color).asItem();
                TransmuteRecipeBuilder.transmute(RecipeCategory.DECORATIONS, boxes, Ingredient.of(dye), box)
                        .group("reinforced_shulker_box_dye")
                        .unlockedBy("has_reinforced_shulker_box", has(VPUShulkerBlocks.REINFORCED_SHULKER_BOX))
                        .save(output, key("dye_" + getItemName(box)));
            }
        }

        private void utilities() {
            VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.forEach((box, vanillaBox) -> storage(box, vanillaBox, Items.IRON_INGOT));
            shulkerBoxDyeing();

            shaped(RecipeCategory.REDSTONE, VPUUtilityBlocks.REDSTONE_COG, 4)
                    .pattern("SRS").pattern("RBR").pattern("SRS")
                    .define('S', Items.SMOOTH_STONE)
                    .define('R', Items.REDSTONE)
                    .define('B', Items.REDSTONE_BLOCK)
                    .unlockedBy("has_redstone", has(Items.REDSTONE)).save(output);
        }
    }
}
