package com.misterd.vpu.event;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.util.VPUFeatures;
import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class AnvilEvents {

    public static void register() {
        BlockCallback.Use.EVENT.register(AnvilEvents::onUseBlock);
    }

    private static InteractionEventResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        ItemStack stack = player.getItemInHand(hand);

        if (!VPUFeatures.config().enchanting || !stack.is(Items.IRON_BLOCK) || player.isShiftKeyDown()) return InteractionEventResult.DEFAULT;
        BlockState state = level.getBlockState(pos);
        Block repaired = getRepaired(state);
        if (repaired == null) return InteractionEventResult.DEFAULT;
        if (!player.mayUseItemAt(pos, hit.getDirection(), stack)) return InteractionEventResult.DEFAULT;

        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, repaired.withPropertiesOf(state));
            level.playSound(null, pos, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.BLOCKS, 1.0F, 1.0F);
            stack.consume(1, player);
            VPUAdvancements.award(player, VPUAdvancements.ANVIL_REPAIR);
        }

        return InteractionEventResult.SUCCESS;
    }

    @Nullable
    private static Block getRepaired(BlockState state) {
        if (state.is(Blocks.DAMAGED_ANVIL)) return Blocks.CHIPPED_ANVIL;
        if (state.is(Blocks.CHIPPED_ANVIL)) return Blocks.ANVIL;
        return null;
    }
}