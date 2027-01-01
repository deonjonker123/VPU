package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.entity.VPUEntities;
import com.misterd.vpu.item.custom.*;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.function.Function;

public class VPUItems {
    public static final DeferredItem COAL_BITS = registerItem("coal_bits",
            p -> new Item(p.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)));

    public static final DeferredItem CHARCOAL_BITS = registerItem("charcoal_bits",
            p -> new Item(p.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)));

    public static final DeferredItem OBSIDIAN_BOAT = registerItem("obsidian_boat",
            p -> new ObsidianBoatItem(() -> VPUEntities.OBSIDIAN_BOAT.value(), p.stacksTo(16).fireResistant()));

    public static final DeferredItem OBSIDIAN_CHEST_BOAT = registerItem("obsidian_chest_boat",
            p -> new ObsidianBoatItem(() -> VPUEntities.OBSIDIAN_CHEST_BOAT.value(), p.stacksTo(16).fireResistant()));

    public static final DeferredItem STONE_PAXEL = registerItem("stone_paxel",
            p -> new PaxelItem(ToolMaterial.STONE, 7.0F, -3.2F, p));

    public static final DeferredItem IRON_PAXEL = registerItem("iron_paxel",
            p -> new PaxelItem(ToolMaterial.IRON, 6.0F, -3.1F, p));

    public static final DeferredItem EMERALD_PAXEL = registerItem("emerald_paxel",
            p -> new PaxelItem(VPUToolMaterials.EMERALD, 5.5F, -3.1F, p));

    public static final DeferredItem DIAMOND_PAXEL = registerItem("diamond_paxel",
            p -> new PaxelItem(ToolMaterial.DIAMOND, 5.0F, -3.0F, p));

    public static final DeferredItem NETHERITE_PAXEL = registerItem("netherite_paxel",
            p -> new PaxelItem(ToolMaterial.NETHERITE, 5.0F, -3.0F, p.fireResistant()));

    public static final DeferredItem BUILDERS_TROWEL = registerItem("builders_trowel",
            p -> new BuildersTrowelItem(p.stacksTo(1)));

    public static final DeferredItem EMERALD_SWORD = registerItem("emerald_sword",
            p -> new Item(p.sword(VPUToolMaterials.EMERALD, 3.0F, -2.4F)));

    public static final DeferredItem EMERALD_PICKAXE = registerItem("emerald_pickaxe",
            p -> new Item(p.pickaxe(VPUToolMaterials.EMERALD, 1.0F, -2.8F)));

    public static final DeferredItem EMERALD_AXE = registerItem("emerald_axe",
            p -> new Item(p.axe(VPUToolMaterials.EMERALD, 5.5F, -3.1F)));

    public static final DeferredItem EMERALD_SHOVEL = registerItem("emerald_shovel",
            p -> new Item(p.shovel(VPUToolMaterials.EMERALD, 1.5F, -3.0F)));

    public static final DeferredItem EMERALD_HOE = registerItem("emerald_hoe",
            p -> new Item(p.hoe(VPUToolMaterials.EMERALD, -2.5F, -0.5F)));

    public static final DeferredItem EMERALD_SPEAR = registerItem("emerald_spear",
            p -> new Item(p.spear(VPUToolMaterials.EMERALD, 1.0F, 1.0F, 0.55F, 2.75F, 10.5F, 6.6F, 5.1F, 10.6F, 4.6F)));

    public static final DeferredItem EMERALD_HELMET = registerEmeraldArmor("emerald_helmet", ArmorType.HELMET);
    public static final DeferredItem EMERALD_CHESTPLATE = registerEmeraldArmor("emerald_chestplate", ArmorType.CHESTPLATE);
    public static final DeferredItem EMERALD_LEGGINGS = registerEmeraldArmor("emerald_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem EMERALD_BOOTS = registerEmeraldArmor("emerald_boots", ArmorType.BOOTS);

    public static final DeferredItem EMERALD_HORSE_ARMOR = registerItem("emerald_horse_armor",
            p -> new Item(p.horseArmor(VPUArmorMaterials.EMERALD).stacksTo(16)));

    public static final DeferredItem EMERALD_NAUTILUS_ARMOR = registerItem("emerald_nautilus_armor",
            p -> new Item(p.nautilusArmor(VPUArmorMaterials.EMERALD).stacksTo(16)));

    private static DeferredItem registerEmeraldArmor(String name, ArmorType type) {
        return registerItem(name, p -> new Item(p.humanoidArmor(VPUArmorMaterials.EMERALD, type)));
    }

    private static DeferredItem registerItem(String name, Function<Item.Properties, Item> function) {
        return Vanillaplusutils.items.register(name, function).asDeferredItem();
    }

    public static void register() {}
}