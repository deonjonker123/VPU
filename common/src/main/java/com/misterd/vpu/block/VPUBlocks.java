package com.misterd.vpu.block;

import com.misterd.vpu.Vanillaplusutils;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class VPUBlocks {
    public static final DeferredBlock CHARCOAL_BLOCK = registerBlock("charcoal_block",
            p -> new Block(p.strength(3F, 6F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    private static DeferredBlock registerBlock(String name, Function<BlockBehaviour.Properties, Block> function) {
        return Vanillaplusutils.blocks.register(name, function, p -> p).withDefaultItem().asDeferredBlock();
    }

    public static void register() {}
}