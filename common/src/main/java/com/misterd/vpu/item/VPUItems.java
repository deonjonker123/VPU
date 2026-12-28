package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.entity.VPUEntities;
import com.misterd.vpu.item.custom.*;
import com.misterd.vpu.util.ChestTier;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.world.item.*;

import java.util.function.Function;

public class VPUItems {
    public static final DeferredItem COAL_BITS = registerItem("coal_bits", Item::new);

    public static final DeferredItem CHARCOAL_BITS = registerItem("charcoal_bits", Item::new);

    public static final DeferredItem IRON_CHEST_UPGRADE = registerItem("iron_chest_upgrade",
            p -> new ChestUpgradeItem(ChestTier.IRON, p));

    public static final DeferredItem EMERALD_CHEST_UPGRADE = registerItem("emerald_chest_upgrade",
            p -> new ChestUpgradeItem(ChestTier.EMERALD, p));

    public static final DeferredItem DIAMOND_CHEST_UPGRADE = registerItem("diamond_chest_upgrade",
            p -> new ChestUpgradeItem(ChestTier.DIAMOND, p));

    public static final DeferredItem NETHERITE_CHEST_UPGRADE = registerItem("netherite_chest_upgrade",
            p -> new ChestUpgradeItem(ChestTier.NETHERITE, p.fireResistant()));

    public static final DeferredItem OBSIDIAN_BOAT = registerItem("obsidian_boat",
            p -> new ObsidianBoatItem(() -> VPUEntities.OBSIDIAN_BOAT.value(), p.stacksTo(1).fireResistant()));

    public static final DeferredItem OBSIDIAN_CHEST_BOAT = registerItem("obsidian_chest_boat",
            p -> new ObsidianBoatItem(() -> VPUEntities.OBSIDIAN_CHEST_BOAT.value(), p.stacksTo(1).fireResistant()));

    public static final DeferredItem STONE_PAXEL = registerItem("stone_paxel",
            p -> new PaxelItem(Tiers.STONE, p.attributes(DiggerItem.createAttributes(Tiers.STONE, 7.0F, -3.2F))));

    public static final DeferredItem IRON_PAXEL = registerItem("iron_paxel",
            p -> new PaxelItem(Tiers.IRON, p.attributes(DiggerItem.createAttributes(Tiers.IRON, 6.0F, -3.1F))));

    public static final DeferredItem EMERALD_PAXEL = registerItem("emerald_paxel",
            p -> new PaxelItem(VPUTiers.EMERALD, p.attributes(DiggerItem.createAttributes(VPUTiers.EMERALD, 5.5F, -3.1F))));

    public static final DeferredItem DIAMOND_PAXEL = registerItem("diamond_paxel",
            p -> new PaxelItem(Tiers.DIAMOND, p.attributes(DiggerItem.createAttributes(Tiers.DIAMOND, 5.0F, -3.0F))));

    public static final DeferredItem NETHERITE_PAXEL = registerItem("netherite_paxel",
            p -> new PaxelItem(Tiers.NETHERITE, p.fireResistant().attributes(DiggerItem.createAttributes(Tiers.NETHERITE, 5.0F, -3.0F))));

    public static final DeferredItem BUILDERS_TROWEL = registerItem("builders_trowel",
            p -> new BuildersTrowelItem(p.stacksTo(1)));

    public static final DeferredItem EMERALD_SWORD = registerItem("emerald_sword",
            p -> new SwordItem(VPUTiers.EMERALD, p.attributes(SwordItem.createAttributes(VPUTiers.EMERALD, 3, -2.4F))));

    public static final DeferredItem EMERALD_PICKAXE = registerItem("emerald_pickaxe",
            p -> new PickaxeItem(VPUTiers.EMERALD, p.attributes(DiggerItem.createAttributes(VPUTiers.EMERALD, 1.0F, -2.8F))));

    public static final DeferredItem EMERALD_AXE = registerItem("emerald_axe",
            p -> new AxeItem(VPUTiers.EMERALD, p.attributes(DiggerItem.createAttributes(VPUTiers.EMERALD, 5.5F, -3.1F))));

    public static final DeferredItem EMERALD_SHOVEL = registerItem("emerald_shovel",
            p -> new ShovelItem(VPUTiers.EMERALD, p.attributes(DiggerItem.createAttributes(VPUTiers.EMERALD, 1.5F, -3.0F))));

    public static final DeferredItem EMERALD_HOE = registerItem("emerald_hoe",
            p -> new HoeItem(VPUTiers.EMERALD, p.attributes(DiggerItem.createAttributes(VPUTiers.EMERALD, -2.5F, -0.5F))));

    public static final DeferredItem CRAFTING_TABLE_ON_A_STICK = registerItem("crafting_table_on_a_stick",
            p -> new CraftingStickItem(p.stacksTo(1)));

    public static final DeferredItem EMERALD_HELMET = registerEmeraldArmor("emerald_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem EMERALD_CHESTPLATE = registerEmeraldArmor("emerald_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem EMERALD_LEGGINGS = registerEmeraldArmor("emerald_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem EMERALD_BOOTS = registerEmeraldArmor("emerald_boots", ArmorItem.Type.BOOTS);

    public static final DeferredItem EMERALD_HORSE_ARMOR = registerItem("emerald_horse_armor",
            p -> new AnimalArmorItem(VPUArmorMaterials.EMERALD, AnimalArmorItem.BodyType.EQUESTRIAN, false, p.stacksTo(1)));

    private static DeferredItem registerEmeraldArmor(String name, ArmorItem.Type type) {
        return registerItem(name, p -> new ArmorItem(VPUArmorMaterials.EMERALD, type,
                p.durability(type.getDurability(VPUArmorMaterials.EMERALD_DURABILITY))));
    }

    static DeferredItem registerItem(String name, Function<Item.Properties, Item> function) {
        return Vanillaplusutils.items.register(name, function).asDeferredItem();
    }

    public static void register() {
        VPUCobblemonItems.register();
        VPUBackportItems.register();
    }
}