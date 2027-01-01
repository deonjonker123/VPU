package com.misterd.vpu.mixin.cobblemon;

import com.cobblemon.mod.common.api.pokedex.entry.PokedexEntry;
import com.cobblemon.mod.common.api.pokedex.entry.PokedexForm;
import com.cobblemon.mod.common.client.gui.pokedex.widgets.PokemonInfoWidget;
import com.misterd.vpu.compat.cobblemon.PokemonRegion;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(PokemonInfoWidget.class)
public abstract class PokemonInfoWidgetMixin {

    @Unique
    private static final int VPU$BACKGROUND_COLOR = 0xFF3A96B6;

    @Unique
    private static final int VPU$TEXT_COLOR = 0xFFFFFF;

    @Shadow(remap = false)
    @Final
    private int pX;

    @Shadow(remap = false)
    @Final
    private int pY;

    @Shadow(remap = false)
    private PokedexEntry currentEntry;

    @Shadow(remap = false)
    private List<PokedexForm> visibleForms;

    @Shadow(remap = false)
    private int selectedFormIndex;

    @Shadow(remap = false)
    private boolean suppressViewport;

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void vpu$drawRegion(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!VPUFeatures.arePokedexGenerationsEnabled()) return;
        if (suppressViewport || currentEntry == null) return;
        if (selectedFormIndex < 0 || selectedFormIndex >= visibleForms.size()) return;

        PokemonRegion region = PokemonRegion.of(currentEntry, visibleForms.get(selectedFormIndex));
        if (region == null) return;

        Font font = Minecraft.getInstance().font;
        Component text = region.getRegionText();
        int width = font.width(text);
        graphics.pose().pushPose();
        graphics.pose().translate(pX + 69.5F, pY + 84.0F, 2000.0F);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.fill(-width / 2 - 5, 0, width / 2 + 5, 14, VPU$BACKGROUND_COLOR);
        graphics.drawString(font, text, -width / 2, 3, VPU$TEXT_COLOR, true);
        graphics.pose().popPose();
    }
}