package com.misterd.vpu.mixin.cobblemon;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import com.cobblemon.mod.common.api.pokedex.entry.PokedexForm;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.gui.pokedex.PokedexGUI;
import com.cobblemon.mod.common.client.gui.pokedex.PokedexGUIConstants;
import com.misterd.vpu.util.VPUFeatures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(PokedexGUI.class)
public abstract class PokedexGUIMixin {

    @Inject(method = "getSufficientlyKnownForms", at = @At("HEAD"), cancellable = true, remap = false)
    private void vpu$showEvolutionsWhenEncountered(PokedexEntry entry, int tab, CallbackInfoReturnable<List<PokedexForm>> cir) {
        if (tab != PokedexGUIConstants.TAB_EVOLUTION_TREE || !VPUFeatures.areEarlyEvolutionTreesEnabled()) return;
        cir.setReturnValue(CobblemonClient.INSTANCE.getClientPokedexData().getEncounteredForms(entry));
    }
}