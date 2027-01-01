package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.VerticalSlabBlock;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VPUCobblemonBlocks {
    public static final String COBBLEMON = "cobblemon";

    public static final Map<String, String> WOOD_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<String, String> STONE_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<String, String> WOOD_WALLS = new LinkedHashMap<>();
    public static final List<DeferredBlock> VERTICAL_SLABS = new ArrayList<>();
    public static final List<DeferredBlock> WALLS = new ArrayList<>();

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
    }
}