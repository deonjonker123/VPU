package com.misterd.vpu.network;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.custom.CraftingStickItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record OpenCraftingStickPacket() implements CustomPacketPayload {

    public static final OpenCraftingStickPacket INSTANCE = new OpenCraftingStickPacket();

    public static final CustomPacketPayload.Type<OpenCraftingStickPacket> TYPE =
            new CustomPacketPayload.Type<>(Vanillaplusutils.id("open_crafting_stick"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenCraftingStickPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<OpenCraftingStickPacket> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player, OpenCraftingStickPacket packet) {
        if (!player.isSpectator() && CraftingStickItem.isCarriedBy(player)) CraftingStickItem.openMenu(player);
    }
}