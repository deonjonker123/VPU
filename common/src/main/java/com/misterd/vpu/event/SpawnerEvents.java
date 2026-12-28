package com.misterd.vpu.event;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.util.SpawnerUpgrade;
import com.misterd.vpu.util.VPUFeatures;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.UseBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
        if (!VPUFeatures.config().spawners) return;

        Level level = event.getLevel();
        Player player = event.getPlayer();
        BlockPos pos = event.getHitResult().getBlockPos();
        ItemStack stack = player.getItemInHand(event.getHand());

        boolean breath = stack.is(Items.DRAGON_BREATH);
        boolean comparator = stack.is(Items.COMPARATOR) && !player.isShiftKeyDown();
        if (!breath && !comparator) return;
        if (!(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) return;
        if (!player.mayUseItemAt(pos, event.getHitResult().getDirection(), stack)) return;

        CompoundTag tag = spawner.saveCustomOnly(level.registryAccess());
        if (!(breath ? addBreath(tag) : addComparator(tag))) return;

        if (level instanceof ServerLevel serverLevel) {
            applyUpgrade(serverLevel, pos, spawner, tag);
            if (breath) {
                playEffects(serverLevel, pos, SoundEvents.BOTTLE_EMPTY, ParticleTypes.WITCH);
                VPUAdvancements.award(player, VPUAdvancements.SPAWNER_UPGRADE);
                if (SpawnerUpgrade.getLevel(tag) == SpawnerUpgrade.MAX_LEVEL) VPUAdvancements.award(player, VPUAdvancements.SPAWNER_MAX);
            } else {
                playEffects(serverLevel, pos, SoundEvents.COMPARATOR_CLICK, DustParticleOptions.REDSTONE);
                VPUAdvancements.award(player, VPUAdvancements.SPAWNER_REDSTONE);
            }
            stack.consume(1, player);
            if (breath && !player.hasInfiniteMaterials()) player.getInventory().placeItemBackInInventory(new ItemStack(Items.GLASS_BOTTLE));
        }

        event.setResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
    }

    private static boolean addBreath(CompoundTag tag) {
        if (!SpawnerUpgrade.canUpgrade(tag)) return false;

        SpawnerUpgrade.setLevel(tag, SpawnerUpgrade.getLevel(tag) + 1);
        return true;
    }

    private static boolean addComparator(CompoundTag tag) {
        if (SpawnerUpgrade.hasRedstoneControl(tag)) return false;

        SpawnerUpgrade.addRedstoneControl(tag);
        return true;
    }

    private static void applyUpgrade(ServerLevel level, BlockPos pos, SpawnerBlockEntity spawner, CompoundTag tag) {
        spawner.loadCustomOnly(tag, level.registryAccess());
        spawner.setChanged();
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, 3);
    }

    private static void playEffects(ServerLevel level, BlockPos pos, SoundEvent sound, ParticleOptions particle) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 30, 0.4, 0.4, 0.4, 0.0);
    }
}