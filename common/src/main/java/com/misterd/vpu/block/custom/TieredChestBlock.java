package com.misterd.vpu.block.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.blockentity.custom.TieredChestBlockEntity;
import com.misterd.vpu.gui.custom.TieredChestMenuProvider;
import com.misterd.vpu.util.ChestTier;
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

public class TieredChestBlock extends ChestBlock {

    private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<TieredChestMenuProvider>> MENU_PROVIDER = new DoubleBlockCombiner.Combiner<>() {
        @Override
        public Optional<TieredChestMenuProvider> acceptDouble(ChestBlockEntity first, ChestBlockEntity second) {
            return Optional.of(new TieredChestMenuProvider(List.of(first, second)));
        }

        @Override
        public Optional<TieredChestMenuProvider> acceptSingle(ChestBlockEntity chest) {
            return Optional.of(new TieredChestMenuProvider(List.of(chest)));
        }

        @Override
        public Optional<TieredChestMenuProvider> acceptNone() {
            return Optional.empty();
        }
    };

    private final ChestTier tier;
    private final MapCodec<TieredChestBlock> codec;

    public TieredChestBlock(ChestTier tier, BlockBehaviour.Properties properties) {
        super(properties, () -> VPUBlockEntities.TIERED_CHEST_BE.get());
        this.tier = tier;
        this.codec = simpleCodec(p -> new TieredChestBlock(tier, p));
    }

    public ChestTier getTier() {
        return tier;
    }

    @Override
    public MapCodec<? extends ChestBlock> codec() {
        return codec;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TieredChestBlockEntity(pos, state);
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