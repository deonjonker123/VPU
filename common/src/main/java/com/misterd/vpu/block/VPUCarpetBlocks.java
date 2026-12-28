package com.misterd.vpu.block;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.custom.WallCarpetBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VPUCarpetBlocks {
    public static final Map<DeferredBlock, Block> WALL_CARPETS = new LinkedHashMap<>();

    private static final List<Block> CARPETS = List.of(
            Blocks.WHITE_CARPET, Blocks.ORANGE_CARPET, Blocks.MAGENTA_CARPET, Blocks.LIGHT_BLUE_CARPET,
            Blocks.YELLOW_CARPET, Blocks.LIME_CARPET, Blocks.PINK_CARPET, Blocks.GRAY_CARPET,
            Blocks.LIGHT_GRAY_CARPET, Blocks.CYAN_CARPET, Blocks.PURPLE_CARPET, Blocks.BLUE_CARPET,
            Blocks.BROWN_CARPET, Blocks.GREEN_CARPET, Blocks.RED_CARPET, Blocks.BLACK_CARPET,
            Blocks.MOSS_CARPET
    );

    public static void register() {
        CARPETS.forEach(VPUCarpetBlocks::registerWallCarpet);
    }

    @Nullable
    public static Block getWallCarpet(Block carpet) {
        for (Map.Entry<DeferredBlock, Block> entry : WALL_CARPETS.entrySet()) {
            if (entry.getValue() == carpet) return entry.getKey().asBlock();
        }
        return null;
    }

    private static void registerWallCarpet(Block carpet) {
        String name = BuiltInRegistries.BLOCK.getKey(carpet).getPath().replace("_carpet", "_wall_carpet");
        DeferredBlock wallCarpet = Vanillaplusutils.blocks.register(name,
                        p -> new WallCarpetBlock(carpet, BlockBehaviour.Properties.ofFullCopy(carpet).pushReaction(PushReaction.DESTROY)), p -> p)
                .asDeferredBlock();
        WALL_CARPETS.put(wallCarpet, carpet);
    }
}