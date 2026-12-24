package com.misterd.vpu.util;

import com.misterd.vpu.block.VPUBackportBlocks;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.item.VPUItems;
import net.blay09.mods.balm.api.Balm;

public class VPUFuels {
    public static void register() {
        Balm.getHooks().setBurnTime(VPUBlocks.CHARCOAL_BLOCK.asItem(), 16000);
        Balm.getHooks().setBurnTime(VPUItems.COAL_BITS.asItem(), 200);
        Balm.getHooks().setBurnTime(VPUItems.CHARCOAL_BITS.asItem(), 200);

        VPUBlocks.WOOD_WALLS.keySet().stream()
                .filter(wall -> wall != VPUBlocks.CRIMSON_WALL && wall != VPUBlocks.WARPED_WALL)
                .forEach(wall -> Balm.getHooks().setBurnTime(wall.asItem(), 300));
        VPUCobblemonBlocks.WALLS.forEach(wall -> Balm.getHooks().setBurnTime(wall.asItem(), 300));
        VPUBackportBlocks.WALLS.forEach(wall -> Balm.getHooks().setBurnTime(wall.asItem(), 300));
        VPUBackportBlocks.WOOL_SLABS.forEach(slab -> Balm.getHooks().setBurnTime(slab.asItem(), 100));
        VPUPostBlocks.WOOD_FUELS.forEach(post -> Balm.getHooks().setBurnTime(post.asItem(), 75));
        VPUPostBlocks.WOOL_FUELS.forEach(post -> Balm.getHooks().setBurnTime(post.asItem(), 50));
    }
}