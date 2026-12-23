package com.misterd.vpu.network;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record TrowelLengthPacket(boolean longer) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TrowelLengthPacket> TYPE =
            new CustomPacketPayload.Type<>(Vanillaplusutils.id("trowel_length"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TrowelLengthPacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, TrowelLengthPacket::longer, TrowelLengthPacket::new);

    @Override
    public CustomPacketPayload.Type<TrowelLengthPacket> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player, TrowelLengthPacket packet) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof BuildersTrowelItem)) return;

        BuildersTrowelItem.changeLength(stack, packet.longer());
        player.displayClientMessage(Component.translatable("message.vpu.builders_trowel.length", BuildersTrowelItem.getLength(stack)), true);
    }
}