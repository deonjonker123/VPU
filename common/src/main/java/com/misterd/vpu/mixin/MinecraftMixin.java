package com.misterd.vpu.mixin;

import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.misterd.vpu.network.TrowelLockPacket;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    @Final
    public Options options;

    @Shadow
    @Nullable
    public LocalPlayer player;

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void vpu$lockTrowelSlots(CallbackInfo ci) {
        if (player == null || !player.isShiftKeyDown() || !(player.getMainHandItem().getItem() instanceof BuildersTrowelItem)) return;

        for (int slot = 0; slot < options.keyHotbarSlots.length; slot++) {
            while (options.keyHotbarSlots[slot].consumeClick()) {
                Balm.networking().sendToServer(new TrowelLockPacket(slot));
            }
        }
    }
}