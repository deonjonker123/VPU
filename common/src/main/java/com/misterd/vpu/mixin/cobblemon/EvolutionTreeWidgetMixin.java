package com.misterd.vpu.mixin.cobblemon;

import com.cobblemon.mod.common.api.gui.TreeDrawingNode;
import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import com.cobblemon.mod.common.api.pokedex.entry.PokedexForm;
import com.cobblemon.mod.common.client.gui.pokedex.widgets.EvolutionTreeWidget;
import com.misterd.vpu.compat.cobblemon.PokemonRegion;
import com.misterd.vpu.util.VPUFeatures;
import kotlin.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(EvolutionTreeWidget.class)
public abstract class EvolutionTreeWidgetMixin {

    @Unique
    private static final int VPU$SAME_GENERATION_COLOR = 0xFFFFFF;

    @Unique
    private static final int VPU$LATER_GENERATION_COLOR = 0xFFAA00;

    @Unique
    private int vpu$viewedGeneration;

    @Shadow(remap = false)
    protected abstract Pair<Integer, Integer> getDrawingCoordinates(TreeDrawingNode<?> node);

    @Inject(method = "setup", at = @At("HEAD"), remap = false)
    private void vpu$rememberGeneration(PokedexEntry entry, PokedexForm form, CallbackInfo ci) {
        PokemonRegion region = entry == null || form == null ? null : PokemonRegion.of(entry, form);
        vpu$viewedGeneration = region == null ? 0 : region.getGeneration();
    }

    @Inject(method = "renderTreeDrawingNode", at = @At("TAIL"), remap = false)
    private void vpu$drawGeneration(GuiGraphics graphics, TreeDrawingNode<?> node, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!VPUFeatures.arePokedexGenerationsEnabled()) return;

        EvolutionNodeAccessor evolution = (EvolutionNodeAccessor) node.getValue();
        PokemonRegion region = PokemonRegion.of(evolution.vpu$getEntry(), evolution.vpu$getForm());
        if (region == null) return;

        Pair<Integer, Integer> position = getDrawingCoordinates(node);
        boolean later = vpu$viewedGeneration > 0 && region.getGeneration() > vpu$viewedGeneration;
        int color = later ? VPU$LATER_GENERATION_COLOR : VPU$SAME_GENERATION_COLOR;
        graphics.pose().pushPose();
        graphics.pose().translate(position.getFirst() + 1.5F, position.getSecond() + 19.0F, 100.0F);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(Minecraft.getInstance().font, region.getGenerationText(), 0, 0, color, true);
        graphics.pose().popPose();
    }
}