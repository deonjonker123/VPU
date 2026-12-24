package com.misterd.vpu.advancement;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class VPUAdvancements {
    public static final String CRITERION = "done";

    public static final String ROOT = "root";
    public static final String NAME_TAG = "name_tag";
    public static final String CHEST_UPGRADE = "chest_upgrade";
    public static final String TROWEL_ROW = "trowel_row";
    public static final String TROWEL_LOCK = "trowel_lock";
    public static final String EFFIGY = "effigy";
    public static final String REAPING = "reaping";
    public static final String SPAWNER_PICKUP = "spawner_pickup";
    public static final String SPAWNER_UPGRADE = "spawner_upgrade";
    public static final String SPAWNER_MAX = "spawner_max";
    public static final String SPAWNER_REDSTONE = "spawner_redstone";
    public static final String REROLL_ENCHANTMENTS = "reroll_enchantments";
    public static final String CATALYST = "catalyst";
    public static final String EXTRACT_ENCHANTMENT = "extract_enchantment";
    public static final String REROLL_TRADES = "reroll_trades";
    public static final String ANVIL_REPAIR = "anvil_repair";

    public static void award(Player player, String name) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        AdvancementHolder advancement = serverPlayer.server.getAdvancements().get(Vanillaplusutils.id(name));
        if (advancement != null) serverPlayer.getAdvancements().award(advancement, CRITERION);
    }
}