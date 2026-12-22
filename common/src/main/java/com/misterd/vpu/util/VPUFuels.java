package com.misterd.vpu.util;

import com.misterd.vpu.block.VPUBlocks;
import net.blay09.mods.balm.api.Balm;

public class VPUFuels {
    public static void register() {
        Balm.getHooks().setBurnTime(VPUBlocks.CHARCOAL_BLOCK.asItem(), 16000);
    }
}