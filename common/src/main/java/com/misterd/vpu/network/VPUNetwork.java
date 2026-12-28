package com.misterd.vpu.network;

import net.blay09.mods.balm.api.Balm;

public class VPUNetwork {
    public static void register() {
        Balm.networking().registerServerboundPacket(NameTagNamePacket.TYPE, NameTagNamePacket.class,
                NameTagNamePacket.STREAM_CODEC, NameTagNamePacket::handle);
        Balm.networking().registerServerboundPacket(TrowelLengthPacket.TYPE, TrowelLengthPacket.class,
                TrowelLengthPacket.STREAM_CODEC, TrowelLengthPacket::handle);
        Balm.networking().registerServerboundPacket(TrowelLockPacket.TYPE, TrowelLockPacket.class,
                TrowelLockPacket.STREAM_CODEC, TrowelLockPacket::handle);
        Balm.networking().registerServerboundPacket(UndoTrowelPacket.TYPE, UndoTrowelPacket.class,
                UndoTrowelPacket.STREAM_CODEC, UndoTrowelPacket::handle);
        Balm.networking().registerServerboundPacket(OpenCraftingStickPacket.TYPE, OpenCraftingStickPacket.class,
                OpenCraftingStickPacket.STREAM_CODEC, OpenCraftingStickPacket::handle);
        Balm.networking().registerServerboundPacket(TripHomePacket.TYPE, TripHomePacket.class,
                TripHomePacket.STREAM_CODEC, TripHomePacket::handle);
    }
}