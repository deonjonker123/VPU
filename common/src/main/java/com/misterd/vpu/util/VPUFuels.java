package com.misterd.vpu.util;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCarpetBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.item.VPUItems;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;

public class VPUFuels {
    public static void register() {
        Balm.getHooks().setBurnTime(VPUBlocks.CHARCOAL_BLOCK.asItem(), 16000);
        Balm.getHooks().setBurnTime(VPUItems.COAL_BITS.asItem(), 200);
        Balm.getHooks().setBurnTime(VPUItems.CHARCOAL_BITS.asItem(), 200);

        VPUBlocks.WOOD_WALLS.keySet().stream()
                .filter(wall -> wall != VPUBlocks.CRIMSON_WALL && wall != VPUBlocks.WARPED_WALL)
                .forEach(wall -> Balm.getHooks().setBurnTime(wall.asItem(), 300));
        VPUPostBlocks.WOOD_FUELS.forEach(post -> Balm.getHooks().setBurnTime(post.asItem(), 75));

        FireBlock fire = (FireBlock) Blocks.FIRE;
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) -> {
            if (carpet instanceof WoolCarpetBlock) fire.setFlammable(wallCarpet.asBlock(), 60, 20);
        });
    }
}