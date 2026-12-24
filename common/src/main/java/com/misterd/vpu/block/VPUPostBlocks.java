package com.misterd.vpu.block;

import com.misterd.vpu.block.VPUCopperBlocks.CopperSlab;
import com.misterd.vpu.block.custom.PostBlock;
import com.misterd.vpu.block.custom.WeatheringPostBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class VPUPostBlocks {
    public static final Map<DeferredBlock, Block> POSTS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, DeferredBlock> WOOD_POSTS = new LinkedHashMap<>();
    public static final Map<DeferredBlock, DeferredBlock> STONE_POSTS = new LinkedHashMap<>();
    public static final List<CopperPost> COPPER_POSTS = new ArrayList<>();
    public static final List<CopperPost> CUT_COPPER_POSTS = new ArrayList<>();
    public static final List<DeferredBlock> COMPAT_POSTS = new ArrayList<>();
    public static final List<DeferredBlock> WOOD_FUELS = new ArrayList<>();
    public static final List<DeferredBlock> WOOL_FUELS = new ArrayList<>();

    public static void register() {
        VPUBlocks.WOOD_VERTICAL_SLABS.forEach((slab, fullBlock) -> {
            DeferredBlock post = registerPost(slab, PostBlock::new);
            POSTS.put(post, fullBlock);
            WOOD_POSTS.put(post, slab);
            if (slab != VPUBlocks.CRIMSON_VERTICAL_SLAB && slab != VPUBlocks.WARPED_VERTICAL_SLAB) WOOD_FUELS.add(post);
        });
        VPUBlocks.STONE_VERTICAL_SLABS.forEach((slab, fullBlock) -> {
            DeferredBlock post = registerPost(slab, PostBlock::new);
            POSTS.put(post, fullBlock);
            STONE_POSTS.put(post, slab);
        });
        registerCopperPosts(VPUCopperBlocks.COPPER_VERTICAL_SLABS, COPPER_POSTS);
        registerCopperPosts(VPUCopperBlocks.CUT_COPPER_VERTICAL_SLABS, CUT_COPPER_POSTS);

        VPUBackportBlocks.VERTICAL_SLABS.forEach(slab -> registerCompatPost(slab, VPUBackportBlocks.WOOD_VERTICAL_SLABS));
        VPUCobblemonBlocks.VERTICAL_SLABS.forEach(slab -> registerCompatPost(slab, VPUCobblemonBlocks.WOOD_VERTICAL_SLABS));
    }

    public static String getPostName(String slab) {
        return slab.replace("_vertical_slab", "_post");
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

    private static void registerCompatPost(DeferredBlock slab, Map<String, String> woodSlabs) {
        DeferredBlock post = registerPost(slab, PostBlock::new);
        COMPAT_POSTS.add(post);
        if (woodSlabs.containsKey(getName(slab))) WOOD_FUELS.add(post);
        if (VPUBackportBlocks.WOOL_SLABS.contains(slab)) WOOL_FUELS.add(post);
    }

    private static DeferredBlock registerPost(DeferredBlock slab, Function<BlockBehaviour.Properties, Block> factory) {
        return VPUBlocks.registerBlock(getPostName(getName(slab)), p -> factory.apply(BlockBehaviour.Properties.ofFullCopy(slab.asBlock())));
    }

    private static String getName(DeferredBlock block) {
        return block.unwrapKey().orElseThrow().location().getPath();
    }

    public record CopperPost(DeferredBlock post, DeferredBlock waxedPost, CopperSlab slab) {}
}