package com.misterd.vpu.item;

import com.misterd.vpu.tag.VPUItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

public class VPUToolMaterials {
    private static final int PAXEL_DURABILITY_MULTIPLIER = 3;

    public static final ToolMaterial EMERALD = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 750, 7.0F, 2.5F, 18, VPUItemTags.EMERALD_TOOL_MATERIALS);

    public static ToolMaterial forPaxel(ToolMaterial material) {
        return new ToolMaterial(material.incorrectBlocksForDrops(), material.durability() * PAXEL_DURABILITY_MULTIPLIER, material.speed(),
                material.attackDamageBonus(), material.enchantmentValue(), material.repairItems());
    }
}
