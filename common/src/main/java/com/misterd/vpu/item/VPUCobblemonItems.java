package com.misterd.vpu.item;

import com.misterd.vpu.block.VPUCobblemonBlocks;
import com.misterd.vpu.item.custom.BerryCompassItem;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.world.item.DeferredItem;

import java.util.ArrayList;
import java.util.List;

public class VPUCobblemonItems {
    public static final String BERRY_COMPASS = "berry_compass";
    public static final List<DeferredItem> ITEMS = new ArrayList<>();

    public static void register() {
        if (!Balm.isModLoaded(VPUCobblemonBlocks.COBBLEMON)) return;

        ITEMS.add(VPUItems.registerItem(BERRY_COMPASS, p -> new BerryCompassItem(p.stacksTo(1))));
    }
}