package com.misterd.vpu.item;

import com.misterd.vpu.block.VPUBackportBlocks;
import com.mojang.logging.LogUtils;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class VPUBackportItems {
    public static final String EMERALD_NAUTILUS_ARMOR = "emerald_nautilus_armor";
    public static final String EMERALD_SPEAR = "emerald_spear";
    public static final List<DeferredItem> ITEMS = new ArrayList<>();

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ITEMS_PACKAGE = "com.blackgear.vanillabackport.common.level.items.";

    public static void register() {
        if (!Balm.isModLoaded(VPUBackportBlocks.VANILLA_BACKPORT)) return;

        registerItem(EMERALD_NAUTILUS_ARMOR,
                findConstructor("NautilusArmorItem", Holder.class, Item.Properties.class),
                p -> new Object[]{VPUArmorMaterials.EMERALD, p.stacksTo(16)});
        registerItem(EMERALD_SPEAR,
                findConstructor("spear.SpearItem", Tier.class, float.class, float.class, float.class, float.class, float.class,
                        float.class, float.class, float.class, float.class, Item.Properties.class),
                p -> new Object[]{VPUTiers.EMERALD, 1.0F, 1.0F, 0.55F, 2.75F, 7.75F, 6.6F, 5.1F, 10.6F, 4.6F, p});
    }

    private static void registerItem(String name, @Nullable Constructor<?> constructor, Function<Item.Properties, Object[]> arguments) {
        if (constructor == null) return;
        ITEMS.add(VPUItems.registerItem(name, p -> create(constructor, arguments.apply(p))));
    }

    @Nullable
    private static Constructor<?> findConstructor(String className, Class<?>... parameters) {
        try {
            return Class.forName(ITEMS_PACKAGE + className, false, VPUBackportItems.class.getClassLoader()).getConstructor(parameters);
        } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.error("Vanilla Backport's {} has changed, skipping the emerald version", className, e);
            return null;
        }
    }

    private static Item create(Constructor<?> constructor, Object[] arguments) {
        try {
            return (Item) constructor.newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to create " + constructor.getDeclaringClass().getName(), e);
        }
    }
}