package com.misterd.vpu.mixin.cobblemon;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import com.cobblemon.mod.common.api.pokedex.entry.PokedexForm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.cobblemon.mod.common.client.gui.pokedex.widgets.EvolutionTreeWidget$EvolutionNode", remap = false)
public interface EvolutionNodeAccessor {

    @Accessor(value = "pokedexEntry", remap = false)
    PokedexEntry vpu$getEntry();

    @Accessor(value = "pokedexForm", remap = false)
    PokedexForm vpu$getForm();
}