package com.misterd.vpu.item;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;

public class VPUDataComponents {
    public static final Holder<DataComponentType<Integer>> TROWEL_LENGTH = Vanillaplusutils.dataComponents.register("trowel_length",
            Codec.intRange(1, BuildersTrowelItem.MAX_LENGTH), ByteBufCodecs.VAR_INT).asHolder();

    public static final Holder<DataComponentType<Integer>> TROWEL_LOCKED_SLOTS = Vanillaplusutils.dataComponents.register("trowel_locked_slots",
            Codec.intRange(0, BuildersTrowelItem.ALL_SLOTS_LOCKED), ByteBufCodecs.VAR_INT).asHolder();

    public static final Holder<DataComponentType<Integer>> STORED_XP = Vanillaplusutils.dataComponents.register("stored_xp",
            Codec.intRange(0, Integer.MAX_VALUE), ByteBufCodecs.VAR_INT).asHolder();

    public static final Holder<DataComponentType<GlobalPos>> BERRY_TARGET = Vanillaplusutils.dataComponents.register("berry_target",
            GlobalPos.CODEC, GlobalPos.STREAM_CODEC).asHolder();

    public static void register() {}
}