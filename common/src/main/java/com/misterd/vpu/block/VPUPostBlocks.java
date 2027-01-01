package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.PostBlock;
import com.misterd.vpu.block.custom.WeatheringPostBlock;
import com.misterd.vpu.block.VPUCopperBlocks.CopperSlab;
import com.misterd.vpu.util.VPUFuels;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class VPUPostBlocks {
    public static final Map<DeferredBlock, Block> POSTS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, DeferredBlock> WOOD_POSTS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, DeferredBlock> WOOL_POSTS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, DeferredBlock> STONE_POSTS = new LinkedHashMap<>();
    public static final List<CopperPost> COPPER_POSTS = new ArrayList<>();
    public static final List<CopperPost> CUT_COPPER_POSTS = new ArrayList<>();

    public static void register() {
        VPUBlocks.WOOD_VERTICAL_SLABS.forEach((slab, fullBlock) -> {
            DeferredBlock post = VPUBlocks.isFireproof(fullBlock) ? registerPost(slab, PostBlock::new) : registerFuelPost(slab, VPUFuels.WOOD_POST_TIME);
            POSTS.put(post, fullBlock);
            WOOD_POSTS.put(post, slab);
        });
        VPUBlocks.WOOL_VERTICAL_SLABS.forEach((slab, fullBlock) -> {
            DeferredBlock post = registerFuelPost(slab, VPUFuels.WOOL_POST_TIME);
            POSTS.put(post, fullBlock);
            WOOL_POSTS.put(post, slab);
        });
        VPUBlocks.STONE_VERTICAL_SLABS.forEach((slab, fullBlock) -> {
            DeferredBlock post = registerPost(slab, PostBlock::new);
            POSTS.put(post, fullBlock);
            STONE_POSTS.put(post, slab);
        });
        registerCopperPosts(VPUCopperBlocks.COPPER_VERTICAL_SLABS, COPPER_POSTS);
        registerCopperPosts(VPUCopperBlocks.CUT_COPPER_VERTICAL_SLABS, CUT_COPPER_POSTS);
    }

    private static void registerCopperPosts(List<CopperSlab> slabs, List<CopperPost> posts) {
        WeatherState[] states = WeatherState.values();
        for (int i = 0; i < slabs.size(); i++) {
            CopperSlab slab = slabs.get(i);
            WeatherState state = states[i];
            DeferredBlock post = registerPost(slab.slab(), p -> new WeatheringPostBlock(state, p));
            DeferredBlock waxedPost = registerPost(slab.waxedSlab(), PostBlock::new);
            POSTS.put(post, slab.fullBlock());
            POSTS.put(waxedPost, slab.fullBlock());
            posts.add(new CopperPost(post, waxedPost, slab));
        }
    }

    private static DeferredBlock registerPost(DeferredBlock slab, Function<BlockBehaviour.Properties, Block> factory) {
        return VPUBlocks.registerCopy(getPostName(slab), factory, slab::asBlock);
    }

    private static DeferredBlock registerFuelPost(DeferredBlock slab, ResourceKey<ContextIntProvider> burnTime) {
        return VPUBlocks.registerFuel(getPostName(slab), PostBlock::new, slab::asBlock, burnTime);
    }

    private static String getPostName(DeferredBlock slab) {
        return slab.asResourceKey().identifier().getPath().replace("_vertical_slab", "_post");
    }

    public record CopperPost(DeferredBlock post, DeferredBlock waxedPost, CopperSlab slab) {}
}