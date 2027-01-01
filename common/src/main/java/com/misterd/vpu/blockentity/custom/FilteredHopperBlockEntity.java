package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.gui.custom.FilteredHopperMenu;
import net.blay09.mods.balm.world.BalmMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.SimpleContainer;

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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ItemStack filterStack = filter.getItem(0);
        if (!filterStack.isEmpty()) output.store("Filter", ItemStack.CODEC, filterStack);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        filter.setItem(0, input.read("Filter", ItemStack.CODEC).orElse(ItemStack.EMPTY));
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