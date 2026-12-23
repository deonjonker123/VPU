package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;

public class VPUArmorMaterials {
    public static final int EMERALD_DURABILITY = 24;

    public static final Holder<ArmorMaterial> EMERALD = Vanillaplusutils.armorMaterials.register("emerald",
            id -> new ArmorMaterial(
                    Map.of(
                            ArmorItem.Type.BOOTS, 3,
                            ArmorItem.Type.LEGGINGS, 5,
                            ArmorItem.Type.CHESTPLATE, 7,
                            ArmorItem.Type.HELMET, 2,
                            ArmorItem.Type.BODY, 7),
                    18,
                    SoundEvents.ARMOR_EQUIP_DIAMOND,
                    () -> Ingredient.of(Items.EMERALD),
                    List.of(new ArmorMaterial.Layer(id)),
                    1.0F,
                    0.0F));

    public static void register() {}
}