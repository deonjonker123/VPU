package com.misterd.vpu.block;

import com.misterd.vpu.Vanillaplusutils;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class VPUBlocks {

    private static DeferredBlock registerBlock(String name, Function<BlockBehaviour.Properties, Block> function) {
        return Vanillaplusutils.blocks.register(name, function, p -> p).withDefaultItem().asDeferredBlock();
    }

    public static void register() {}
}