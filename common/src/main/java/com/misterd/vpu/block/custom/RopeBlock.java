package com.misterd.vpu.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RopeBlock extends Block implements SimpleWaterloggedBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty HOOKED = BooleanProperty.create("hooked");
    public static final BooleanProperty END = BooleanProperty.create("end");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape ROPE_SHAPE = Block.box(6, 0, 6, 10, 16, 10);
    private static final VoxelShape NORTH_SHAPE = Shapes.or(ROPE_SHAPE, Block.box(6, 11, 10, 10, 16, 16));
    private static final VoxelShape SOUTH_SHAPE = Shapes.or(ROPE_SHAPE, Block.box(6, 11, 0, 10, 16, 6));
    private static final VoxelShape EAST_SHAPE = Shapes.or(ROPE_SHAPE, Block.box(0, 11, 6, 6, 16, 10));
    private static final VoxelShape WEST_SHAPE = Shapes.or(ROPE_SHAPE, Block.box(10, 11, 6, 16, 16, 10));

    public RopeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(HOOKED, false)
                .setValue(END, true)
                .setValue(WATERLOGGED, false));
    }

    private boolean isHangingRope(BlockState state) {
        return state.is(this) && !state.getValue(HOOKED);
    }

    private BlockPos findBottom(Level level, BlockPos pos) {
        BlockPos bottom = pos;
        while (isHangingRope(level.getBlockState(bottom.below()))) bottom = bottom.below();
        return bottom;
    }

    private static boolean canExtendInto(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).canBeReplaced()) return false;
        FluidState fluid = level.getFluidState(pos);
        return fluid.isEmpty() || fluid.is(FluidTags.WATER);
    }

    private int extend(Level level, BlockPos bottom, Player player, int count) {
        BlockPos next = bottom.below();
        int placed = 0;
        while (placed < count && canExtendInto(level, next) && level.mayInteract(player, next)) {
            boolean waterlogged = level.getFluidState(next).is(Fluids.WATER);
            level.setBlockAndUpdate(next, this.defaultBlockState().setValue(WATERLOGGED, waterlogged));
            next = next.below();
            placed++;
        }
        return placed;
    }

    private int rollUp(Level level, BlockPos top, Player player) {
        BlockPos bottom = findBottom(level, top);
        int length = top.getY() - bottom.getY() + 1;
        int removed = 0;
        for (int i = 0; i < length; i++) {
            BlockPos pos = bottom.above(i);
            if (!level.getBlockState(pos).is(this) || !level.mayInteract(player, pos)) break;
            level.removeBlock(pos, false);
            removed++;
        }
        return removed;
    }

    private void giveRope(Player player, int count) {
        ItemStack rope = new ItemStack(this);
        for (int left = count; left > 0; left -= rope.getMaxStackSize()) {
            player.getInventory().placeItemBackInInventory(rope.copyWithCount(Math.min(left, rope.getMaxStackSize())));
        }
    }

    private static void playSound(Level level, BlockPos pos, SoundType type, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, (type.getVolume() + 1.0F) / 2.0F, type.getPitch() * 0.8F);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HOOKED, END, WATERLOGGED);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState hanging = this.defaultBlockState()
                .setValue(END, !isHangingRope(level.getBlockState(pos.below())))
                .setValue(WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
        if (level.getBlockState(pos.above()).is(this)) return hanging;

        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction == Direction.DOWN) continue;
            BlockState state = direction == Direction.UP ? hanging
                    : hanging.setValue(HOOKED, true).setValue(FACING, direction.getOpposite());
            if (state.canSurvive(level, pos)) return state;
        }
        return null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || !(placer instanceof Player player) || player.isSecondaryUseActive()) return;
        if (stack != player.getMainHandItem() && stack != player.getOffhandItem()) return;
        if (!state.getValue(END)) return;

        int available = player.hasInfiniteMaterials() ? level.getHeight() : stack.getCount() - 1;
        int placed = extend(level, pos, player, available);
        stack.consume(placed, player);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(this.asItem())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        BlockPos bottom = findBottom(level, pos);
        BlockPos target = bottom.below();
        if (!canExtendInto(level, target) || !player.mayUseItemAt(target, hit.getDirection(), stack)) return ItemInteractionResult.CONSUME;

        if (!level.isClientSide && extend(level, bottom, player, 1) > 0) {
            stack.consume(1, player);
            playSound(level, target, state.getSoundType(), state.getSoundType().getPlaceSound());
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty() || !player.mayBuild()) return InteractionResult.PASS;

        if (!level.isClientSide) {
            int removed = rollUp(level, pos, player);
            if (removed == 0) return InteractionResult.FAIL;

            if (!player.hasInfiniteMaterials()) giveRope(player, removed);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
            playSound(level, pos, state.getSoundType(), state.getSoundType().getBreakSound());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HOOKED)) {
            Direction facing = state.getValue(FACING);
            BlockPos wall = pos.relative(facing.getOpposite());
            return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
        }
        BlockPos above = pos.above();
        return level.getBlockState(above).is(this) || Block.canSupportCenter(level, above, Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!state.canSurvive(level, pos)) level.scheduleTick(pos, this, 1);
        return direction == Direction.DOWN ? state.setValue(END, !isHangingRope(neighborState)) : state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) level.destroyBlock(pos, true);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!state.getValue(HOOKED)) return ROPE_SHAPE;
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_SHAPE;
            case EAST -> EAST_SHAPE;
            case WEST -> WEST_SHAPE;
            default -> NORTH_SHAPE;
        };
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
}