package com.misterd.vpu.mixin;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.enchantment.TableReroll;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {

    @Shadow
    @Final
    private Container enchantSlots;

    @Shadow
    @Final
    private ContainerLevelAccess access;

    @Shadow
    @Final
    private DataSlot enchantmentSeed;

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void vpu$checkButton(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (id == TableReroll.BUTTON_ID) cir.setReturnValue(vpu$reroll(player));
    }

    @Unique
    private boolean vpu$reroll(Player player) {
        if (!TableReroll.canReroll((EnchantmentMenu) (Object) this, player)) return false;

        access.execute((level, pos) -> {
            enchantSlots.getItem(1).consume(TableReroll.LAPIS_COST, player);
            if (!player.hasInfiniteMaterials()) player.giveExperiencePoints(-TableReroll.XP_COST);
            player.onEnchantmentPerformed(enchantSlots.getItem(0), 0);
            enchantmentSeed.set(player.getEnchantmentSeed());
            enchantSlots.setChanged();
            level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 1.0F);
            VPUAdvancements.award(player, VPUAdvancements.REROLL_ENCHANTMENTS);
        });
        return true;
    }
}
