package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.block.custom.TieredBarrelBlock;
import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.util.ChestTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TieredBarrelBlockEntity extends RandomizableContainerBlockEntity {

    private final ChestTier tier;
    private NonNullList<ItemStack> items;

    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            setOpen(level, pos, state, true, SoundEvents.BARREL_OPEN);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            setOpen(level, pos, state, false, SoundEvents.BARREL_CLOSE);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int previousCount, int count) {}

        @Override
        protected boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == TieredBarrelBlockEntity.this;
        }
    };

    public TieredBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(VPUBlockEntities.TIERED_BARREL_BE.get(), pos, state);
        this.tier = ((TieredBarrelBlock) state.getBlock()).getTier();
        this.items = NonNullList.withSize(tier.getSlotCount(), ItemStack.EMPTY);
    }

    private static void setOpen(Level level, BlockPos pos, BlockState state, boolean open, SoundEvent sound) {
        level.setBlock(pos, state.setValue(BarrelBlock.OPEN, open), Block.UPDATE_ALL);

        Vec3i front = state.getValue(BarrelBlock.FACING).getNormal();
        double x = pos.getX() + 0.5 + front.getX() / 2.0;
        double y = pos.getY() + 0.5 + front.getY() / 2.0;
        double z = pos.getZ() + 0.5 + front.getZ() / 2.0;
        level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!trySaveLootTable(tag)) ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(tag)) ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    public int getContainerSize() {
        return tier.getSlotCount();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return ChestMenu.sixRows(containerId, inventory, this);
    }

    @Override
    public void startOpen(Player player) {
        if (!isRemoved() && !player.isSpectator()) openersCounter.incrementOpeners(player, getLevel(), getBlockPos(), getBlockState());
    }

    @Override
    public void stopOpen(Player player) {
        if (!isRemoved() && !player.isSpectator()) openersCounter.decrementOpeners(player, getLevel(), getBlockPos(), getBlockState());
    }

    public void recheckOpen() {
        if (!isRemoved()) openersCounter.recheckOpeners(getLevel(), getBlockPos(), getBlockState());
    }
}