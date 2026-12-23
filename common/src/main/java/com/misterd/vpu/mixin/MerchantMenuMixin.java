package com.misterd.vpu.mixin;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.villager.RerollableDataSlot;
import com.misterd.vpu.villager.RerollableVillager;
import com.misterd.vpu.villager.TradeReroll;
import com.misterd.vpu.villager.TradeRerollMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantMenu.class)
public abstract class MerchantMenuMixin extends AbstractContainerMenu implements TradeRerollMenu {

    @Shadow
    @Final
    private Merchant trader;

    @Shadow
    @Final
    private MerchantContainer tradeContainer;

    @Unique
    private DataSlot vpu$rerollable;

    @Unique
    private DataSlot vpu$locks;

    protected MerchantMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Shadow
    public abstract MerchantOffers getOffers();

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/trading/Merchant;)V", at = @At("TAIL"))
    private void vpu$addRerollData(int containerId, Inventory playerInventory, Merchant trader, CallbackInfo ci) {
        vpu$rerollable = addDataSlot(trader instanceof RerollableVillager villager ? new RerollableDataSlot(villager) : DataSlot.standalone());
        vpu$locks = addDataSlot(DataSlot.standalone());
    }

    @Override
    public boolean vpu$canReroll() {
        return vpu$rerollable.get() == 1;
    }

    @Override
    public boolean vpu$isLocked(int offer) {
        return TradeReroll.isLocked(vpu$locks.get(), offer);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(trader instanceof RerollableVillager villager) || !villager.vpu$canReroll()) return super.clickMenuButton(player, id);

        if (id == TradeReroll.REROLL_BUTTON_ID) {
            villager.vpu$rerollTrades(vpu$locks.get());
            slotsChanged(tradeContainer);
            VPUAdvancements.award(player, VPUAdvancements.REROLL_TRADES);
            return true;
        }

        int offer = id - TradeReroll.FIRST_LOCK_BUTTON_ID;
        if (offer < 0 || offer >= Math.min(getOffers().size(), TradeReroll.MAX_LOCKS)) return false;
        vpu$locks.set(vpu$locks.get() ^ 1 << offer);
        return true;
    }

    @Inject(method = "setOffers", at = @At("TAIL"))
    private void vpu$updateResult(MerchantOffers offers, CallbackInfo ci) {
        tradeContainer.updateSellItem();
    }
}