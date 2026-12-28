package com.misterd.vpu.client;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.misterd.vpu.item.custom.CraftingStickItem;
import com.misterd.vpu.network.OpenCraftingStickPacket;
import com.misterd.vpu.network.TripHomePacket;
import com.misterd.vpu.network.UndoTrowelPacket;
import com.misterd.vpu.util.DeathTrip;
import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.kuma.api.InputBinding;
import net.blay09.mods.kuma.api.KeyConflictContext;
import net.blay09.mods.kuma.api.Kuma;
import net.blay09.mods.kuma.api.ManagedKeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class VPUKeyMappings {

    public static ManagedKeyMapping REROLL_TRADES;
    public static ManagedKeyMapping REROLL_ENCHANTMENTS;
    public static ManagedKeyMapping OPEN_CRAFTING_STICK;
    public static ManagedKeyMapping UNDO_TROWEL;
    public static ManagedKeyMapping TRIP_HOME;

    private static ManagedKeyMapping registerScreenKey(String name, int key) {
        return Kuma.createKeyMapping(Vanillaplusutils.id(name))
                .withContext(KeyConflictContext.SCREEN)
                .withDefault(InputBinding.key(key))
                .build();
    }

    private static boolean openCraftingStick() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !CraftingStickItem.isCarriedBy(player)) return false;

        Balm.networking().sendToServer(OpenCraftingStickPacket.INSTANCE);
        return true;
    }

    private static boolean undoTrowel() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!UNDO_TROWEL.isDown() || player == null || !BuildersTrowelItem.isHeldBy(player)) return false;

        Balm.networking().sendToServer(UndoTrowelPacket.INSTANCE);
        return true;
    }

    private static boolean tripHome() {
        if (!TRIP_HOME.isDown() || Minecraft.getInstance().player == null) return false;
        if (!DeathTrip.config().enabled || !DeathTrip.config().tripHome) return false;

        Balm.networking().sendToServer(TripHomePacket.INSTANCE);
        return true;
    }

    public static void register() {
        REROLL_TRADES = registerScreenKey("reroll_trades", InputConstants.KEY_G);
        REROLL_ENCHANTMENTS = registerScreenKey("reroll_enchantments", InputConstants.KEY_H);
        OPEN_CRAFTING_STICK = Kuma.createKeyMapping(Vanillaplusutils.id("open_crafting_stick"))
                .withContext(KeyConflictContext.WORLD)
                .withDefault(InputBinding.key(InputConstants.KEY_V))
                .handleWorldInput(event -> openCraftingStick())
                .build();
        UNDO_TROWEL = Kuma.createKeyMapping(Vanillaplusutils.id("undo_trowel"))
                .withContext(KeyConflictContext.WORLD)
                .withDefault(InputBinding.key(InputConstants.KEY_Z))
                .disableKeyRepeat()
                .handleWorldInput(event -> undoTrowel())
                .build();
        TRIP_HOME = Kuma.createKeyMapping(Vanillaplusutils.id("trip_home"))
                .withContext(KeyConflictContext.WORLD)
                .withDefault(InputBinding.key(InputConstants.KEY_B))
                .disableKeyRepeat()
                .handleWorldInput(event -> tripHome())
                .build();
    }
}