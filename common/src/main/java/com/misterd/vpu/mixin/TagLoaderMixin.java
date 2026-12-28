package com.misterd.vpu.mixin;

import com.misterd.vpu.enchantment.VPUEnchantments;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mixin(TagLoader.class)
public abstract class TagLoaderMixin<T> {

    @Inject(method = "build(Ljava/util/Map;)Ljava/util/Map;", at = @At("RETURN"))
    private void vpu$removeReaping(Map<ResourceLocation, List<TagLoader.EntryWithSource>> entries, CallbackInfoReturnable<Map<ResourceLocation, Collection<T>>> cir) {
        if (VPUFeatures.config().spawners) return;

        cir.getReturnValue().replaceAll((tag, values) -> {
            if (values.stream().noneMatch(value -> vpu$isReaping(value))) return values;
            return values.stream().filter(value -> !vpu$isReaping(value)).toList();
        });
    }

    @Unique
    private static boolean vpu$isReaping(Object value) {
        return value instanceof Holder<?> holder && holder.is(VPUEnchantments.REAPING.location());
    }
}