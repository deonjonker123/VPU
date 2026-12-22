package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class VPUItems {

    private static DeferredItem registerItem(String name, Function<Item.Properties, Item> function) {
        return Vanillaplusutils.items.register(name, function).asDeferredItem();
    }

    public static void register() {}
}