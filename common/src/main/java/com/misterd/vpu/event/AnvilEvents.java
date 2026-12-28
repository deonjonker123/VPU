package com.misterd.vpu.event;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.util.VPUFeatures;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.UseBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class AnvilEvents {

    public static void register() {
        Balm.getEvents().onEvent(UseBlockEvent.class, AnvilEvents::onUseBlock);
    }

    private static void onUseBlock(UseBlockEvent event) {
        Level level = event.getLevel();
        Player player = event.getPlayer();
        BlockPos pos = event.getHitResult().getBlockPos();
        ItemStack stack = player.getItemInHand(event.getHand());

        if (!VPUFeatures.config().enchanting || !stack.is(Items.IRON_BLOCK) || player.isShiftKeyDown()) return;
        BlockState state = level.getBlockState(pos);
        Block repaired = getRepaired(state);
        if (repaired == null) return;
        if (!player.mayUseItemAt(pos, event.getHitResult().getDirection(), stack)) return;

        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, repaired.withPropertiesOf(state));
            level.playSound(null, pos, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.BLOCKS, 1.0F, 1.0F);
            stack.consume(1, player);
            VPUAdvancements.award(player, VPUAdvancements.ANVIL_REPAIR);
        }

        event.setResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
    }

    @Nullable
    private static Block getRepaired(BlockState state) {
        if (state.is(Blocks.DAMAGED_ANVIL)) return Blocks.CHIPPED_ANVIL;
        if (state.is(Blocks.CHIPPED_ANVIL)) return Blocks.ANVIL;
        return null;
    }
}