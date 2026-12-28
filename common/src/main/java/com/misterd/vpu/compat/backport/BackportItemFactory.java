package com.misterd.vpu.compat.backport;

import com.misterd.vpu.item.VPUArmorMaterials;
import com.misterd.vpu.item.VPUTiers;
import net.minecraft.world.item.Item;

public class BackportItemFactory {
    private static final String ITEMS_PACKAGE = "com.blackgear.vanillabackport.common.level.items.";

    public static Item createNautilusArmor(Item.Properties properties) {
        return (Item) create(ITEMS_PACKAGE + "NautilusArmorItem", VPUArmorMaterials.EMERALD, properties.stacksTo(1));
    }

    public static Item createSpear(Item.Properties properties) {
        return (Item) create(ITEMS_PACKAGE + "spear.SpearItem", VPUTiers.EMERALD,
                1.0F, 1.0F, 0.55F, 2.75F, 7.75F, 6.6F, 5.1F, 10.6F, 4.6F, properties);
    }

    static Object create(String className, Object... arguments) {
        try {
            return Class.forName(className).getConstructors()[0].newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to create " + className, e);
        }
    }
}