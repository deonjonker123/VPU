package com.misterd.vpu.item;

import com.misterd.vpu.block.VPUCobblemonBlocks;
import com.misterd.vpu.item.custom.BerryFinderItem;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.world.item.DeferredItem;

import java.util.ArrayList;
import java.util.List;

public class VPUCobblemonItems {
    public static final List<DeferredItem> ITEMS = new ArrayList<>();

    public static void register() {
        if (!Balm.isModLoaded(VPUCobblemonBlocks.COBBLEMON)) return;

        ITEMS.add(VPUItems.registerItem("berryfinder", p -> new BerryFinderItem(p.stacksTo(1))));
    }
}