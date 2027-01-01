package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.WallCarpetBlock;
import com.misterd.vpu.Vanillaplusutils;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class VPUCarpetBlocks {
    public static final Map<DeferredBlock, Block> WALL_CARPETS = new LinkedHashMap<>();

    public static void register() {
        Blocks.CARPET.forEach(VPUCarpetBlocks::registerWallCarpet);
        registerWallCarpet(Blocks.MOSS_CARPET);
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
                        p -> new WallCarpetBlock(carpet, p), p -> BlockBehaviour.Properties.ofFullCopy(carpet).pushReaction(PushReaction.DESTROY))
                .asDeferredBlock();
        WALL_CARPETS.put(wallCarpet, carpet);
    }
}