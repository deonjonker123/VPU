package com.misterd.vpu.event;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.item.custom.ChestUpgradeItem;
import com.misterd.vpu.util.VPUFeatures;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.UseBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.ArrayList;
import java.util.List;

public class ChestUpgradeEvents {

    public static void register() {
        Balm.getEvents().onEvent(UseBlockEvent.class, ChestUpgradeEvents::onUseBlock);
    }

    private static void onUseBlock(UseBlockEvent event) {
        Level level = event.getLevel();
        Player player = event.getPlayer();
        BlockPos pos = event.getHitResult().getBlockPos();
        ItemStack stack = player.getItemInHand(event.getHand());

        if (!(stack.getItem() instanceof ChestUpgradeItem upgrade) || !VPUFeatures.isEnabled(upgrade)) return;
        Block upgradedBlock = upgrade.getUpgradedBlock(level.getBlockState(pos));
        if (upgradedBlock == null) return;
        if (!player.mayUseItemAt(pos, event.getHitResult().getDirection(), stack)) return;

        if (level instanceof ServerLevel serverLevel) tryUpgrade(serverLevel, pos, upgradedBlock, player, stack);

        event.setResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
    }

    private static void tryUpgrade(ServerLevel level, BlockPos pos, Block upgradedBlock, Player player, ItemStack stack) {
        List<RandomizableContainerBlockEntity> containers = getContainers(level, pos);
        if (containers.isEmpty()) return;

        for (RandomizableContainerBlockEntity container : containers) {
            if (!container.canOpen(player)) return;
        }

        Item upgrade = stack.getItem();
        int cost = containers.size();
        if (!player.hasInfiniteMaterials() && player.getInventory().countItem(upgrade) < cost) {
            player.displayClientMessage(Component.translatable("message.vpu.chest_upgrade.not_enough", cost), true);
            return;
        }

        upgradeContainers(level, containers, upgradedBlock, player);
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.hasInfiniteMaterials()) consume(player, stack, upgrade, cost);
        VPUAdvancements.award(player, VPUAdvancements.CHEST_UPGRADE);
    }

    private static List<RandomizableContainerBlockEntity> getContainers(ServerLevel level, BlockPos pos) {
        List<RandomizableContainerBlockEntity> containers = new ArrayList<>();
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container) containers.add(container);

        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(ChestBlock.TYPE)) return containers;
        ChestType type = state.getValue(ChestBlock.TYPE);
        if (type == ChestType.SINGLE) return containers;

        BlockPos otherPos = pos.relative(ChestBlock.getConnectedDirection(state));
        BlockState otherState = level.getBlockState(otherPos);
        if (otherState.is(state.getBlock())
                && otherState.getValue(ChestBlock.TYPE) == type.getOpposite()
                && otherState.getValue(ChestBlock.FACING) == state.getValue(ChestBlock.FACING)
                && level.getBlockEntity(otherPos) instanceof RandomizableContainerBlockEntity other) {
            containers.add(other);
        }
        return containers;
    }

    private static void upgradeContainers(ServerLevel level, List<RandomizableContainerBlockEntity> containers, Block upgradedBlock, Player player) {
        List<CompoundTag> data = new ArrayList<>();
        for (RandomizableContainerBlockEntity container : containers) {
            container.unpackLootTable(player);
            data.add(container.saveWithoutMetadata(level.registryAccess()));
            container.clearContent();
        }

        for (RandomizableContainerBlockEntity container : containers) {
            BlockState state = upgradedBlock.withPropertiesOf(container.getBlockState()).trySetValue(BlockStateProperties.OPEN, false);
            level.setBlock(container.getBlockPos(), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        for (int i = 0; i < containers.size(); i++) {
            BlockEntity upgraded = level.getBlockEntity(containers.get(i).getBlockPos());
            if (upgraded == null) continue;
            upgraded.loadWithComponents(data.get(i), level.registryAccess());
            upgraded.setChanged();
        }
    }

    private static void consume(Player player, ItemStack stack, Item upgrade, int cost) {
        int fromHand = Math.min(cost, stack.getCount());
        stack.shrink(fromHand);
        int remaining = cost - fromHand;
        if (remaining > 0) ContainerHelper.clearOrCountMatchingItems(player.getInventory(), other -> other.is(upgrade), remaining, false);
    }
}