package com.misterd.vpu.block.custom;

import com.misterd.vpu.blockentity.custom.TieredBarrelBlockEntity;
import com.misterd.vpu.gui.custom.TieredChestMenuProvider;
import com.misterd.vpu.util.ChestTier;
import com.mojang.serialization.MapCodec;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class TieredBarrelBlock extends BarrelBlock {

    private final ChestTier tier;
    private final MapCodec<BarrelBlock> codec;

    public TieredBarrelBlock(ChestTier tier, BlockBehaviour.Properties properties) {
        super(properties);
        this.tier = tier;
        this.codec = simpleCodec(p -> new TieredBarrelBlock(tier, p));
    }

    public ChestTier getTier() {
        return tier;
    }

    @Override
    public MapCodec<BarrelBlock> codec() {
        return codec;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TieredBarrelBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (level.getBlockEntity(pos) instanceof TieredBarrelBlockEntity barrel) {
            Balm.networking().openMenu(player, new TieredChestMenuProvider(List.of(barrel)));
            player.awardStat(Stats.OPEN_BARREL);
            PiglinAi.angerNearbyPiglins(player, true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof TieredBarrelBlockEntity barrel) barrel.recheckOpen();
    }
}