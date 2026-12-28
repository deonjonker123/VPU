package com.misterd.vpu.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeathRecords extends SavedData {
    private static final String NAME = "vpu_deaths";
    private static final Factory<DeathRecords> FACTORY = new Factory<>(DeathRecords::new, DeathRecords::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final Map<UUID, Death> deaths = new HashMap<>();

    private record Death(long time, int streak, boolean open) {}

    public static DeathRecords get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    private static DeathRecords load(CompoundTag tag, HolderLookup.Provider registries) {
        DeathRecords records = new DeathRecords();
        for (String key : tag.getAllKeys()) {
            CompoundTag death = tag.getCompound(key);
            records.deaths.put(UUID.fromString(key), new Death(death.getLong("Time"), death.getInt("Streak"), death.getBoolean("Open")));
        }
        return records;
    }

    public void remember(UUID id, long time, long repeatWindow) {
        Death last = deaths.get(id);
        int streak = last != null && time - last.time() <= repeatWindow ? last.streak() + 1 : 0;
        deaths.put(id, new Death(time, streak, true));
        setDirty();
    }

    public void close(UUID id) {
        Death death = deaths.get(id);
        if (death == null) return;

        deaths.put(id, new Death(death.time(), death.streak(), false));
        setDirty();
    }

    public boolean isOpen(UUID id) {
        Death death = deaths.get(id);
        return death != null && death.open();
    }

    public int getStreak(UUID id) {
        Death death = deaths.get(id);
        return death == null ? 0 : death.streak();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        deaths.forEach((id, death) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Time", death.time());
            entry.putInt("Streak", death.streak());
            entry.putBoolean("Open", death.open());
            tag.put(id.toString(), entry);
        });
        return tag;
    }
}