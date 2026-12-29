package com.misterd.vpu.fabric;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUCopperBlocks;
import com.misterd.vpu.block.VPUCopperBlocks.CopperSlab;
import com.misterd.vpu.block.VPUDecorBlocks;
import com.misterd.vpu.block.VPUPostBlocks;
import com.misterd.vpu.block.VPUPostBlocks.CopperPost;
import com.misterd.vpu.util.ElytraSlot;
import com.misterd.vpu.util.ShulkerBoxInteractions;
import com.misterd.vpu.util.VPUFuels;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;

import java.util.List;
import java.util.Map;

public class FabricVanillaplusutils implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(Vanillaplusutils.MOD_ID, EmptyLoadContext.INSTANCE, Vanillaplusutils::initialize);
        VPUFuels.register();
        ShulkerBoxInteractions.register();
        registerCopperBlocks(VPUBlocks.COPPER_SCONCES, VPUBlocks.WAXED_COPPER_SCONCES);
        registerCopperBlocks(VPUDecorBlocks.COPPER_BRAZIERS, VPUDecorBlocks.WAXED_COPPER_BRAZIERS);
        registerCopperSlabs(VPUCopperBlocks.COPPER_VERTICAL_SLABS);
        registerCopperSlabs(VPUCopperBlocks.CUT_COPPER_VERTICAL_SLABS);
        registerCopperPosts(VPUPostBlocks.COPPER_POSTS);
        registerCopperPosts(VPUPostBlocks.CUT_COPPER_POSTS);
        registerElytraSlot();
        DefaultItemComponentEvents.MODIFY.register(FabricVanillaplusutils::modifyComponents);
    }

    private static void registerElytraSlot() {
        if (!ElytraSlot.isActive()) return;
        ModContainer mod = FabricLoader.getInstance().getModContainer(Vanillaplusutils.MOD_ID).orElseThrow();
        ResourceManagerHelper.registerBuiltinResourcePack(Vanillaplusutils.id(ElytraSlot.PACK), mod,
                Component.translatable("pack.vpu.elytra_slot"), ResourcePackActivationType.ALWAYS_ENABLED);
    }

    private static void registerCopperBlocks(Map<WeatherState, DeferredBlock> blocks, Map<WeatherState, DeferredBlock> waxedBlocks) {
        WeatherState[] states = WeatherState.values();
        for (int i = 1; i < states.length; i++) {
            OxidizableBlocksRegistry.registerOxidizableBlockPair(blocks.get(states[i - 1]).asBlock(), blocks.get(states[i]).asBlock());
        }
        blocks.forEach((state, block) ->
                OxidizableBlocksRegistry.registerWaxableBlockPair(block.asBlock(), waxedBlocks.get(state).asBlock()));
    }

    private static void registerCopperSlabs(List<CopperSlab> slabs) {
        for (int i = 1; i < slabs.size(); i++) {
            OxidizableBlocksRegistry.registerOxidizableBlockPair(slabs.get(i - 1).slab().asBlock(), slabs.get(i).slab().asBlock());
        }
        slabs.forEach(copper -> OxidizableBlocksRegistry.registerWaxableBlockPair(copper.slab().asBlock(), copper.waxedSlab().asBlock()));
    }

    private static void registerCopperPosts(List<CopperPost> posts) {
        for (int i = 1; i < posts.size(); i++) {
            OxidizableBlocksRegistry.registerOxidizableBlockPair(posts.get(i - 1).post().asBlock(), posts.get(i).post().asBlock());
        }
        posts.forEach(copper -> OxidizableBlocksRegistry.registerWaxableBlockPair(copper.post().asBlock(), copper.waxedPost().asBlock()));
    }

    private static void modifyComponents(DefaultItemComponentEvents.ModifyContext context) {
        context.modify(Items.POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        context.modify(Items.SPLASH_POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        context.modify(Items.LINGERING_POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        context.modify(Items.WATER_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        context.modify(Items.LAVA_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        context.modify(Items.MILK_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
        context.modify(Items.POWDER_SNOW_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));
    }
}