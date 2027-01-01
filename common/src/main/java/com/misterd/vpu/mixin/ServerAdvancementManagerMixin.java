package com.misterd.vpu.mixin;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = ServerAdvancementManager.class, priority = 900)
public abstract class ServerAdvancementManagerMixin {

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
    private void vpu$removeDisabledAdvancements(Map<Identifier, Advancement> advancements, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        advancements.keySet().removeIf(id -> id.getNamespace().equals(Vanillaplusutils.MOD_ID) && !VPUFeatures.isAdvancementEnabled(id.getPath()));
    }
}