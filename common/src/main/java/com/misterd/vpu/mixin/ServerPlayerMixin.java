package com.misterd.vpu.mixin;

import com.misterd.vpu.util.DeathTrip;
import com.misterd.vpu.util.Spirits;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "die", at = @At("TAIL"))
    private void vpu$rememberDeath(DamageSource source, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        Spirits.updateDeathLocation(player);
        DeathTrip.onDeath(player);
    }
}