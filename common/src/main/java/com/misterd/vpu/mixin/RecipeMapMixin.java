package com.misterd.vpu.mixin;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.stream.Stream;

@Mixin(RecipeMap.class)
public abstract class RecipeMapMixin {

    @Redirect(method = "create(Lnet/minecraft/core/HolderLookup;)Lnet/minecraft/world/item/crafting/RecipeMap;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/HolderLookup;listElements()Ljava/util/stream/Stream;"))
    private static Stream<Holder.Reference<Recipe<?>>> vpu$removeDisabledRecipes(HolderLookup<Recipe<?>> recipes) {
        return recipes.listElements().filter(recipe -> !vpu$isDisabled(recipe));
    }

    @Unique
    private static boolean vpu$isDisabled(Holder.Reference<Recipe<?>> recipe) {
        if (!recipe.key().identifier().getNamespace().equals(Vanillaplusutils.MOD_ID)) return false;
        return recipe.value().display().stream().map(RecipeDisplay::result).anyMatch(RecipeMapMixin::vpu$isDisabledResult);
    }

    @Unique
    private static boolean vpu$isDisabledResult(SlotDisplay result) {
        return result instanceof SlotDisplay.ItemStackSlotDisplay display && !VPUFeatures.isEnabled(display.stack().item().value());
    }
}
