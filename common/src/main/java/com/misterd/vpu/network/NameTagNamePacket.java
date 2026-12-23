package com.misterd.vpu.network;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.advancement.VPUAdvancements;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public record NameTagNamePacket(String name) implements CustomPacketPayload {

    public static final int MAX_LENGTH = 50;

    public static final CustomPacketPayload.Type<NameTagNamePacket> TYPE =
            new CustomPacketPayload.Type<>(Vanillaplusutils.id("name_tag_name"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NameTagNamePacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.stringUtf8(MAX_LENGTH), NameTagNamePacket::name, NameTagNamePacket::new);

    @Override
    public CustomPacketPayload.Type<NameTagNamePacket> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player, NameTagNamePacket packet) {
        ItemStack stack = player.getMainHandItem();
        String name = StringUtil.filterText(packet.name()).trim();
        if (!stack.is(Items.NAME_TAG) || StringUtil.isBlank(name)) return;

        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        VPUAdvancements.award(player, VPUAdvancements.NAME_TAG);
    }
}