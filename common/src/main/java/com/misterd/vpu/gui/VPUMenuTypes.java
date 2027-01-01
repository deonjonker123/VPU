package com.misterd.vpu.gui;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.gui.custom.FilteredHopperMenu;
import com.misterd.vpu.gui.custom.ReinforcedShulkerBoxMenu;
import net.blay09.mods.balm.api.menu.BalmMenuFactory;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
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

    public static final Holder<MenuType<ReinforcedShulkerBoxMenu>> REINFORCED_SHULKER_BOX_MENU =
            Vanillaplusutils.menuTypes.register("reinforced_shulker_box_menu", new BalmMenuFactory<ReinforcedShulkerBoxMenu, Unit>() {
                @Override
                public ReinforcedShulkerBoxMenu create(int containerId, Inventory inventory, Unit data) {
                    return new ReinforcedShulkerBoxMenu(containerId, inventory);
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, Unit> getStreamCodec() {
                    return StreamCodec.unit(Unit.INSTANCE);
                }
            }).asHolder();

    public static void register() {}
}