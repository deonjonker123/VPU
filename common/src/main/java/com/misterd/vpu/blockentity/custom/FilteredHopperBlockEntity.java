package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.gui.custom.FilteredHopperMenu;
import net.blay09.mods.balm.api.menu.BalmMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FilteredHopperBlockEntity extends HopperBlockEntity implements BalmMenuProvider<Unit> {

    private final SimpleContainer filter = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            FilteredHopperBlockEntity.this.setChanged();
        }
    };

    public FilteredHopperBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return VPUBlockEntities.FILTERED_HOPPER_BE.get();
    }

    @Override
    public boolean isValidBlockState(BlockState state) {
        return getType().isValid(state);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        ItemStack filterStack = filter.getItem(0);
        return filterStack.isEmpty() || ItemStack.isSameItem(filterStack, stack);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ItemStack filterStack = filter.getItem(0);
        if (!filterStack.isEmpty()) tag.put("Filter", filterStack.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        filter.setItem(0, ItemStack.parseOptional(registries, tag.getCompound("Filter")));
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.vpu.filtered_hopper");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FilteredHopperMenu(containerId, inventory, this, filter);
    }

    @Override
    public Unit getScreenOpeningData(ServerPlayer player) {
        return Unit.INSTANCE;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Unit> getScreenStreamCodec() {
        return StreamCodec.unit(Unit.INSTANCE);
    }
}