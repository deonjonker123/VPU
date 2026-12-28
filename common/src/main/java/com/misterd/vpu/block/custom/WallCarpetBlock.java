package com.misterd.vpu.block.custom;

import com.google.common.collect.ImmutableMap;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public class WallCarpetBlock extends Block {
    public static final List<BooleanProperty> SIDES = List.of(BlockStateProperties.NORTH, BlockStateProperties.EAST,
            BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.DOWN);

    private static final Map<Direction, VoxelShape> SIDE_SHAPES = Map.of(
            Direction.NORTH, Block.box(0, 0, 0, 16, 16, 1),
            Direction.EAST, Block.box(15, 0, 0, 16, 16, 16),
            Direction.SOUTH, Block.box(0, 0, 15, 16, 16, 16),
            Direction.WEST, Block.box(0, 0, 0, 1, 16, 16),
            Direction.DOWN, Block.box(0, 0, 0, 16, 1, 16)
    );

    private final Block carpet;
    private final ImmutableMap<BlockState, VoxelShape> shapes;

    public WallCarpetBlock(Block carpet, BlockBehaviour.Properties properties) {
        super(properties);
        this.carpet = carpet;
        BlockState state = this.defaultBlockState();
        for (BooleanProperty side : SIDES) {
            state = state.setValue(side, false);
        }
        this.registerDefaultState(state);
        this.shapes = this.getShapeForEachState(WallCarpetBlock::createShape);
    }

    public static boolean canAttach(BlockPlaceContext context, Block carpet) {
        if (!VPUFeatures.config().wallCarpets || context.replacingClickedOnBlock()) return false;
        if (!context.getItemInHand().is(carpet.asItem())) return false;

        Direction side = context.getClickedFace().getOpposite();
        return side != Direction.UP && isSupported(context.getLevel(), context.getClickedPos(), side);
    }

    public static BooleanProperty getProperty(Direction side) {
        return PipeBlock.PROPERTY_BY_DIRECTION.get(side);
    }

    private static boolean isSupported(LevelReader level, BlockPos pos, Direction side) {
        BlockPos supportPos = pos.relative(side);
        BlockState support = level.getBlockState(supportPos);
        return side == Direction.DOWN ? !support.isAir() : support.isFaceSturdy(level, supportPos, side.getOpposite());
    }

    private static VoxelShape createShape(BlockState state) {
        VoxelShape shape = Shapes.empty();
        for (Map.Entry<Direction, VoxelShape> side : SIDE_SHAPES.entrySet()) {
            if (state.getValue(getProperty(side.getKey()))) shape = Shapes.or(shape, side.getValue());
        }
        return shape;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        SIDES.forEach(builder::add);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return canAttach(context, carpet) && !state.getValue(getProperty(context.getClickedFace().getOpposite()));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state == this.defaultBlockState()) return false;
        for (Direction side : SIDE_SHAPES.keySet()) {
            if (state.getValue(getProperty(side)) && !isSupported(level, pos, side)) return false;
        }
        return true;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP || !state.getValue(getProperty(direction)) || isSupported(level, pos, direction)) return state;

        BlockState remaining = state.setValue(getProperty(direction), false);
        if (remaining == this.defaultBlockState()) return Blocks.AIR.defaultBlockState();

        if (level instanceof Level dropLevel) popResource(dropLevel, pos, new ItemStack(carpet));
        boolean onlyFloor = remaining == this.defaultBlockState().setValue(BlockStateProperties.DOWN, true);
        return onlyFloor ? carpet.defaultBlockState() : remaining;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(BlockStateProperties.DOWN) ? SIDE_SHAPES.get(Direction.DOWN) : Shapes.empty();
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(carpet);
    }

    @Override
    public String getDescriptionId() {
        return carpet.getDescriptionId();
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return moveSides(state, rotation::rotate);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return moveSides(state, mirror::mirror);
    }

    private static BlockState moveSides(BlockState state, UnaryOperator<Direction> movement) {
        BlockState moved = state;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            moved = moved.setValue(getProperty(movement.apply(side)), state.getValue(getProperty(side)));
        }
        return moved;
    }
}