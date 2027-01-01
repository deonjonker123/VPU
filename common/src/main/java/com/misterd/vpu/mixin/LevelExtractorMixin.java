package com.misterd.vpu.mixin;

import com.misterd.vpu.client.TrowelPreview;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {

    @Inject(method = "extractBlockOutline", at = @At("HEAD"))
    private void vpu$drawTrowelPreview(Camera camera, LevelRenderState levelRenderState, CallbackInfo ci) {
        TrowelPreview.draw();
    }
}
