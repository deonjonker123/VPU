package com.misterd.vpu.compat.cobblemon;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import com.cobblemon.mod.common.api.pokedex.entry.PokedexForm;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Species;
import com.misterd.vpu.block.VPUCobblemonBlocks;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public enum PokemonRegion {
    KANTO(1, 1, 151),
    JOHTO(2, 152, 251),
    HOENN(3, 252, 386),
    SINNOH(4, 387, 493),
    UNOVA(5, 494, 649),
    KALOS(6, 650, 721),
    ALOLA(7, 722, 807),
    UNKNOWN(7, 808, 809),
    GALAR(8, 810, 898),
    HISUI(8, 899, 905),
    PALDEA(9, 906, 1025);

    private static final List<PokemonRegion> FORM_REGIONS = List.of(ALOLA, GALAR, HISUI, PALDEA);
    private static final String BIAS_SUFFIX = "-bias";

    private final int generation;
    private final int firstNumber;
    private final int lastNumber;

    PokemonRegion(int generation, int firstNumber, int lastNumber) {
        this.generation = generation;
        this.firstNumber = firstNumber;
        this.lastNumber = lastNumber;
    }

    @Nullable
    public static PokemonRegion of(PokedexEntry entry, PokedexForm form) {
        String formName = form.getDisplayForm().toLowerCase(Locale.ROOT);
        if (!formName.endsWith(BIAS_SUFFIX)) {
            for (PokemonRegion region : FORM_REGIONS) {
                if (formName.startsWith(region.getId())) return region;
            }
        }

        if (!entry.getSpeciesId().getNamespace().equals(VPUCobblemonBlocks.COBBLEMON)) return null;

        Species species = PokemonSpecies.getByIdentifier(entry.getSpeciesId());
        if (species == null) return null;

        int number = species.getNationalPokedexNumber();
        for (PokemonRegion region : values()) {
            if (number >= region.firstNumber && number <= region.lastNumber) return region;
        }
        return null;
    }

    public int getGeneration() {
        return generation;
    }

    public Component getGenerationText() {
        return Component.translatable("gui.vpu.pokedex.generation", generation);
    }

    public Component getRegionText() {
        Component name = Component.translatable("cobblemon.ui.pokedex.region." + getId());
        return Component.translatable("gui.vpu.pokedex.region", name, generation);
    }

    private String getId() {
        return name().toLowerCase(Locale.ROOT);
    }
}