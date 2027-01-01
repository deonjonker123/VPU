package com.misterd.vpu.mixin;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    @ModifyArg(method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/world/item/crafting/RecipeMap;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Ljava/lang/Iterable;)Lnet/minecraft/world/item/crafting/RecipeMap;"))
    private Iterable<RecipeHolder<?>> vpu$removeDisabledRecipes(Iterable<RecipeHolder<?>> recipes) {
        List<RecipeHolder<?>> enabled = new ArrayList<>();
        for (RecipeHolder<?> recipe : recipes) {
            if (!vpu$isDisabled(recipe)) enabled.add(recipe);
        }
        return enabled;
    }

    @Unique
    private static boolean vpu$isDisabled(RecipeHolder<?> recipe) {
        if (!recipe.id().identifier().getNamespace().equals(Vanillaplusutils.MOD_ID)) return false;
        return recipe.value().display().stream().map(RecipeDisplay::result).anyMatch(RecipeManagerMixin::vpu$isDisabledResult);
    }

    @Unique
    private static boolean vpu$isDisabledResult(SlotDisplay result) {
        return result instanceof SlotDisplay.ItemStackSlotDisplay display && !VPUFeatures.isEnabled(display.stack().item().value());
    }
}
