package com.misterd.vpu.network;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.DeathTrip;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record TripHomePacket() implements CustomPacketPayload {

    public static final TripHomePacket INSTANCE = new TripHomePacket();

    public static final CustomPacketPayload.Type<TripHomePacket> TYPE =
            new CustomPacketPayload.Type<>(Vanillaplusutils.id("trip_home"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TripHomePacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<TripHomePacket> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player, TripHomePacket packet) {
        if (player.isAlive() && !player.isSpectator()) DeathTrip.goHome(player);
    }
}