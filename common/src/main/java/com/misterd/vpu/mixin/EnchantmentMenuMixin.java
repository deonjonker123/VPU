package com.misterd.vpu.mixin;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.enchantment.CatalystContainer;
import com.misterd.vpu.enchantment.CatalystMenu;
import com.misterd.vpu.enchantment.CatalystSlot;
import com.misterd.vpu.enchantment.Catalysts;
import com.misterd.vpu.enchantment.TableReroll;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin extends AbstractContainerMenu implements CatalystMenu {

    @Shadow
    @Final
    private Container enchantSlots;

    @Shadow
    @Final
    private ContainerLevelAccess access;

    @Shadow
    @Final
    private DataSlot enchantmentSeed;

    @Shadow
    @Final
    public int[] costs;

    @Shadow
    @Final
    public int[] enchantClue;

    @Shadow
    @Final
    public int[] levelClue;

    @Unique
    private Container vpu$catalysts;

    @Unique
    @Nullable
    private Slot vpu$catalystSlot;

    protected EnchantmentMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Shadow
    protected abstract List<EnchantmentInstance> getEnchantmentList(RegistryAccess registryAccess, ItemStack stack, int slot, int cost);

    @ModifyConstant(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", constant = @Constant(intValue = 15))
    private static int vpu$moveItemSlot(int x) {
        return VPUFeatures.config().enchanting ? 6 : x;
    }

    @ModifyConstant(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", constant = @Constant(intValue = 35))
    private static int vpu$moveLapisSlot(int x) {
        return VPUFeatures.config().enchanting ? 24 : x;
    }

    @ModifyConstant(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", constant = @Constant(intValue = 47))
    private static int vpu$lowerSlots(int y) {
        return VPUFeatures.config().enchanting ? 54 : y;
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void vpu$addCatalystSlot(int containerId, Inventory playerInventory, ContainerLevelAccess access, CallbackInfo ci) {
        vpu$catalysts = new CatalystContainer(() -> slotsChanged(enchantSlots));
        if (VPUFeatures.config().enchanting) vpu$catalystSlot = addSlot(new CatalystSlot(vpu$catalysts, 42, 54));
    }

    @Override
    @Nullable
    public Slot vpu$getCatalystSlot() {
        return vpu$catalystSlot;
    }

    @Unique
    private Optional<Holder.Reference<Enchantment>> vpu$getActiveEnchantment(HolderLookup.Provider registries) {
        return Catalysts.getActive(registries, enchantSlots.getItem(0), vpu$catalysts.getItem(0));
    }

    @Inject(method = "slotsChanged", at = @At("TAIL"))
    private void vpu$showCatalystEnchantment(Container inventory, CallbackInfo ci) {
        ItemStack item = enchantSlots.getItem(0);
        if (inventory != enchantSlots || !item.isEnchantable()) return;

        access.execute((level, pos) -> {
            RegistryAccess registries = level.registryAccess();
            if (vpu$getActiveEnchantment(registries).isEmpty()) return;

            for (int option = 0; option < costs.length; option++) {
                if (costs[option] <= 0) continue;
                EnchantmentInstance shown = getEnchantmentList(registries, item, option, costs[option]).getFirst();
                enchantClue[option] = registries.registryOrThrow(Registries.ENCHANTMENT).asHolderIdMap().getId(shown.enchantment);
                levelClue[option] = shown.level;
            }
            broadcastChanges();
        });
    }

    @Inject(method = "getEnchantmentList", at = @At("RETURN"), cancellable = true)
    private void vpu$applyCatalyst(RegistryAccess registryAccess, ItemStack stack, int slot, int cost, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        vpu$getActiveEnchantment(registryAccess).ifPresent(enchantment ->
                cir.setReturnValue(Catalysts.apply(enchantment, cir.getReturnValue(), stack, cost, enchantmentSeed.get() + slot)));
    }

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void vpu$checkButton(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (id == TableReroll.BUTTON_ID) {
            cir.setReturnValue(vpu$reroll(player));
        } else if (id >= 0 && id < costs.length && !player.hasInfiniteMaterials()
                && vpu$catalysts.getItem(0).getCount() < Catalysts.getCost(id)
                && vpu$getActiveEnchantment(player.level().registryAccess()).isPresent()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "clickMenuButton", at = @At("RETURN"))
    private void vpu$consumeCatalysts(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || id < 0 || id >= costs.length) return;

        access.execute((level, pos) -> {
            if (vpu$getActiveEnchantment(level.registryAccess()).isEmpty()) return;
            vpu$catalysts.getItem(0).consume(Catalysts.getCost(id), player);
            vpu$catalysts.setChanged();
            VPUAdvancements.award(player, VPUAdvancements.CATALYST);
        });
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

    @Inject(method = "removed", at = @At("TAIL"))
    private void vpu$returnCatalysts(Player player, CallbackInfo ci) {
        access.execute((level, pos) -> clearContainer(player, vpu$catalysts));
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void vpu$quickMoveCatalyst(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (vpu$catalystSlot == null) return;

        Slot slot = slots.get(index);
        int catalystIndex = vpu$catalystSlot.index;
        boolean isCatalystSlot = index == catalystIndex;
        if (!slot.hasItem() || !isCatalystSlot && (index < 2 || !vpu$catalystSlot.mayPlace(slot.getItem()))) return;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = isCatalystSlot
                ? moveItemStackTo(stack, 2, 38, true)
                : moveItemStackTo(stack, catalystIndex, catalystIndex + 1, false);
        if (!moved) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        cir.setReturnValue(original);
    }
}