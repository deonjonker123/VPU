package com.misterd.vpu.block;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.custom.RepelCandleBlock;
import com.misterd.vpu.block.custom.VerticalSlabBlock;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.world.entity.ai.village.poi.BalmPoiTypeRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public class VPUCobblemonBlocks {
    public static final String COBBLEMON = "cobblemon";

    public static final Map<String, String> WOOD_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<String, String> STONE_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<String, String> WOOD_WALLS = new LinkedHashMap<>();
    public static final List<DeferredBlock> VERTICAL_SLABS = new ArrayList<>();
    public static final List<DeferredBlock> WALLS = new ArrayList<>();
    public static final String REPEL_CANDLE_NAME = "repel_candle";
    public static final ResourceKey<PoiType> REPEL_CANDLE_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Vanillaplusutils.id(REPEL_CANDLE_NAME));

    @Nullable
    public static DeferredBlock REPEL_CANDLE;

    static {
        WOOD_VERTICAL_SLABS.put("apricorn_vertical_slab", "apricorn_planks");
        WOOD_VERTICAL_SLABS.put("saccharine_vertical_slab", "saccharine_planks");

        STONE_VERTICAL_SLABS.put("polished_tumblestone_vertical_slab", "polished_tumblestone");
        STONE_VERTICAL_SLABS.put("tumblestone_brick_vertical_slab", "tumblestone_bricks");
        STONE_VERTICAL_SLABS.put("polished_black_tumblestone_vertical_slab", "polished_black_tumblestone");
        STONE_VERTICAL_SLABS.put("black_tumblestone_brick_vertical_slab", "black_tumblestone_bricks");
        STONE_VERTICAL_SLABS.put("polished_sky_tumblestone_vertical_slab", "polished_sky_tumblestone");
        STONE_VERTICAL_SLABS.put("sky_tumblestone_brick_vertical_slab", "sky_tumblestone_bricks");

        WOOD_WALLS.put("apricorn_wall", "apricorn_planks");
        WOOD_WALLS.put("saccharine_wall", "saccharine_planks");
    }

    public static void register() {
        if (!Balm.isModLoaded(COBBLEMON)) return;

        WOOD_VERTICAL_SLABS.keySet().forEach(name -> VERTICAL_SLABS.add(VPUBlocks.registerBlock(name,
                p -> new VerticalSlabBlock(p.strength(2F, 3F).sound(SoundType.WOOD).instrument(NoteBlockInstrument.BASS)))));
        STONE_VERTICAL_SLABS.keySet().forEach(name -> VERTICAL_SLABS.add(VPUBlocks.registerBlock(name,
                p -> new VerticalSlabBlock(p.strength(1F).sound(SoundType.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()))));
        WOOD_WALLS.keySet().forEach(name -> WALLS.add(VPUBlocks.registerBlock(name,
                p -> new WallBlock(p.strength(2F, 3F).sound(SoundType.WOOD).instrument(NoteBlockInstrument.BASS).forceSolidOn()))));
        REPEL_CANDLE = VPUBlocks.registerBlock(REPEL_CANDLE_NAME,
                p -> new RepelCandleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RED_CANDLE)));
    }

    public static void registerPoiTypes(BalmPoiTypeRegistrar registrar) {
        if (REPEL_CANDLE == null) return;
        registrar.register(REPEL_CANDLE_NAME, () -> new PoiType(getLitStates(), 0, 1));
    }

    private static Set<BlockState> getLitStates() {
        return REPEL_CANDLE.asBlock().getStateDefinition().getPossibleStates().stream()
                .filter(state -> state.getValue(CandleBlock.LIT))
                .collect(Collectors.toSet());
    }
}