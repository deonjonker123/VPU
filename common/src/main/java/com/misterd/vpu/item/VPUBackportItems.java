package com.misterd.vpu.item;

import com.misterd.vpu.block.VPUBackportBlocks;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

public class VPUBackportItems {
    public static final String EMERALD_NAUTILUS_ARMOR = "emerald_nautilus_armor";
    public static final String EMERALD_SPEAR = "emerald_spear";
    public static final List<DeferredItem> ITEMS = new ArrayList<>();

    private static final String ITEMS_PACKAGE = "com.blackgear.vanillabackport.common.level.items.";

    public static void register() {
        if (!Balm.isModLoaded(VPUBackportBlocks.VANILLA_BACKPORT)) return;

        ITEMS.add(VPUItems.registerItem(EMERALD_NAUTILUS_ARMOR, p -> (Item) create(ITEMS_PACKAGE + "NautilusArmorItem",
                VPUArmorMaterials.EMERALD, p.stacksTo(1))));
        ITEMS.add(VPUItems.registerItem(EMERALD_SPEAR, p -> (Item) create(ITEMS_PACKAGE + "spear.SpearItem",
                VPUTiers.EMERALD, 1.0F, 1.0F, 0.55F, 2.75F, 7.75F, 6.6F, 5.1F, 10.6F, 4.6F, p)));
    }

    public static Object create(String className, Object... arguments) {
        try {
            return Class.forName(className).getConstructors()[0].newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to create " + className, e);
        }
    }
}