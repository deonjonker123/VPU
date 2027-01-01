package com.misterd.vpu.mixin;

import com.misterd.vpu.villager.EmeraldLure;
import com.misterd.vpu.villager.RerollableVillager;
import com.misterd.vpu.villager.TradeReroll;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Mixin(Villager.class)
public abstract class VillagerMixin extends AbstractVillager implements RerollableVillager {

    @Unique
    private boolean vpu$lured;

    protected VillagerMixin(EntityType<? extends AbstractVillager> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow
    public abstract VillagerData getVillagerData();

    @Shadow
    public abstract void playWorkSound();

    @Shadow
    protected abstract void resetSpecialPrices();

    @Shadow
    protected abstract void updateSpecialPrices(Player player);

    @Shadow
    protected abstract void resendOffersToTradingPlayer();

    @Inject(method = "customServerAiStep", at = @At("HEAD"))
    private void vpu$followEmeralds(ServerLevel level, CallbackInfo ci) {
        vpu$lured = EmeraldLure.tick(level, (Villager) (Object) this, vpu$lured);
    }

    @Override
    public boolean canBeLeashed() {
        return true;
    }

    @Override
    protected double followLeashSpeed() {
        return EmeraldLure.FOLLOW_SPEED;
    }

    @Override
    public boolean vpu$canReroll() {
        return getVillagerXp() == 0
                && getVillagerData().level() == 1
                && !getOffers().isEmpty()
                && getOffers().stream().noneMatch(offer -> offer.getUses() > 0);
    }

    @Override
    public void vpu$rerollTrades(int locks) {
        if (!(level() instanceof ServerLevel level)) return;

        MerchantOffers current = getOffers();
        List<MerchantOffer> kept = new ArrayList<>();
        for (int i = 0; i < current.size(); i++) {
            if (TradeReroll.isLocked(locks, i)) kept.add(current.get(i));
        }

        int needed = current.size() - kept.size();
        if (needed == 0) return;

        List<MerchantOffer> rolled = new ArrayList<>();
        for (int attempt = 0; attempt < TradeReroll.MAX_ATTEMPTS && rolled.size() < needed; attempt++) {
            offers = new MerchantOffers();
            updateTrades(level);
            for (MerchantOffer offer : offers) {
                boolean isNew = Stream.concat(kept.stream(), rolled.stream()).noneMatch(other -> TradeReroll.isSameTrade(other, offer));
                if (isNew && rolled.size() < needed) rolled.add(offer);
            }
        }

        MerchantOffers result = new MerchantOffers();
        for (int i = 0; i < current.size(); i++) {
            boolean keep = TradeReroll.isLocked(locks, i) || rolled.isEmpty();
            result.add(keep ? current.get(i) : rolled.removeFirst());
        }
        offers = result;

        resetSpecialPrices();
        if (getTradingPlayer() != null) updateSpecialPrices(getTradingPlayer());
        resendOffersToTradingPlayer();
        playWorkSound();
    }
}