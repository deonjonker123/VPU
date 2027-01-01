package com.misterd.vpu.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {

    @Unique
    private static final int vpu$FUEL_SLOT = 1;

    @Unique
    private ItemStack vpu$spareLava = ItemStack.EMPTY;

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void vpu$takeOneLavaBucket(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot != vpu$FUEL_SLOT || !stack.is(Items.LAVA_BUCKET)) return;
        AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity) (Object) this;
        if (!furnace.getItem(vpu$FUEL_SLOT).isEmpty()) cir.setReturnValue(false);
    }

    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void vpu$setSpareLavaAside(ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        ItemStack fuel = furnace.getItem(vpu$FUEL_SLOT);
        if (!fuel.is(Items.LAVA_BUCKET) || fuel.getCount() <= 1) return;
        ((AbstractFurnaceBlockEntityMixin) (Object) furnace).vpu$spareLava = fuel.split(fuel.getCount() - 1);
    }

    @Inject(method = "serverTick", at = @At("RETURN"))
    private static void vpu$putSpareLavaBack(ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        AbstractFurnaceBlockEntityMixin mixin = (AbstractFurnaceBlockEntityMixin) (Object) furnace;
        ItemStack spare = mixin.vpu$spareLava;
        if (spare.isEmpty()) return;
        mixin.vpu$spareLava = ItemStack.EMPTY;

        ItemStack fuel = furnace.getItem(vpu$FUEL_SLOT);
        if (ItemStack.isSameItemSameComponents(fuel, spare)) {
            spare.grow(fuel.getCount());
        } else if (!fuel.isEmpty()) {
            Direction front = state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.UP);
            BlockPos dropPos = pos.relative(front);
            Containers.dropItemStack(level, dropPos.getX(), dropPos.getY(), dropPos.getZ(), fuel);
        }
        furnace.setItem(vpu$FUEL_SLOT, spare);
        furnace.setChanged();
    }
}