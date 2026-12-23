package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.entity.VPUEntities;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.misterd.vpu.item.custom.ObsidianBoatItem;
import com.misterd.vpu.item.custom.PaxelItem;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;

import java.util.function.Function;

public class VPUItems {
    public static final DeferredItem COAL_BITS = registerItem("coal_bits", Item::new);

    public static final DeferredItem CHARCOAL_BITS = registerItem("charcoal_bits", Item::new);

    public static final DeferredItem OBSIDIAN_BOAT = registerItem("obsidian_boat",
            p -> new ObsidianBoatItem(() -> VPUEntities.OBSIDIAN_BOAT.value(), p.stacksTo(1).fireResistant()));

    public static final DeferredItem OBSIDIAN_CHEST_BOAT = registerItem("obsidian_chest_boat",
            p -> new ObsidianBoatItem(() -> VPUEntities.OBSIDIAN_CHEST_BOAT.value(), p.stacksTo(1).fireResistant()));

    public static final DeferredItem STONE_PAXEL = registerItem("stone_paxel",
            p -> new PaxelItem(Tiers.STONE, p.attributes(DiggerItem.createAttributes(Tiers.STONE, 7.0F, -3.2F))));

    public static final DeferredItem IRON_PAXEL = registerItem("iron_paxel",
            p -> new PaxelItem(Tiers.IRON, p.attributes(DiggerItem.createAttributes(Tiers.IRON, 6.0F, -3.1F))));

    public static final DeferredItem DIAMOND_PAXEL = registerItem("diamond_paxel",
            p -> new PaxelItem(Tiers.DIAMOND, p.attributes(DiggerItem.createAttributes(Tiers.DIAMOND, 5.0F, -3.0F))));

    public static final DeferredItem NETHERITE_PAXEL = registerItem("netherite_paxel",
            p -> new PaxelItem(Tiers.NETHERITE, p.fireResistant().attributes(DiggerItem.createAttributes(Tiers.NETHERITE, 5.0F, -3.0F))));

    public static final DeferredItem BUILDERS_TROWEL = registerItem("builders_trowel",
            p -> new BuildersTrowelItem(p.stacksTo(1)));

    static DeferredItem registerItem(String name, Function<Item.Properties, Item> function) {
        return Vanillaplusutils.items.register(name, function).asDeferredItem();
    }

    public static void register() {
        VPUCobblemonItems.register();
    }
}