package com.misterd.vpu.block.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.blockentity.custom.ReinforcedChestBlockEntity;
import com.misterd.vpu.gui.custom.ReinforcedChestMenuProvider;
import com.mojang.serialization.MapCodec;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;
import java.util.Optional;

public class ReinforcedChestBlock extends ChestBlock {

    private static final MapCodec<ReinforcedChestBlock> CODEC = simpleCodec(ReinforcedChestBlock::new);

    private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<ReinforcedChestMenuProvider>> MENU_PROVIDER = new DoubleBlockCombiner.Combiner<>() {
        @Override
        public Optional<ReinforcedChestMenuProvider> acceptDouble(ChestBlockEntity first, ChestBlockEntity second) {
            return Optional.of(new ReinforcedChestMenuProvider(List.of(first, second)));
        }

        @Override
        public Optional<ReinforcedChestMenuProvider> acceptSingle(ChestBlockEntity chest) {
            return Optional.of(new ReinforcedChestMenuProvider(List.of(chest)));
        }

        @Override
        public Optional<ReinforcedChestMenuProvider> acceptNone() {
            return Optional.empty();
        }
    };

    public ReinforcedChestBlock(BlockBehaviour.Properties properties) {
        super(properties, () -> VPUBlockEntities.REINFORCED_CHEST_BE.get());
    }

    @Override
    public MapCodec<? extends ChestBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReinforcedChestBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        combine(state, level, pos, false).apply(MENU_PROVIDER).ifPresent(provider -> {
            Balm.networking().openMenu(player, provider);
            player.awardStat(getOpenChestStat());
            PiglinAi.angerNearbyPiglins(player, true);
        });
        return InteractionResult.CONSUME;
    }
}