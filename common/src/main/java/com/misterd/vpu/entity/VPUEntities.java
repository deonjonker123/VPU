package com.misterd.vpu.entity;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.entity.custom.ObsidianBoat;
import com.misterd.vpu.entity.custom.ObsidianChestBoat;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class VPUEntities {
    public static final Holder<EntityType<ObsidianBoat>> OBSIDIAN_BOAT = Vanillaplusutils.entityTypes.register("obsidian_boat",
            () -> EntityType.Builder.<ObsidianBoat>of(ObsidianBoat::new, MobCategory.MISC)
                    .sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).noLootTable().fireImmune()).asHolder();

    public static final Holder<EntityType<ObsidianChestBoat>> OBSIDIAN_CHEST_BOAT = Vanillaplusutils.entityTypes.register("obsidian_chest_boat",
            () -> EntityType.Builder.<ObsidianChestBoat>of(ObsidianChestBoat::new, MobCategory.MISC)
                    .sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).noLootTable().fireImmune()).asHolder();

    public static void register() {}
}