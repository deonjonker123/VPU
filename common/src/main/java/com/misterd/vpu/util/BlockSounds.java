package com.misterd.vpu.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class BlockSounds {

    public static void playPlace(Level level, BlockPos pos, BlockState state) {
        BlockSoundSet sounds = state.getSounds(level);
        play(level, pos, sounds, sounds.placeSound());
    }

    public static void playBreak(Level level, BlockPos pos, BlockState state) {
        BlockSoundSet sounds = state.getSounds(level);
        play(level, pos, sounds, sounds.breakSound());
    }

    private static void play(Level level, BlockPos pos, BlockSoundSet sounds, Optional<Holder<SoundEvent>> sound) {
        sound.ifPresent(event -> level.playSound(null, pos, event, SoundSource.BLOCKS, getVolume(sounds), getPitch(sounds)));
    }

    public static float getVolume(BlockSoundSet sounds) {
        return (sounds.volume() + 1.0F) / 2.0F;
    }

    public static float getPitch(BlockSoundSet sounds) {
        return sounds.pitch() * 0.8F;
    }
}
