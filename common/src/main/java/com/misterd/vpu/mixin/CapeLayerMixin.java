package com.misterd.vpu.mixin;

import com.misterd.vpu.util.ElytraSlot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {

    @ModifyVariable(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", at = @At("STORE"), ordinal = 0)
    private ItemStack vpu$hideCapeUnderElytra(ItemStack chest, PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer wearer) {
        return ElytraSlot.getVisible(wearer, chest);
    }
}