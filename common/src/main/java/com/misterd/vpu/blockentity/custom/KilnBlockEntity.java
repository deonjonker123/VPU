package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.gui.custom.KilnMenu;
import com.misterd.vpu.tag.VPUItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class KilnBlockEntity extends AbstractFurnaceBlockEntity {

    private static final int SPEED_MULTIPLIER = 2;

    public KilnBlockEntity(BlockPos pos, BlockState state) {
        super(VPUBlockEntities.KILN_BE.get(), pos, state, RecipeType.SMELTING);
    }

    public static void tick(ServerLevel level, BlockPos pos, BlockState state, KilnBlockEntity kiln) {
        ItemStack input = kiln.items.get(SLOT_INPUT);
        boolean blocked = !input.isEmpty() && !input.is(VPUItemTags.KILN_SMELTABLES);

        if (blocked) kiln.items.set(SLOT_INPUT, ItemStack.EMPTY);
        for (int i = 0; i < SPEED_MULTIPLIER; i++) {
            AbstractFurnaceBlockEntity.serverTick(level, pos, state, kiln);
        }
        if (blocked) kiln.items.set(SLOT_INPUT, input);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_INPUT) return stack.is(VPUItemTags.KILN_SMELTABLES);
        return super.canPlaceItem(slot, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.vpu.kiln");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new KilnMenu(containerId, inventory, this, this.dataAccess);
    }
}