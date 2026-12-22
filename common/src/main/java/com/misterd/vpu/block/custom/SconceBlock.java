package com.misterd.vpu.block.custom;

import com.misterd.vpu.util.SconceMount;
import com.misterd.vpu.util.VPUBlockStateProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class SconceBlock extends Block implements SimpleWaterloggedBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<SconceMount> MOUNT = VPUBlockStateProperties.SCONCE_MOUNT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape SUPPORT_SHAPE = Block.box(6, 0, 6, 10, 16, 10);
    private static final Map<Direction, VoxelShape> BLOCK_SHAPES = createShapes(15, 5, 2, 16);
    private static final Map<Direction, VoxelShape> WALL_SHAPES = createShapes(19, 5, 2, 21);
    private static final Map<Direction, VoxelShape> FENCE_SHAPES = createShapes(21, 5, 4, 27);

    public SconceBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(MOUNT, SconceMount.BLOCK)
                .setValue(WATERLOGGED, false));
    }

    private static Map<Direction, VoxelShape> createShapes(double armEnd, double plateX, double plateBottom, double plateEnd) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            shapes.put(facing, Shapes.or(
                    rotatedBox(facing, 5, 14, 5, 11, 16, 11),
                    rotatedBox(facing, 6.5, 0, 6.5, 9.5, 14, 9.5),
                    rotatedBox(facing, 7, 6, 9.5, 9, 11.5, armEnd),
                    rotatedBox(facing, plateX, plateBottom, armEnd, 16 - plateX, 14, plateEnd)));
        }
        return shapes;
    }

    private static VoxelShape rotatedBox(Direction facing, double x1, double y1, double z1, double x2, double y2, double z2) {
        return switch (facing) {
            case SOUTH -> Block.box(16 - x2, y1, 16 - z2, 16 - x1, y2, 16 - z1);
            case EAST -> Block.box(16 - z2, y1, x1, 16 - z1, y2, x2);
            case WEST -> Block.box(z1, y1, 16 - x2, z2, y2, 16 - x1);
            default -> Block.box(x1, y1, z1, x2, y2, z2);
        };
    }

    @Nullable
    private static SconceMount getMount(LevelReader level, BlockPos pos, Direction facing) {
        BlockPos supportPos = pos.relative(facing.getOpposite());
        BlockState support = level.getBlockState(supportPos);
        if (support.is(BlockTags.FENCES)) return SconceMount.FENCE;
        if (support.is(BlockTags.WALLS)) return SconceMount.WALL;
        if (support.isFaceSturdy(level, supportPos, facing)) return SconceMount.BLOCK;
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MOUNT, WATERLOGGED);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        FluidState fluidState = context.getLevel().getFluidState(pos);

        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isVertical()) continue;
            Direction facing = direction.getOpposite();
            SconceMount mount = getMount(context.getLevel(), pos, facing);
            if (mount != null) {
                return this.defaultBlockState()
                        .setValue(FACING, facing)
                        .setValue(MOUNT, mount)
                        .setValue(WATERLOGGED, fluidState.is(Fluids.WATER));
            }
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return getMount(level, pos, state.getValue(FACING)) != null;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction == state.getValue(FACING).getOpposite()) {
            SconceMount mount = getMount(level, pos, state.getValue(FACING));
            return mount == null ? Blocks.AIR.defaultBlockState() : state.setValue(MOUNT, mount);
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(MOUNT)) {
            case BLOCK -> BLOCK_SHAPES.get(state.getValue(FACING));
            case WALL -> WALL_SHAPES.get(state.getValue(FACING));
            case FENCE -> FENCE_SHAPES.get(state.getValue(FACING));
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BLOCK_SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SUPPORT_SHAPE;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}