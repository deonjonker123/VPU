package com.misterd.vpu.util;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCarpetBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.item.VPUItems;
import com.misterd.vpu.mixin.FireBlockAccessor;
import net.blay09.mods.balm.Balm;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WoolCarpetBlock;

public class VPUFuels {
    public static void register() {
        Balm.hooks().setBurnTime(VPUBlocks.CHARCOAL_BLOCK.asItem(), 16000);
        Balm.hooks().setBurnTime(VPUItems.COAL_BITS.asItem(), 200);
        Balm.hooks().setBurnTime(VPUItems.CHARCOAL_BITS.asItem(), 200);

        VPUBlocks.WOOD_WALLS.keySet().stream()
                .filter(wall -> wall != VPUBlocks.CRIMSON_WALL && wall != VPUBlocks.WARPED_WALL)
                .forEach(wall -> Balm.hooks().setBurnTime(wall.asItem(), 300));
        VPUPostBlocks.WOOD_FUELS.forEach(post -> Balm.hooks().setBurnTime(post.asItem(), 75));

        FireBlockAccessor fire = (FireBlockAccessor) Blocks.FIRE;
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) -> {
            if (carpet instanceof WoolCarpetBlock) fire.vpu$setFlammable(wallCarpet.asBlock(), 60, 20);
        });
    }
}