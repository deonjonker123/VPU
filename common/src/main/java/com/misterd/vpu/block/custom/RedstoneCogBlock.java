package com.misterd.vpu.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class RedstoneCogBlock extends Block {

    public static final int MAX_COGS = 64;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final Map<Direction, BooleanProperty> INPUTS = PipeBlock.PROPERTY_BY_DIRECTION;
    private static final int DELAY = 1;
    private static final int UNLOADED_RETRY_DELAY = 20;

    public RedstoneCogBlock(Properties properties) {
        super(properties);
        BlockState state = this.defaultBlockState().setValue(POWERED, false);
        for (BooleanProperty input : INPUTS.values()) {
            state = state.setValue(input, false);
        }
        this.registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
        INPUTS.values().forEach(builder::add);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) && !state.getValue(INPUTS.get(direction.getOpposite())) ? 15 : 0;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) level.scheduleTick(pos, this, DELAY);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide()) level.scheduleTick(pos, this, DELAY);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Set<BlockPos> cogs = new LinkedHashSet<>();
        if (!findCogs(level, pos, cogs)) {
            level.scheduleTick(pos, this, UNLOADED_RETRY_DELAY);
            return;
        }

        boolean running = cogs.stream().anyMatch(cog -> level.getBlockState(cog).getValue(POWERED));
        Map<BlockPos, BlockState> updated = new LinkedHashMap<>();
        boolean powered = false;
        for (BlockPos cog : cogs) {
            BlockState next = cogs.size() > MAX_COGS ? this.defaultBlockState() : findInputs(level, cog, running);
            powered |= hasInput(next);
            updated.put(cog, next);
        }

        for (Map.Entry<BlockPos, BlockState> entry : updated.entrySet()) {
            BlockState current = level.getBlockState(entry.getKey());
            BlockState next = entry.getValue().setValue(POWERED, powered);
            if (current.is(this) && current != next) level.setBlock(entry.getKey(), next, Block.UPDATE_ALL);
        }

        if (running && !powered) level.scheduleTick(pos, this, DELAY);
    }

    private boolean findCogs(ServerLevel level, BlockPos origin, Set<BlockPos> cogs) {
        Deque<BlockPos> queue = new ArrayDeque<>();
        cogs.add(origin);
        queue.add(origin);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.remove();
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = pos.relative(direction);
                if (!level.hasChunk(SectionPos.blockToSectionCoord(neighbor.getX()), SectionPos.blockToSectionCoord(neighbor.getZ()))) return false;
                if (cogs.size() <= MAX_COGS && level.getBlockState(neighbor).is(this) && cogs.add(neighbor)) queue.add(neighbor);
            }
        }
        return true;
    }

    private BlockState findInputs(ServerLevel level, BlockPos pos, boolean running) {
        BlockState state = level.getBlockState(pos);
        BlockState next = this.defaultBlockState();
        for (Direction direction : Direction.values()) {
            BooleanProperty input = INPUTS.get(direction);
            BlockPos neighbor = pos.relative(direction);
            if (running && !state.getValue(input)) continue;
            if (level.getBlockState(neighbor).is(this)) continue;
            if (level.getSignal(neighbor, direction) > 0) next = next.setValue(input, true);
        }
        return next;
    }

    private static boolean hasInput(BlockState state) {
        return INPUTS.values().stream().anyMatch(state::getValue);
    }
}