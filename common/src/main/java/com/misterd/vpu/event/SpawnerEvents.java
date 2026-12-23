package com.misterd.vpu.event;

import com.misterd.vpu.util.SpawnerUpgrade;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.UseBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SpawnerEvents {

    public static void register() {
        Balm.getEvents().onEvent(UseBlockEvent.class, SpawnerEvents::onUseBlock);
    }

    private static void onUseBlock(UseBlockEvent event) {
        Level level = event.getLevel();
        Player player = event.getPlayer();
        BlockPos pos = event.getHitResult().getBlockPos();
        ItemStack stack = player.getItemInHand(event.getHand());

        if (!stack.is(Items.DRAGON_BREATH) || !(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) return;
        if (!player.mayUseItemAt(pos, event.getHitResult().getDirection(), stack)) return;

        CompoundTag tag = spawner.saveCustomOnly(level.registryAccess());
        SpawnerUpgrade current = SpawnerUpgrade.of(tag);
        SpawnerUpgrade next = current == null ? null : current.next();
        if (next == null) return;

        if (level instanceof ServerLevel serverLevel) upgrade(serverLevel, pos, spawner, tag, next, player, stack);

        event.setResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
    }

    private static void upgrade(ServerLevel level, BlockPos pos, SpawnerBlockEntity spawner, CompoundTag tag, SpawnerUpgrade upgrade, Player player, ItemStack stack) {
        upgrade.applyTo(tag);
        spawner.loadCustomOnly(tag, level.registryAccess());
        spawner.setChanged();
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, 3);

        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 30, 0.4, 0.4, 0.4, 0.0);

        stack.consume(1, player);
        if (!player.hasInfiniteMaterials()) player.getInventory().placeItemBackInInventory(new ItemStack(Items.GLASS_BOTTLE));
    }
}