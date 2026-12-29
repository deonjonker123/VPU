package com.misterd.vpu.gui;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.gui.custom.FilteredHopperMenu;
import com.misterd.vpu.gui.custom.ReinforcedChestMenu;
import com.misterd.vpu.gui.custom.ReinforcedShulkerBoxMenu;
import net.blay09.mods.balm.api.menu.BalmMenuFactory;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class VPUMenuTypes {
    public static final Holder<MenuType<FilteredHopperMenu>> FILTERED_HOPPER_MENU =
            Vanillaplusutils.menuTypes.register("filtered_hopper_menu", new BalmMenuFactory<FilteredHopperMenu, Unit>() {
                @Override
                public FilteredHopperMenu create(int containerId, Inventory inventory, Unit data) {
                    return new FilteredHopperMenu(containerId, inventory);
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, Unit> getStreamCodec() {
                    return StreamCodec.unit(Unit.INSTANCE);
                }
            }).asHolder();

    public static final Holder<MenuType<ReinforcedChestMenu>> REINFORCED_CHEST_MENU =
            Vanillaplusutils.menuTypes.register("reinforced_chest_menu", new BalmMenuFactory<ReinforcedChestMenu, Integer>() {
                @Override
                public ReinforcedChestMenu create(int containerId, Inventory inventory, Integer slotCount) {
                    return new ReinforcedChestMenu(containerId, inventory, slotCount);
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, Integer> getStreamCodec() {
                    return ByteBufCodecs.VAR_INT.cast();
                }
            }).asHolder();

    public static final Holder<MenuType<ReinforcedChestMenu>> REINFORCED_SHULKER_BOX_MENU =
            Vanillaplusutils.menuTypes.register("reinforced_shulker_box_menu", new BalmMenuFactory<ReinforcedChestMenu, Unit>() {
                @Override
                public ReinforcedChestMenu create(int containerId, Inventory inventory, Unit data) {
                    return new ReinforcedShulkerBoxMenu(containerId, inventory);
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, Unit> getStreamCodec() {
                    return StreamCodec.unit(Unit.INSTANCE);
                }
            }).asHolder();

    public static void register() {}
}