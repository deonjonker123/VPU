package com.misterd.vpu.network;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public record TrowelLockPacket(int slot) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TrowelLockPacket> TYPE =
            new CustomPacketPayload.Type<>(Vanillaplusutils.id("trowel_lock"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TrowelLockPacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, TrowelLockPacket::slot, TrowelLockPacket::new);

    @Override
    public CustomPacketPayload.Type<TrowelLockPacket> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player, TrowelLockPacket packet) {
        ItemStack stack = player.getMainHandItem();
        int slot = packet.slot();
        if (!(stack.getItem() instanceof BuildersTrowelItem) || !Inventory.isHotbarSlot(slot)) return;

        BuildersTrowelItem.toggleSlotLock(stack, slot);
        String message = BuildersTrowelItem.isSlotLocked(stack, slot) ? "message.vpu.builders_trowel.locked" : "message.vpu.builders_trowel.unlocked";
        player.displayClientMessage(Component.translatable(message, slot + 1), true);
        VPUAdvancements.award(player, VPUAdvancements.TROWEL_LOCK);
    }
}