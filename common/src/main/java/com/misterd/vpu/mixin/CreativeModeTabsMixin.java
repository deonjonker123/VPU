package com.misterd.vpu.mixin;

import com.misterd.vpu.enchantment.VPUEnchantments;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.stream.Stream;

@Mixin(CreativeModeTabs.class)
public abstract class CreativeModeTabsMixin {

    @Redirect(method = {"generateEnchantmentBookTypesOnlyMaxLevel", "generateEnchantmentBookTypesAllLevels"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/HolderLookup;listElements()Ljava/util/stream/Stream;"))
    private static Stream<Holder.Reference<Enchantment>> vpu$hideReaping(HolderLookup<Enchantment> enchantments) {
        return enchantments.listElements().filter(enchantment -> VPUFeatures.config().spawners || !enchantment.is(VPUEnchantments.REAPING));
    }
}