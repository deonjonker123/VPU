package com.misterd.vpu.mixin;

import com.misterd.vpu.block.custom.TintedGlassPaneBlock;
import com.misterd.vpu.client.TrowelPreview;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "getLightCoords(Lnet/minecraft/client/renderer/LevelRenderer$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I", at = @At("HEAD"), cancellable = true)
    private static void vpu$lightTintedPanes(LevelRenderer.BrightnessGetter getter, BlockAndLightGetter level, BlockState state, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (!(state.getBlock() instanceof TintedGlassPaneBlock)) return;

        int block = 0;
        int sky = 0;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            block = Math.max(block, level.getBrightness(LightLayer.BLOCK, neighbor));
            sky = Math.max(sky, level.getBrightness(LightLayer.SKY, neighbor));
        }
        cir.setReturnValue(LightCoordsUtil.pack(block, sky));
    }

    @Inject(method = "extractBlockOutline", at = @At("HEAD"))
    private void vpu$drawTrowelPreview(Camera camera, LevelRenderState levelRenderState, CallbackInfo ci) {
        TrowelPreview.draw();
    }
}
