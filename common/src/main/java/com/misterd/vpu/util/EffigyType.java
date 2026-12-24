package com.misterd.vpu.util;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.tag.VPUBiomeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;

import java.util.Set;

public enum EffigyType {
    ZOMBIE(Items.ROTTEN_FLESH, Set.of(EntityType.ZOMBIE, EntityType.HUSK)),
    SKELETON(Items.BONE, Set.of(EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED)),
    CREEPER(Items.GUNPOWDER, Set.of(EntityType.CREEPER)),
    SPIDER(Items.SPIDER_EYE, Set.of(EntityType.SPIDER, EntityType.CAVE_SPIDER));

    private final Item carvingItem;
    private final Set<EntityType<?>> mobs;

    EffigyType(Item carvingItem, Set<EntityType<?>> mobs) {
        this.carvingItem = carvingItem;
        this.mobs = mobs;
    }

    public Item getCarvingItem() {
        return carvingItem;
    }

    public boolean matches(EntityType<?> type) {
        return mobs.contains(type);
    }

    public EntityType<?> pickMob(ServerLevel level, BlockPos pos) {
        VanillaplusutilsConfig.Effigies config = Vanillaplusutils.config().effigies;
        Holder<Biome> biome = level.getBiome(pos);
        RandomSource random = level.getRandom();

        return switch (this) {
            case ZOMBIE -> biome.is(VPUBiomeTags.HUSK_EFFIGY_SPAWNS) && random.nextInt(100) < config.huskPercent
                    ? EntityType.HUSK : EntityType.ZOMBIE;
            case SKELETON -> {
                if (biome.is(VPUBiomeTags.STRAY_EFFIGY_SPAWNS) && random.nextInt(100) < config.strayPercent) yield EntityType.STRAY;
                if (biome.is(VPUBiomeTags.BOGGED_EFFIGY_SPAWNS) && random.nextInt(100) < config.boggedPercent) yield EntityType.BOGGED;
                yield EntityType.SKELETON;
            }
            case CREEPER -> EntityType.CREEPER;
            case SPIDER -> random.nextInt(100) < config.caveSpiderPercent ? EntityType.CAVE_SPIDER : EntityType.SPIDER;
        };
    }
}