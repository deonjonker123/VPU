package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.*;
import com.misterd.vpu.Vanillaplusutils;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class VPUBlocks {
    public static final Map<DeferredBlock, Block> WOOD_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, Block> STONE_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, Block> WOOL_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, Block> WOOD_WALLS = new LinkedHashMap<>();

    private static final List<DyeColor> COLOR_ORDER = List.of(
            DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK,
            DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW,
            DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE,
            DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK
    );

    public static final DeferredBlock CHARCOAL_BLOCK = Vanillaplusutils.blocks.register("charcoal_block", Block::new,
                    p -> p.strength(3F, 6F).sound(BlockSoundSets.STONE).requiresCorrectToolForDrops())
            .withDefaultItem(p -> p.cookingFuel(ContextIntProviders.COOKING_TIME_COAL_BLOCK))
            .asDeferredBlock();

    public static final DeferredBlock SCONCE = registerBlock("sconce",
            p -> new SconceBlock(p.strength(2F, 6F).sound(BlockSoundSets.METAL).noOcclusion().pushReaction(PushReaction.POPPED)));

    public static final Map<WeatherState, DeferredBlock> COPPER_SCONCES = registerCopperSconces("", WeatheringSconceBlock::new);
    public static final Map<WeatherState, DeferredBlock> WAXED_COPPER_SCONCES = registerCopperSconces("waxed_", (state, p) -> new SconceBlock(p));

    public static final DeferredBlock KILN = registerBlock("kiln",
            p -> new KilnBlock(p.strength(3F, 6F).sound(BlockSoundSets.STONE).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(KilnBlock.LIT) ? 13 : 0)));

    public static final DeferredBlock FILTERED_HOPPER = registerBlock("filtered_hopper",
            p -> new FilteredHopperBlock(p.strength(3F, 4.8F).sound(BlockSoundSets.METAL).requiresCorrectToolForDrops().noOcclusion()));

    public static final DeferredBlock ACACIA_VERTICAL_SLAB = registerWoodSlab("acacia_vertical_slab", Blocks.ACACIA_PLANKS);
    public static final DeferredBlock BAMBOO_VERTICAL_SLAB = registerWoodSlab("bamboo_vertical_slab", Blocks.BAMBOO_PLANKS);
    public static final DeferredBlock BAMBOO_MOSAIC_VERTICAL_SLAB = registerWoodSlab("bamboo_mosaic_vertical_slab", Blocks.BAMBOO_MOSAIC);
    public static final DeferredBlock BIRCH_VERTICAL_SLAB = registerWoodSlab("birch_vertical_slab", Blocks.BIRCH_PLANKS);
    public static final DeferredBlock CHERRY_VERTICAL_SLAB = registerWoodSlab("cherry_vertical_slab", Blocks.CHERRY_PLANKS);
    public static final DeferredBlock CRIMSON_VERTICAL_SLAB = registerWoodSlab("crimson_vertical_slab", Blocks.CRIMSON_PLANKS);
    public static final DeferredBlock DARK_OAK_VERTICAL_SLAB = registerWoodSlab("dark_oak_vertical_slab", Blocks.DARK_OAK_PLANKS);
    public static final DeferredBlock JUNGLE_VERTICAL_SLAB = registerWoodSlab("jungle_vertical_slab", Blocks.JUNGLE_PLANKS);
    public static final DeferredBlock MANGROVE_VERTICAL_SLAB = registerWoodSlab("mangrove_vertical_slab", Blocks.MANGROVE_PLANKS);
    public static final DeferredBlock OAK_VERTICAL_SLAB = registerWoodSlab("oak_vertical_slab", Blocks.OAK_PLANKS);
    public static final DeferredBlock PALE_OAK_VERTICAL_SLAB = registerWoodSlab("pale_oak_vertical_slab", Blocks.PALE_OAK_PLANKS);
    public static final DeferredBlock POPLAR_VERTICAL_SLAB = registerWoodSlab("poplar_vertical_slab", Blocks.POPLAR_PLANKS);
    public static final DeferredBlock SPRUCE_VERTICAL_SLAB = registerWoodSlab("spruce_vertical_slab", Blocks.SPRUCE_PLANKS);
    public static final DeferredBlock WARPED_VERTICAL_SLAB = registerWoodSlab("warped_vertical_slab", Blocks.WARPED_PLANKS);

    public static final DeferredBlock STONE_VERTICAL_SLAB = registerVerticalSlab("stone_vertical_slab", Blocks.STONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock SMOOTH_STONE_VERTICAL_SLAB = registerVerticalSlab("smooth_stone_vertical_slab", Blocks.SMOOTH_STONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock COBBLESTONE_VERTICAL_SLAB = registerVerticalSlab("cobblestone_vertical_slab", Blocks.COBBLESTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock MOSSY_COBBLESTONE_VERTICAL_SLAB = registerVerticalSlab("mossy_cobblestone_vertical_slab", Blocks.MOSSY_COBBLESTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock STONE_BRICK_VERTICAL_SLAB = registerVerticalSlab("stone_brick_vertical_slab", Blocks.STONE_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock MOSSY_STONE_BRICK_VERTICAL_SLAB = registerVerticalSlab("mossy_stone_brick_vertical_slab", Blocks.MOSSY_STONE_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock GRANITE_VERTICAL_SLAB = registerVerticalSlab("granite_vertical_slab", Blocks.GRANITE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_GRANITE_VERTICAL_SLAB = registerVerticalSlab("polished_granite_vertical_slab", Blocks.POLISHED_GRANITE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock DIORITE_VERTICAL_SLAB = registerVerticalSlab("diorite_vertical_slab", Blocks.DIORITE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_DIORITE_VERTICAL_SLAB = registerVerticalSlab("polished_diorite_vertical_slab", Blocks.POLISHED_DIORITE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock ANDESITE_VERTICAL_SLAB = registerVerticalSlab("andesite_vertical_slab", Blocks.ANDESITE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_ANDESITE_VERTICAL_SLAB = registerVerticalSlab("polished_andesite_vertical_slab", Blocks.POLISHED_ANDESITE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock COBBLED_DEEPSLATE_VERTICAL_SLAB = registerVerticalSlab("cobbled_deepslate_vertical_slab", Blocks.COBBLED_DEEPSLATE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_DEEPSLATE_VERTICAL_SLAB = registerVerticalSlab("polished_deepslate_vertical_slab", Blocks.POLISHED_DEEPSLATE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock DEEPSLATE_BRICK_VERTICAL_SLAB = registerVerticalSlab("deepslate_brick_vertical_slab", Blocks.DEEPSLATE_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock DEEPSLATE_TILE_VERTICAL_SLAB = registerVerticalSlab("deepslate_tile_vertical_slab", Blocks.DEEPSLATE_TILES, STONE_VERTICAL_SLABS);
    public static final DeferredBlock TUFF_VERTICAL_SLAB = registerVerticalSlab("tuff_vertical_slab", Blocks.TUFF, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_TUFF_VERTICAL_SLAB = registerVerticalSlab("polished_tuff_vertical_slab", Blocks.POLISHED_TUFF, STONE_VERTICAL_SLABS);
    public static final DeferredBlock TUFF_BRICK_VERTICAL_SLAB = registerVerticalSlab("tuff_brick_vertical_slab", Blocks.TUFF_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock BRICK_VERTICAL_SLAB = registerVerticalSlab("brick_vertical_slab", Blocks.BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock MUD_BRICK_VERTICAL_SLAB = registerVerticalSlab("mud_brick_vertical_slab", Blocks.MUD_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock SANDSTONE_VERTICAL_SLAB = registerVerticalSlab("sandstone_vertical_slab", Blocks.SANDSTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock CUT_SANDSTONE_VERTICAL_SLAB = registerVerticalSlab("cut_sandstone_vertical_slab", Blocks.CUT_SANDSTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock SMOOTH_SANDSTONE_VERTICAL_SLAB = registerVerticalSlab("smooth_sandstone_vertical_slab", Blocks.SMOOTH_SANDSTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock RED_SANDSTONE_VERTICAL_SLAB = registerVerticalSlab("red_sandstone_vertical_slab", Blocks.RED_SANDSTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock CUT_RED_SANDSTONE_VERTICAL_SLAB = registerVerticalSlab("cut_red_sandstone_vertical_slab", Blocks.CUT_RED_SANDSTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock SMOOTH_RED_SANDSTONE_VERTICAL_SLAB = registerVerticalSlab("smooth_red_sandstone_vertical_slab", Blocks.SMOOTH_RED_SANDSTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock PRISMARINE_VERTICAL_SLAB = registerVerticalSlab("prismarine_vertical_slab", Blocks.PRISMARINE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock PRISMARINE_BRICK_VERTICAL_SLAB = registerVerticalSlab("prismarine_brick_vertical_slab", Blocks.PRISMARINE_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock DARK_PRISMARINE_VERTICAL_SLAB = registerVerticalSlab("dark_prismarine_vertical_slab", Blocks.DARK_PRISMARINE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock NETHER_BRICK_VERTICAL_SLAB = registerVerticalSlab("nether_brick_vertical_slab", Blocks.NETHER_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock RED_NETHER_BRICK_VERTICAL_SLAB = registerVerticalSlab("red_nether_brick_vertical_slab", Blocks.RED_NETHER_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock BLACKSTONE_VERTICAL_SLAB = registerVerticalSlab("blackstone_vertical_slab", Blocks.BLACKSTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_BLACKSTONE_VERTICAL_SLAB = registerVerticalSlab("polished_blackstone_vertical_slab", Blocks.POLISHED_BLACKSTONE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB = registerVerticalSlab("polished_blackstone_brick_vertical_slab", Blocks.POLISHED_BLACKSTONE_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock END_STONE_BRICK_VERTICAL_SLAB = registerVerticalSlab("end_stone_brick_vertical_slab", Blocks.END_STONE_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock PURPUR_VERTICAL_SLAB = registerVerticalSlab("purpur_vertical_slab", Blocks.PURPUR_BLOCK, STONE_VERTICAL_SLABS);
    public static final DeferredBlock QUARTZ_VERTICAL_SLAB = registerVerticalSlab("quartz_vertical_slab", Blocks.QUARTZ_BLOCK, STONE_VERTICAL_SLABS);
    public static final DeferredBlock SMOOTH_QUARTZ_VERTICAL_SLAB = registerVerticalSlab("smooth_quartz_vertical_slab", Blocks.SMOOTH_QUARTZ, STONE_VERTICAL_SLABS);
    public static final DeferredBlock SULFUR_VERTICAL_SLAB = registerVerticalSlab("sulfur_vertical_slab", Blocks.SULFUR, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_SULFUR_VERTICAL_SLAB = registerVerticalSlab("polished_sulfur_vertical_slab", Blocks.POLISHED_SULFUR, STONE_VERTICAL_SLABS);
    public static final DeferredBlock SULFUR_BRICK_VERTICAL_SLAB = registerVerticalSlab("sulfur_brick_vertical_slab", Blocks.SULFUR_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock CINNABAR_VERTICAL_SLAB = registerVerticalSlab("cinnabar_vertical_slab", Blocks.CINNABAR, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_CINNABAR_VERTICAL_SLAB = registerVerticalSlab("polished_cinnabar_vertical_slab", Blocks.POLISHED_CINNABAR, STONE_VERTICAL_SLABS);
    public static final DeferredBlock CINNABAR_BRICK_VERTICAL_SLAB = registerVerticalSlab("cinnabar_brick_vertical_slab", Blocks.CINNABAR_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock CALCITE_VERTICAL_SLAB = registerVerticalSlab("calcite_vertical_slab", Blocks.CALCITE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_CALCITE_VERTICAL_SLAB = registerVerticalSlab("polished_calcite_vertical_slab", Blocks.POLISHED_CALCITE, STONE_VERTICAL_SLABS);
    public static final DeferredBlock POLISHED_CALCITE_BRICK_VERTICAL_SLAB = registerVerticalSlab("polished_calcite_brick_vertical_slab", Blocks.POLISHED_CALCITE_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock PACKED_ICE_BRICK_VERTICAL_SLAB = registerVerticalSlab("packed_ice_brick_vertical_slab", Blocks.PACKED_ICE_BRICKS, STONE_VERTICAL_SLABS);
    public static final DeferredBlock SNOW_BRICK_VERTICAL_SLAB = registerVerticalSlab("snow_brick_vertical_slab", Blocks.SNOW_BRICKS, STONE_VERTICAL_SLABS);

    public static final DeferredBlock ACACIA_WALL = registerWoodWall("acacia_wall", Blocks.ACACIA_PLANKS);
    public static final DeferredBlock BAMBOO_WALL = registerWoodWall("bamboo_wall", Blocks.BAMBOO_PLANKS);
    public static final DeferredBlock BIRCH_WALL = registerWoodWall("birch_wall", Blocks.BIRCH_PLANKS);
    public static final DeferredBlock CHERRY_WALL = registerWoodWall("cherry_wall", Blocks.CHERRY_PLANKS);
    public static final DeferredBlock CRIMSON_WALL = registerWoodWall("crimson_wall", Blocks.CRIMSON_PLANKS);
    public static final DeferredBlock DARK_OAK_WALL = registerWoodWall("dark_oak_wall", Blocks.DARK_OAK_PLANKS);
    public static final DeferredBlock JUNGLE_WALL = registerWoodWall("jungle_wall", Blocks.JUNGLE_PLANKS);
    public static final DeferredBlock MANGROVE_WALL = registerWoodWall("mangrove_wall", Blocks.MANGROVE_PLANKS);
    public static final DeferredBlock OAK_WALL = registerWoodWall("oak_wall", Blocks.OAK_PLANKS);
    public static final DeferredBlock PALE_OAK_WALL = registerWoodWall("pale_oak_wall", Blocks.PALE_OAK_PLANKS);
    public static final DeferredBlock POPLAR_WALL = registerWoodWall("poplar_wall", Blocks.POPLAR_PLANKS);
    public static final DeferredBlock SPRUCE_WALL = registerWoodWall("spruce_wall", Blocks.SPRUCE_PLANKS);
    public static final DeferredBlock WARPED_WALL = registerWoodWall("warped_wall", Blocks.WARPED_PLANKS);

    static DeferredBlock registerBlock(String name, Function<BlockBehaviour.Properties, Block> function) {
        return Vanillaplusutils.blocks.register(name, function, p -> p).withDefaultItem().asDeferredBlock();
    }

    static DeferredBlock registerCopy(String name, Function<BlockBehaviour.Properties, Block> function, Supplier<? extends Block> original) {
        return Vanillaplusutils.blocks.register(name, function, p -> BlockBehaviour.Properties.ofFullCopy(original.get())).withDefaultItem().asDeferredBlock();
    }

    static DeferredBlock registerFuel(String name, Function<BlockBehaviour.Properties, Block> function, Supplier<? extends Block> original, ResourceKey<ContextIntProvider> burnTime) {
        return Vanillaplusutils.blocks.register(name, function, p -> BlockBehaviour.Properties.ofFullCopy(original.get()))
                .withDefaultItem(p -> p.cookingFuel(burnTime))
                .asDeferredBlock();
    }

    static boolean isFireproof(Block planks) {
        return planks == Blocks.CRIMSON_PLANKS || planks == Blocks.WARPED_PLANKS;
    }

    private static Map<WeatherState, DeferredBlock> registerCopperSconces(String prefix, BiFunction<WeatherState, BlockBehaviour.Properties, Block> factory) {
        Map<WeatherState, DeferredBlock> sconces = new EnumMap<>(WeatherState.class);
        for (WeatherState state : WeatherState.values()) {
            String age = state == WeatherState.UNAFFECTED ? "" : state.getSerializedName() + "_";
            sconces.put(state, registerBlock(prefix + age + "copper_sconce",
                    p -> factory.apply(state, p.strength(2F, 6F).sound(BlockSoundSets.COPPER).noOcclusion().pushReaction(PushReaction.POPPED))));
        }
        return sconces;
    }

    private static DeferredBlock registerVerticalSlab(String name, Block fullBlock, Map<DeferredBlock, Block> slabs) {
        DeferredBlock slab = registerCopy(name, VerticalSlabBlock::new, () -> fullBlock);
        slabs.put(slab, fullBlock);
        return slab;
    }

    private static DeferredBlock registerWoodSlab(String name, Block planks) {
        DeferredBlock slab = registerWood(name, VerticalSlabBlock::new, planks, ContextIntProviders.COOKING_TIME_WOOD_SLABS);
        WOOD_VERTICAL_SLABS.put(slab, planks);
        return slab;
    }

    private static DeferredBlock registerWoodWall(String name, Block planks) {
        DeferredBlock wall = registerWood(name, p -> new WallBlock(p.forceSolidOn()), planks, ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
        WOOD_WALLS.put(wall, planks);
        return wall;
    }

    private static DeferredBlock registerWood(String name, Function<BlockBehaviour.Properties, Block> function, Block planks, ResourceKey<ContextIntProvider> burnTime) {
        return isFireproof(planks) ? registerCopy(name, function, () -> planks) : registerFuel(name, function, () -> planks, burnTime);
    }

    private static void registerColoredSlabs() {
        for (DyeColor color : COLOR_ORDER) {
            Block wool = Blocks.WOOL.pick(color);
            DeferredBlock slab = registerFuel(color.getName() + "_wool_vertical_slab", VerticalSlabBlock::new, () -> wool, ContextIntProviders.COOKING_TIME_WOOL_SLABS);
            WOOL_VERTICAL_SLABS.put(slab, wool);
        }
        for (DyeColor color : COLOR_ORDER) {
            registerVerticalSlab(color.getName() + "_concrete_vertical_slab", Blocks.CONCRETE.pick(color), STONE_VERTICAL_SLABS);
        }
    }

    public static void register() {
        registerColoredSlabs();
        VPUCarpetBlocks.register();
        VPUDecorBlocks.register();
        VPUUtilityBlocks.register();
        VPUShulkerBlocks.register();
    }
}