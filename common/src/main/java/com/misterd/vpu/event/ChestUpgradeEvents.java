package com.misterd.vpu.event;

import com.misterd.vpu.item.custom.ChestUpgradeItem;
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
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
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

        if (!(stack.getItem() instanceof ChestUpgradeItem upgrade)) return;
        if (!level.getBlockState(pos).is(upgrade.getBaseChest())) return;
        if (!player.mayUseItemAt(pos, event.getHitResult().getDirection(), stack)) return;

        if (level instanceof ServerLevel serverLevel) tryUpgrade(serverLevel, pos, upgrade, player, stack);

        event.setResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
    }

    private static void tryUpgrade(ServerLevel level, BlockPos pos, ChestUpgradeItem upgrade, Player player, ItemStack stack) {
        List<ChestBlockEntity> chests = getChests(level, pos);
        if (chests.isEmpty()) return;

        for (ChestBlockEntity chest : chests) {
            if (!chest.canOpen(player)) return;
        }

        int cost = chests.size();
        if (!player.hasInfiniteMaterials() && player.getInventory().countItem(upgrade) < cost) {
            player.displayClientMessage(Component.translatable("message.vpu.chest_upgrade.not_enough", cost), true);
            return;
        }

        upgradeChests(level, chests, upgrade.getUpgradedChest(), player);
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.hasInfiniteMaterials()) consume(player, stack, upgrade, cost);
    }

    private static List<ChestBlockEntity> getChests(ServerLevel level, BlockPos pos) {
        List<ChestBlockEntity> chests = new ArrayList<>();
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) chests.add(chest);

        BlockState state = level.getBlockState(pos);
        ChestType type = state.getValue(ChestBlock.TYPE);
        if (type == ChestType.SINGLE) return chests;

        BlockPos otherPos = pos.relative(ChestBlock.getConnectedDirection(state));
        BlockState otherState = level.getBlockState(otherPos);
        if (otherState.is(state.getBlock())
                && otherState.getValue(ChestBlock.TYPE) == type.getOpposite()
                && otherState.getValue(ChestBlock.FACING) == state.getValue(ChestBlock.FACING)
                && level.getBlockEntity(otherPos) instanceof ChestBlockEntity other) {
            chests.add(other);
        }
        return chests;
    }

    private static void upgradeChests(ServerLevel level, List<ChestBlockEntity> chests, Block upgradedChest, Player player) {
        List<CompoundTag> data = new ArrayList<>();
        for (ChestBlockEntity chest : chests) {
            chest.unpackLootTable(player);
            data.add(chest.saveWithoutMetadata(level.registryAccess()));
            chest.clearContent();
        }

        for (ChestBlockEntity chest : chests) {
            BlockState state = upgradedChest.withPropertiesOf(chest.getBlockState());
            level.setBlock(chest.getBlockPos(), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        for (int i = 0; i < chests.size(); i++) {
            BlockEntity upgraded = level.getBlockEntity(chests.get(i).getBlockPos());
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