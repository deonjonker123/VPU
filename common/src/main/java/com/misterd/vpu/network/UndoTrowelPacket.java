package com.misterd.vpu.network;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.misterd.vpu.util.TrowelUndo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record UndoTrowelPacket() implements CustomPacketPayload {

    public static final UndoTrowelPacket INSTANCE = new UndoTrowelPacket();

    public static final CustomPacketPayload.Type<UndoTrowelPacket> TYPE =
            new CustomPacketPayload.Type<>(Vanillaplusutils.id("undo_trowel"));

    public static final StreamCodec<RegistryFriendlyByteBuf, UndoTrowelPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<UndoTrowelPacket> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player, UndoTrowelPacket packet) {
        if (!player.isSpectator() && player.mayBuild() && BuildersTrowelItem.isHeldBy(player)) TrowelUndo.undo(player);
    }
}