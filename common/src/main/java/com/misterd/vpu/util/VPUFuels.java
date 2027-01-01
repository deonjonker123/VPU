package com.misterd.vpu.util;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCarpetBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.mixin.FireBlockAccessor;
import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

public class VPUFuels {
    public static final ResourceKey<ContextIntProvider> WOOD_POST_TIME = createKey("cooking/time_wood_posts");
    public static final ResourceKey<ContextIntProvider> WOOL_POST_TIME = createKey("cooking/time_wool_posts");

    private static ResourceKey<ContextIntProvider> createKey(String name) {
        return ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Vanillaplusutils.id(name));
    }

    public static void register() {
        FireBlockAccessor fire = (FireBlockAccessor) Blocks.FIRE;
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) -> {
            if (carpet instanceof WoolCarpetBlock) fire.vpu$setFlammable(wallCarpet.asBlock(), 60, 20);
        });
        VPUBlocks.WOOL_VERTICAL_SLABS.keySet().forEach(slab -> fire.vpu$setFlammable(slab.asBlock(), 30, 60));
        VPUPostBlocks.WOOL_POSTS.keySet().forEach(post -> fire.vpu$setFlammable(post.asBlock(), 30, 60));
    }
}
