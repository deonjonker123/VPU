package com.misterd.vpu.neoforge;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.util.ElytraSlot;
import com.misterd.vpu.util.ShulkerBoxInteractions;
import com.misterd.vpu.util.VPUFuels;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.items.VanillaHopperItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

@Mod(Vanillaplusutils.MOD_ID)
public class NeoForgeVanillaplusutils {

    public NeoForgeVanillaplusutils(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);
        Balm.initializeMod(Vanillaplusutils.MOD_ID, context, Vanillaplusutils::initialize);
        modEventBus.addListener(FMLCommonSetupEvent.class, event -> {
            event.enqueueWork(VPUFuels::register);
            event.enqueueWork(ShulkerBoxInteractions::register);
        });
        modEventBus.addListener(RegisterCapabilitiesEvent.class, NeoForgeVanillaplusutils::registerCapabilities);
        modEventBus.addListener(ModifyDefaultComponentsEvent.class, NeoForgeVanillaplusutils::modifyComponents);
        modEventBus.addListener(AddPackFindersEvent.class, NeoForgeVanillaplusutils::registerElytraSlot);
        NeoForge.EVENT_BUS.addListener(BlockDropsEvent.class, NeoForgeVanillaplusutils::removeSpawnerExperience);
    }

    private static void registerElytraSlot(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA || !ElytraSlot.isActive()) return;
        event.addPackFinders(Vanillaplusutils.id("resourcepacks/" + ElytraSlot.PACK), PackType.SERVER_DATA,
                Component.translatable("pack.vpu.elytra_slot"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VPUBlockEntities.KILN_BE.get(), (kiln, side) -> new SidedInvWrapper(kiln, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VPUBlockEntities.FILTERED_HOPPER_BE.get(), (hopper, side) -> new VanillaHopperItemHandler(hopper));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VPUBlockEntities.FAST_HOPPER_BE.get(), (hopper, side) -> new VanillaHopperItemHandler(hopper));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VPUBlockEntities.REINFORCED_BARREL_BE.get(), (barrel, side) -> new InvWrapper(barrel));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VPUBlockEntities.REINFORCED_SHULKER_BOX_BE.get(), (box, side) -> new SidedInvWrapper(box, side));
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, blockEntity, side) -> new InvWrapper(ChestBlock.getContainer((ChestBlock) state.getBlock(), state, level, pos, true)), VPUBlocks.REINFORCED_CHEST.asBlock());
    }

    private static void modifyComponents(ModifyDefaultComponentsEvent event) {
        event.modify(Items.POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        event.modify(Items.SPLASH_POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        event.modify(Items.LINGERING_POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        event.modify(Items.WATER_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        event.modify(Items.LAVA_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        event.modify(Items.MILK_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        event.modify(Items.POWDER_SNOW_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
    }

    private static void removeSpawnerExperience(BlockDropsEvent event) {
        if (!event.getState().is(Blocks.SPAWNER)) return;
        if (event.getDrops().stream().anyMatch(drop -> drop.getItem().is(Items.SPAWNER))) event.setDroppedExperience(0);
    }
}