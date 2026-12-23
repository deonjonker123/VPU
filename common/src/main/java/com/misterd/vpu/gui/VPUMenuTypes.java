package com.misterd.vpu.gui;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.gui.custom.FilteredHopperMenu;
import com.misterd.vpu.gui.custom.TieredChestMenu;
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

    public static final Holder<MenuType<TieredChestMenu>> TIERED_CHEST_MENU =
            Vanillaplusutils.menuTypes.register("tiered_chest_menu", new BalmMenuFactory<TieredChestMenu, Integer>() {
                @Override
                public TieredChestMenu create(int containerId, Inventory inventory, Integer rows) {
                    return new TieredChestMenu(containerId, inventory, rows);
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, Integer> getStreamCodec() {
                    return ByteBufCodecs.VAR_INT.cast();
                }
            }).asHolder();

    public static void register() {}
}