package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.VerticalSlabBlock;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VPUBackportBlocks {
    public static final String VANILLA_BACKPORT = "vanillabackport";

    public static final Map<String, String> WOOD_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<String, String> STONE_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<String, String> WOOL_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<String, String> CONCRETE_VERTICAL_SLABS = new LinkedHashMap<>();
    public static final Map<String, String> WOOD_WALLS = new LinkedHashMap<>();
    public static final List<DeferredBlock> VERTICAL_SLABS = new ArrayList<>();
    public static final List<DeferredBlock> WOOL_SLABS = new ArrayList<>();
    public static final List<DeferredBlock> WALLS = new ArrayList<>();

    static {
        WOOD_VERTICAL_SLABS.put("pale_oak_vertical_slab", "pale_oak_planks");
        WOOD_VERTICAL_SLABS.put("poplar_vertical_slab", "poplar_planks");

        STONE_VERTICAL_SLABS.put("sulfur_vertical_slab", "sulfur");
        STONE_VERTICAL_SLABS.put("polished_sulfur_vertical_slab", "polished_sulfur");
        STONE_VERTICAL_SLABS.put("sulfur_brick_vertical_slab", "sulfur_bricks");
        STONE_VERTICAL_SLABS.put("cinnabar_vertical_slab", "cinnabar");
        STONE_VERTICAL_SLABS.put("polished_cinnabar_vertical_slab", "polished_cinnabar");
        STONE_VERTICAL_SLABS.put("cinnabar_brick_vertical_slab", "cinnabar_bricks");

        for (DyeColor color : DyeColor.values()) {
            WOOL_VERTICAL_SLABS.put(color.getName() + "_wool_vertical_slab", color.getName() + "_wool");
            CONCRETE_VERTICAL_SLABS.put(color.getName() + "_concrete_vertical_slab", color.getName() + "_concrete");
        }

        WOOD_WALLS.put("pale_oak_wall", "pale_oak_planks");
        WOOD_WALLS.put("poplar_wall", "poplar_planks");
    }

    public static void register() {
        if (!Balm.isModLoaded(VANILLA_BACKPORT)) return;

        WOOD_VERTICAL_SLABS.keySet().forEach(name -> VERTICAL_SLABS.add(VPUBlocks.registerBlock(name,
                p -> new VerticalSlabBlock(woodProperties(name, p)))));
        STONE_VERTICAL_SLABS.keySet().forEach(name -> VERTICAL_SLABS.add(VPUBlocks.registerBlock(name,
                p -> new VerticalSlabBlock(p.mapColor(getMapColor(name)).strength(1.5F, 6F).sound(SoundType.STONE)
                        .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()))));
        WOOL_VERTICAL_SLABS.forEach((name, wool) -> WOOL_SLABS.add(registerVanillaSlab(name, wool)));
        VERTICAL_SLABS.addAll(WOOL_SLABS);
        CONCRETE_VERTICAL_SLABS.forEach((name, concrete) -> VERTICAL_SLABS.add(registerVanillaSlab(name, concrete)));
        WOOD_WALLS.keySet().forEach(name -> WALLS.add(VPUBlocks.registerBlock(name,
                p -> new WallBlock(woodProperties(name, p).forceSolidOn()))));
    }

    private static DeferredBlock registerVanillaSlab(String name, String fullBlock) {
        return VPUBlocks.registerBlock(name, p -> new VerticalSlabBlock(BlockBehaviour.Properties.ofFullCopy(
                BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(fullBlock)))));
    }

    private static BlockBehaviour.Properties woodProperties(String name, BlockBehaviour.Properties properties) {
        return properties.mapColor(getMapColor(name)).strength(2F, 3F).sound(SoundType.WOOD)
                .instrument(NoteBlockInstrument.BASS).ignitedByLava();
    }

    private static MapColor getMapColor(String name) {
        if (name.startsWith("pale_oak")) return MapColor.QUARTZ;
        if (name.startsWith("poplar")) return MapColor.COLOR_LIGHT_GRAY;
        return name.contains("sulfur") ? MapColor.COLOR_YELLOW : MapColor.COLOR_RED;
    }
}