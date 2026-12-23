package com.misterd.vpu.compat.jade;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.SpawnerUpgrade;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum SpawnerUpgradeProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = Vanillaplusutils.id("spawner_upgrade");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getBlockEntity() instanceof SpawnerBlockEntity spawner) {
            tooltip.addAll(SpawnerUpgrade.tooltip(spawner.saveCustomOnly(accessor.getLevel().registryAccess())));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}