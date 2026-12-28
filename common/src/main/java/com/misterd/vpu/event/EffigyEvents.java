package com.misterd.vpu.event;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.custom.EffigyBlock;
import com.misterd.vpu.tag.VPUBlockTags;
import com.misterd.vpu.util.EffigyType;
import com.misterd.vpu.util.VPUFeatures;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.UseBlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EffigyEvents {

    public static void register() {
        Balm.getEvents().onEvent(UseBlockEvent.class, EffigyEvents::onUseBlock);
    }

    private static void onUseBlock(UseBlockEvent event) {
        Level level = event.getLevel();
        Player player = event.getPlayer();
        BlockPos pos = event.getHitResult().getBlockPos();
        Direction face = event.getHitResult().getDirection();
        ItemStack stack = player.getItemInHand(event.getHand());

        if (!VPUFeatures.config().effigies || !level.getBlockState(pos).is(VPUBlockTags.EFFIGY_CARVABLE)) return;
        EffigyType type = getEffigyType(stack);
        if (type == null || !player.mayUseItemAt(pos, face, stack)) return;

        if (!level.isClientSide) {
            Direction facing = face.getAxis().isHorizontal() ? face : player.getDirection().getOpposite();
            EffigyBlock effigy = (EffigyBlock) VPUBlocks.EFFIGIES.get(type).asBlock();
            level.setBlockAndUpdate(pos, effigy.getCarvedState(level, pos, facing));
            level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
            stack.consume(1, player);
            VPUAdvancements.award(player, VPUAdvancements.EFFIGY);
        }

        event.setResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (Balm.getPlatform().equals("neoforge")) event.setCanceled(true);
    }

    private static EffigyType getEffigyType(ItemStack stack) {
        for (EffigyType type : EffigyType.values()) {
            if (stack.is(type.getCarvingItem())) return type;
        }
        return null;
    }
}