package com.misterd.vpu;

import com.misterd.vpu.block.*;
import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.compat.cobblemon.RepelCandles;
import com.misterd.vpu.compat.separatedleaves.SeparatedLeavesCompat;
import com.misterd.vpu.entity.VPUEntities;
import com.misterd.vpu.event.*;
import com.misterd.vpu.gui.VPUMenuTypes;
import com.misterd.vpu.item.VPUArmorMaterials;
import com.misterd.vpu.item.VPUCreativeTabs;
import com.misterd.vpu.item.VPUDataComponents;
import com.misterd.vpu.item.VPUItems;
import com.misterd.vpu.network.VPUNetwork;
import com.misterd.vpu.util.DeathTrip;
import com.misterd.vpu.util.Spirits;
import com.misterd.vpu.util.TreeFelling;
import com.misterd.vpu.util.TrowelUndo;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.core.BalmRegistrar;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.blay09.mods.balm.core.component.BalmDataComponentTypeRegistrar;
import net.blay09.mods.balm.world.entity.BalmEntityTypeRegistrar;
import net.blay09.mods.balm.world.inventory.BalmMenuTypeRegistrar;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.entity.BalmBlockEntityTypeRegistrar;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

public class Vanillaplusutils {
    public static final String MOD_ID = "vpu";

    public static BalmBlockRegistrar blocks;
    public static BalmBlockEntityTypeRegistrar blockEntityTypes;
    public static BalmEntityTypeRegistrar entityTypes;
    public static BalmMenuTypeRegistrar menuTypes;
    public static BalmRegistrar.Scoped<ArmorMaterial> armorMaterials;
    public static BalmDataComponentTypeRegistrar dataComponents;
    public static BalmItemRegistrar items;
    public static BalmCreativeModeTabRegistrar creativeTabs;

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static VanillaplusutilsConfig config() {
        return Balm.getConfig().getActiveConfig(VanillaplusutilsConfig.class);
    }

    public static void initialize(BalmRegistrars registrars) {
        Balm.getConfig().registerConfig(VanillaplusutilsConfig.class);
        VPUNetwork.register();

        registrars.blocks(registrar -> {
            blocks = registrar;
            VPUBlocks.register();
            VPUCopperBlocks.register();
            VPUBackportBlocks.register();
            VPUPostBlocks.register();
            VPUGlassBlocks.register();
        });
        registrars.poiTypes(VPUCobblemonBlocks::registerPoiTypes);
        registrars.blockEntityTypes(registrar -> {
            blockEntityTypes = registrar;
            VPUBlockEntities.register();
        });
        registrars.entityTypes(registrar -> {
            entityTypes = registrar;
            VPUEntities.register();
        });
        registrars.menuTypes(registrar -> {
            menuTypes = registrar;
            VPUMenuTypes.register();
        });
        registrars.registrar(Registries.ARMOR_MATERIAL, registrar -> {
            armorMaterials = registrar;
            VPUArmorMaterials.register();
        });
        registrars.dataComponentTypes(registrar -> {
            dataComponents = registrar;
            VPUDataComponents.register();
        });
        registrars.items(registrar -> {
            items = registrar;
            VPUItems.register();
        });
        registrars.creativeModeTabs(registrar -> {
            creativeTabs = registrar;
            VPUCreativeTabs.register();
        });

        ChestUpgradeEvents.register();
        NameTagEvents.register();
        AnvilEvents.register();
        LadderEvents.register();
        HarvestEvents.register();
        TrowelUndo.register();
        TreeFelling.register();
        SeparatedLeavesCompat.register();
        DeathTrip.register();
        Spirits.register();
        if (Balm.isModLoaded(VPUCobblemonBlocks.COBBLEMON)) RepelCandles.register();
    }
}