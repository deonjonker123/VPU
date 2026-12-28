package com.misterd.vpu.block;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.custom.*;
import com.misterd.vpu.util.ChestTier;
import com.misterd.vpu.util.EffigyType;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public class VPUBlocks {
    public static final Map<DeferredBlock, Block> WOOD_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, Block> STONE_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, Block> WOOD_WALLS = new LinkedHashMap<>();
    public static final Map<EffigyType, DeferredBlock> EFFIGIES = new LinkedHashMap<>();
    public static final Map<ChestTier, DeferredBlock> CHESTS = new LinkedHashMap<>();
    public static final Map<ChestTier, DeferredBlock> BARRELS = new LinkedHashMap<>();

    public static final DeferredBlock CHARCOAL_BLOCK = registerBlock("charcoal_block",
            p -> new Block(p.strength(3F, 6F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredBlock SCONCE = registerBlock("sconce",
            p -> new SconceBlock(p.strength(2F, 6F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.DESTROY)));

    public static final Map<WeatherState, DeferredBlock> COPPER_SCONCES = registerCopperSconces("", WeatheringSconceBlock::new);
    public static final Map<WeatherState, DeferredBlock> WAXED_COPPER_SCONCES = registerCopperSconces("waxed_", (state, p) -> new SconceBlock(p));

    public static final DeferredBlock KILN = registerBlock("kiln",
            p -> new KilnBlock(p.strength(3F, 6F).sound(SoundType.STONE).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(KilnBlock.LIT) ? 13 : 0)));

    public static final DeferredBlock FILTERED_HOPPER = registerBlock("filtered_hopper",
            p -> new FilteredHopperBlock(p.strength(3F, 4.8F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));

    public static final DeferredBlock FAST_HOPPER = registerBlock("fast_hopper",
            p -> new FastHopperBlock(p.strength(3F, 4.8F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));

    public static final DeferredBlock IRON_CHEST = registerChest(ChestTier.IRON, 6F, SoundType.METAL, p -> p);
    public static final DeferredBlock EMERALD_CHEST = registerChest(ChestTier.EMERALD, 6F, SoundType.METAL, p -> p);
    public static final DeferredBlock DIAMOND_CHEST = registerChest(ChestTier.DIAMOND, 6F, SoundType.METAL, p -> p);
    public static final DeferredBlock NETHERITE_CHEST = registerChest(ChestTier.NETHERITE, 1200F, SoundType.NETHERITE_BLOCK, p -> p.fireResistant());

    public static final DeferredBlock IRON_BARREL = registerBarrel(ChestTier.IRON, 6F, SoundType.METAL, p -> p);
    public static final DeferredBlock EMERALD_BARREL = registerBarrel(ChestTier.EMERALD, 6F, SoundType.METAL, p -> p);
    public static final DeferredBlock DIAMOND_BARREL = registerBarrel(ChestTier.DIAMOND, 6F, SoundType.METAL, p -> p);
    public static final DeferredBlock NETHERITE_BARREL = registerBarrel(ChestTier.NETHERITE, 1200F, SoundType.NETHERITE_BLOCK, p -> p.fireResistant());

    public static final DeferredBlock ZOMBIE_EFFIGY = registerEffigy("zombie_effigy", EffigyType.ZOMBIE);
    public static final DeferredBlock SKELETON_EFFIGY = registerEffigy("skeleton_effigy", EffigyType.SKELETON);
    public static final DeferredBlock CREEPER_EFFIGY = registerEffigy("creeper_effigy", EffigyType.CREEPER);
    public static final DeferredBlock SPIDER_EFFIGY = registerEffigy("spider_effigy", EffigyType.SPIDER);

    public static final DeferredBlock ACACIA_VERTICAL_SLAB = registerVerticalSlab("acacia_vertical_slab", Blocks.ACACIA_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock BAMBOO_VERTICAL_SLAB = registerVerticalSlab("bamboo_vertical_slab", Blocks.BAMBOO_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock BAMBOO_MOSAIC_VERTICAL_SLAB = registerVerticalSlab("bamboo_mosaic_vertical_slab", Blocks.BAMBOO_MOSAIC, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock BIRCH_VERTICAL_SLAB = registerVerticalSlab("birch_vertical_slab", Blocks.BIRCH_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock CHERRY_VERTICAL_SLAB = registerVerticalSlab("cherry_vertical_slab", Blocks.CHERRY_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock CRIMSON_VERTICAL_SLAB = registerVerticalSlab("crimson_vertical_slab", Blocks.CRIMSON_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock DARK_OAK_VERTICAL_SLAB = registerVerticalSlab("dark_oak_vertical_slab", Blocks.DARK_OAK_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock JUNGLE_VERTICAL_SLAB = registerVerticalSlab("jungle_vertical_slab", Blocks.JUNGLE_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock MANGROVE_VERTICAL_SLAB = registerVerticalSlab("mangrove_vertical_slab", Blocks.MANGROVE_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock OAK_VERTICAL_SLAB = registerVerticalSlab("oak_vertical_slab", Blocks.OAK_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock SPRUCE_VERTICAL_SLAB = registerVerticalSlab("spruce_vertical_slab", Blocks.SPRUCE_PLANKS, WOOD_VERTICAL_SLABS);
    public static final DeferredBlock WARPED_VERTICAL_SLAB = registerVerticalSlab("warped_vertical_slab", Blocks.WARPED_PLANKS, WOOD_VERTICAL_SLABS);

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

    public static final DeferredBlock ACACIA_WALL = registerWoodWall("acacia_wall", Blocks.ACACIA_PLANKS);
    public static final DeferredBlock BAMBOO_WALL = registerWoodWall("bamboo_wall", Blocks.BAMBOO_PLANKS);
    public static final DeferredBlock BIRCH_WALL = registerWoodWall("birch_wall", Blocks.BIRCH_PLANKS);
    public static final DeferredBlock CHERRY_WALL = registerWoodWall("cherry_wall", Blocks.CHERRY_PLANKS);
    public static final DeferredBlock CRIMSON_WALL = registerWoodWall("crimson_wall", Blocks.CRIMSON_PLANKS);
    public static final DeferredBlock DARK_OAK_WALL = registerWoodWall("dark_oak_wall", Blocks.DARK_OAK_PLANKS);
    public static final DeferredBlock JUNGLE_WALL = registerWoodWall("jungle_wall", Blocks.JUNGLE_PLANKS);
    public static final DeferredBlock MANGROVE_WALL = registerWoodWall("mangrove_wall", Blocks.MANGROVE_PLANKS);
    public static final DeferredBlock OAK_WALL = registerWoodWall("oak_wall", Blocks.OAK_PLANKS);
    public static final DeferredBlock SPRUCE_WALL = registerWoodWall("spruce_wall", Blocks.SPRUCE_PLANKS);
    public static final DeferredBlock WARPED_WALL = registerWoodWall("warped_wall", Blocks.WARPED_PLANKS);

    static DeferredBlock registerBlock(String name, Function<BlockBehaviour.Properties, Block> function) {
        return Vanillaplusutils.blocks.register(name, function, p -> p).withDefaultItem().asDeferredBlock();
    }

    private static Map<WeatherState, DeferredBlock> registerCopperSconces(String prefix, BiFunction<WeatherState, BlockBehaviour.Properties, Block> factory) {
        Map<WeatherState, DeferredBlock> sconces = new EnumMap<>(WeatherState.class);
        for (WeatherState state : WeatherState.values()) {
            String age = state == WeatherState.UNAFFECTED ? "" : state.getSerializedName() + "_";
            sconces.put(state, registerBlock(prefix + age + "copper_sconce",
                    p -> factory.apply(state, p.strength(2F, 6F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY))));
        }
        return sconces;
    }

    private static DeferredBlock registerChest(ChestTier tier, float resistance, SoundType sound, Function<Item.Properties, Item.Properties> itemProperties) {
        DeferredBlock chest = Vanillaplusutils.blocks.register(tier.getName() + "_chest",
                        p -> new TieredChestBlock(tier, p.strength(2.5F, resistance).sound(sound)), p -> p)
                .withDefaultItem(itemProperties).asDeferredBlock();
        CHESTS.put(tier, chest);
        return chest;
    }

    private static DeferredBlock registerBarrel(ChestTier tier, float resistance, SoundType sound, Function<Item.Properties, Item.Properties> itemProperties) {
        DeferredBlock barrel = Vanillaplusutils.blocks.register(tier.getName() + "_barrel",
                        p -> new TieredBarrelBlock(tier, p.strength(2.5F, resistance).sound(sound)), p -> p)
                .withDefaultItem(itemProperties).asDeferredBlock();
        BARRELS.put(tier, barrel);
        return barrel;
    }

    private static DeferredBlock registerEffigy(String name, EffigyType type) {
        DeferredBlock effigy = registerBlock(name, p -> new EffigyBlock(type, p.strength(2F).sound(SoundType.WOOD).noOcclusion()
                .isValidSpawn((state, level, pos, mob) -> false)));
        EFFIGIES.put(type, effigy);
        return effigy;
    }

    private static DeferredBlock registerVerticalSlab(String name, Block fullBlock, Map<DeferredBlock, Block> slabs) {
        DeferredBlock slab = registerBlock(name, p -> new VerticalSlabBlock(BlockBehaviour.Properties.ofFullCopy(fullBlock)));
        slabs.put(slab, fullBlock);
        return slab;
    }

    private static DeferredBlock registerWoodWall(String name, Block planks) {
        DeferredBlock wall = registerBlock(name, p -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(planks).forceSolidOn()));
        WOOD_WALLS.put(wall, planks);
        return wall;
    }

    public static void register() {
        VPUCobblemonBlocks.register();
        VPUCarpetBlocks.register();
        VPUDecorBlocks.register();
        VPUUtilityBlocks.register();
    }
}