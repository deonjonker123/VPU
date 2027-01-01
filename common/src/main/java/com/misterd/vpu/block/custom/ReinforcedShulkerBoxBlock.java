package com.misterd.vpu.block.custom;

import com.misterd.vpu.blockentity.custom.ReinforcedShulkerBoxBlockEntity;
import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import net.blay09.mods.balm.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class ReinforcedShulkerBoxBlock extends ShulkerBoxBlock {

    private static final MapCodec<ShulkerBoxBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            DyeColor.CODEC.optionalFieldOf("color").forGetter(box -> Optional.ofNullable(box.getColor())),
            propertiesCodec()
    ).apply(instance, (color, properties) -> new ReinforcedShulkerBoxBlock(color.orElse(null), properties)));

    public ReinforcedShulkerBoxBlock(@Nullable DyeColor color, Properties properties) {
        super(color, properties);
    }

    @Override
    public MapCodec<ShulkerBoxBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReinforcedShulkerBoxBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, VPUBlockEntities.REINFORCED_SHULKER_BOX_BE.get(), ShulkerBoxBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof ReinforcedShulkerBoxBlockEntity box && hasRoomToOpen(state, level, pos, box)) {
            Balm.networking().openMenu(player, box);
            player.awardStat(Stats.OPEN_SHULKER_BOX);
            PiglinAi.angerNearbyPiglins(serverLevel, player, true);
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean hasRoomToOpen(BlockState state, Level level, BlockPos pos, ReinforcedShulkerBoxBlockEntity box) {
        if (!box.isClosed()) return true;
        AABB lidSpace = Shulker.getProgressDeltaAabb(1.0F, state.getValue(FACING), 0.0F, 0.5F, Vec3.atBottomCenterOf(pos)).deflate(1.0E-6);
        return level.noCollision(lidSpace);
    }
}
