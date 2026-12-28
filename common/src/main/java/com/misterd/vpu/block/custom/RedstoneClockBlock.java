package com.misterd.vpu.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;

public class RedstoneClockBlock extends Block {

    private static final int[] INTERVALS = {4, 10, 20, 40, 100, 200, 600, 1200};
    private static final String[] INTERVAL_NAMES = {"0.2", "0.5", "1", "2", "5", "10", "30", "60"};
    private static final int PULSE_TICKS = 2;

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty INTERVAL = IntegerProperty.create("interval", 0, INTERVALS.length - 1);

    public RedstoneClockBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(POWERED, false)
                .setValue(INTERVAL, 2));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, INTERVAL);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getAbilities().mayBuild) return InteractionResult.PASS;

        if (level instanceof ServerLevel serverLevel) {
            int step = player.isSecondaryUseActive() ? -1 : 1;
            int interval = Mth.clamp(state.getValue(INTERVAL) + step, 0, INTERVALS.length - 1);
            if (interval != state.getValue(INTERVAL)) {
                BlockState next = state.setValue(INTERVAL, interval);
                level.setBlock(pos, next, Block.UPDATE_CLIENTS);
                serverLevel.getBlockTicks().clearArea(new BoundingBox(pos));
                level.scheduleTick(pos, this, state.getValue(POWERED) ? PULSE_TICKS : INTERVALS[interval]);
                level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3F, step > 0 ? 0.5F : 0.55F);
            }
            player.displayClientMessage(Component.translatable("message.vpu.redstone_clock.interval", INTERVAL_NAMES[interval]), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) level.scheduleTick(pos, this, state.getValue(POWERED) ? PULSE_TICKS : INTERVALS[state.getValue(INTERVAL)]);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int interval = INTERVALS[state.getValue(INTERVAL)];
        if (state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_ALL);
            level.scheduleTick(pos, this, interval - PULSE_TICKS);
        } else if (level.hasNeighborSignal(pos)) {
            level.scheduleTick(pos, this, interval);
        } else {
            level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_ALL);
            level.scheduleTick(pos, this, PULSE_TICKS);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }
}