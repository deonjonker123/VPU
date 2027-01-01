package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.tag.VPUItemTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

public class VPUArmorMaterials {
    public static final ArmorMaterial EMERALD = new ArmorMaterial(
            24,
            Map.of(
                    ArmorType.BOOTS, 3,
                    ArmorType.LEGGINGS, 5,
                    ArmorType.CHESTPLATE, 7,
                    ArmorType.HELMET, 2,
                    ArmorType.BODY, 7),
            18,
            SoundEvents.ARMOR_EQUIP_DIAMOND,
            1.0F,
            0.0F,
            VPUItemTags.REPAIRS_EMERALD_ARMOR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, Vanillaplusutils.id("emerald")));
}
