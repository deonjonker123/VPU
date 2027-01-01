package com.misterd.vpu.mixin;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.stream.Stream;

@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin {

    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/HolderLookup$RegistryLookup;listElements()Ljava/util/stream/Stream;"))
    private Stream<Holder.Reference<Advancement>> vpu$removeDisabledAdvancements(HolderLookup.RegistryLookup<Advancement> advancements) {
        return advancements.listElements().filter(advancement -> vpu$isEnabled(advancement.key().identifier()));
    }

    @Unique
    private static boolean vpu$isEnabled(Identifier id) {
        return !id.getNamespace().equals(Vanillaplusutils.MOD_ID) || VPUFeatures.isAdvancementEnabled(id.getPath());
    }
}
