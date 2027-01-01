package com.misterd.vpu.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class PostBlock extends Block implements SimpleWaterloggedBlock {

    public static final BooleanProperty NORTH_WEST = BooleanProperty.create("north_west");
    public static final BooleanProperty NORTH_EAST = BooleanProperty.create("north_east");
    public static final BooleanProperty SOUTH_EAST = BooleanProperty.create("south_east");
    public static final BooleanProperty SOUTH_WEST = BooleanProperty.create("south_west");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final double CORNER_REACH = 0.25;
    private static final List<BooleanProperty> CORNERS = List.of(NORTH_WEST, NORTH_EAST, SOUTH_EAST, SOUTH_WEST);
    private static final List<VoxelShape> CORNER_SHAPES = List.of(
            Block.box(0, 0, 0, 8, 16, 8),
            Block.box(8, 0, 0, 16, 16, 8),
            Block.box(8, 0, 8, 16, 16, 16),
            Block.box(0, 0, 8, 8, 16, 16)
    );
    private static final VoxelShape[] SHAPES = createShapes();

    public PostBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(NORTH_WEST, true)
                .setValue(NORTH_EAST, false)
                .setValue(SOUTH_EAST, false)
                .setValue(SOUTH_WEST, false)
                .setValue(WATERLOGGED, false));
    }

    private static VoxelShape[] createShapes() {
        VoxelShape[] shapes = new VoxelShape[1 << CORNERS.size()];
        for (int index = 0; index < shapes.length; index++) {
            VoxelShape shape = Shapes.empty();
            for (int corner = 0; corner < CORNERS.size(); corner++) {
                if ((index & 1 << corner) != 0) shape = Shapes.or(shape, CORNER_SHAPES.get(corner));
            }
            shapes[index] = shape;
        }
        return shapes;
    }

    private static int getShapeIndex(BlockState state) {
        int index = 0;
        for (int corner = 0; corner < CORNERS.size(); corner++) {
            if (state.getValue(CORNERS.get(corner))) index |= 1 << corner;
        }
        return index;
    }

    private static boolean isFull(BlockState state) {
        return CORNERS.stream().allMatch(state::getValue);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH_WEST, NORTH_EAST, SOUTH_EAST, SOUTH_WEST, WATERLOGGED);
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return !isFull(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[getShapeIndex(state)];
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState existing = context.getLevel().getBlockState(pos);
        BooleanProperty corner = getCorner(getTarget(context), pos);

        if (existing.is(this)) {
            BlockState merged = existing.setValue(corner, true);
            return isFull(merged) ? merged.setValue(WATERLOGGED, false) : merged;
        }

        return defaultBlockState()
                .setValue(NORTH_WEST, false)
                .setValue(corner, true)
                .setValue(WATERLOGGED, context.getLevel().getFluidState(pos).is(Fluids.WATER));
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (!context.getItemInHand().is(asItem())) return false;

        BlockPos pos = context.getClickedPos();
        Vec3 target = getTarget(context);
        if (context.replacingClickedOnBlock() && !BlockPos.containing(target).equals(pos)) return false;
        return !state.getValue(getCorner(target, pos));
    }

    private static Vec3 getTarget(BlockPlaceContext context) {
        return context.getClickLocation().relative(context.getClickedFace(), CORNER_REACH);
    }

    private static BooleanProperty getCorner(Vec3 target, BlockPos pos) {
        boolean east = target.x - pos.getX() >= 0.5;
        if (target.z - pos.getZ() >= 0.5) return east ? SOUTH_EAST : SOUTH_WEST;
        return east ? NORTH_EAST : NORTH_WEST;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        return !isFull(state) && SimpleWaterloggedBlock.super.placeLiquid(level, pos, state, fluidState);
    }

    @Override
    public boolean canPlaceLiquid(@Nullable LivingEntity placer, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return !isFull(state) && SimpleWaterloggedBlock.super.canPlaceLiquid(placer, level, pos, state, fluid);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}