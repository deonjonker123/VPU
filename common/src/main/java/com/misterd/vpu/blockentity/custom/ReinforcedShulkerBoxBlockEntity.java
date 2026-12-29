package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.gui.custom.ReinforcedShulkerBoxMenu;
import net.blay09.mods.balm.api.menu.BalmMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.stream.IntStream;

public class ReinforcedShulkerBoxBlockEntity extends ShulkerBoxBlockEntity implements BalmMenuProvider<Unit> {

    public static final int SLOT_COUNT = 54;
    private static final int[] SLOTS = IntStream.range(0, SLOT_COUNT).toArray();

    public ReinforcedShulkerBoxBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
        setItems(NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY));
    }

    @Override
    public BlockEntityType<?> getType() {
        return VPUBlockEntities.REINFORCED_SHULKER_BOX_BE.get();
    }

    @Override
    public boolean isValidBlockState(BlockState state) {
        return getType().isValid(state);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ReinforcedShulkerBoxMenu(containerId, inventory, this);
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