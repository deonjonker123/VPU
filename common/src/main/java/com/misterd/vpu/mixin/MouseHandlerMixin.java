package com.misterd.vpu.mixin;

import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.misterd.vpu.network.TrowelLengthPacket;
import net.blay09.mods.balm.Balm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Inject(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"), cancellable = true)
    private void vpu$changeTrowelLength(long window, double scrollX, double scrollY, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isShiftKeyDown() || !(player.getMainHandItem().getItem() instanceof BuildersTrowelItem)) return;

        double scroll = scrollY == 0 ? -scrollX : scrollY;
        Balm.networking().sendToServer(new TrowelLengthPacket(scroll > 0));
        ci.cancel();
    }
}
