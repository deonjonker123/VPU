package com.misterd.vpu.mixin;

import com.misterd.vpu.block.VPUCarpetBlocks;
import com.misterd.vpu.block.custom.WallCarpetBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CarpetBlock.class)
public abstract class CarpetBlockMixin extends Block {

    protected CarpetBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Block wallCarpet = VPUCarpetBlocks.getWallCarpet(this);
        if (wallCarpet == null || !WallCarpetBlock.canAttach(context, this)) return super.getStateForPlacement(context);

        Direction side = context.getClickedFace().getOpposite();
        BlockState current = context.getLevel().getBlockState(context.getClickedPos());
        if (current.is(wallCarpet)) return current.setValue(WallCarpetBlock.getProperty(side), true);
        if (side == Direction.DOWN) return super.getStateForPlacement(context);

        return wallCarpet.defaultBlockState()
                .setValue(WallCarpetBlock.getProperty(side), true)
                .setValue(BlockStateProperties.DOWN, current.is(this));
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (context.getClickedFace().getAxis().isHorizontal() && VPUCarpetBlocks.getWallCarpet(this) != null
                && WallCarpetBlock.canAttach(context, this)) return true;
        return super.canBeReplaced(state, context);
    }
}