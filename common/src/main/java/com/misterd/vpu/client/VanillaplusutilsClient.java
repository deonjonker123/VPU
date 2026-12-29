package com.misterd.vpu.client;

import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.VPUDecorBlocks;
import com.misterd.vpu.block.VPUGlassBlocks;
import com.misterd.vpu.block.VPUUtilityBlocks;
import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.blockentity.client.ReinforcedChestRenderer;
import com.misterd.vpu.blockentity.client.ReinforcedShulkerBoxRenderer;
import com.misterd.vpu.blockentity.client.XpBankRenderer;
import com.misterd.vpu.compat.bridging.BridgingCompat;
import com.misterd.vpu.entity.VPUEntities;
import com.misterd.vpu.entity.client.DeathSpiritRenderer;
import com.misterd.vpu.entity.client.ObsidianBoatRenderer;
import com.misterd.vpu.event.LadderSpeed;
import com.misterd.vpu.gui.VPUMenuTypes;
import com.misterd.vpu.gui.custom.FilteredHopperScreen;
import com.misterd.vpu.gui.custom.NameTagScreen;
import com.misterd.vpu.gui.custom.ReinforcedChestScreen;
import com.misterd.vpu.item.VPUCobblemonItems;
import com.misterd.vpu.item.VPUDataComponents;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class VanillaplusutilsClient {

    public static void initialize(BalmClientRegistrars registrars) {
        VPUKeyMappings.register();
        TrowelPreview.register();
        BridgingCompat.register();
        LadderSpeed.setSlideKey(() -> Minecraft.getInstance().options.keySprint.isDown());

        registrars.menuScreens(registrar -> {
            registrar.register(VPUMenuTypes.FILTERED_HOPPER_MENU, FilteredHopperScreen::new);
            registrar.register(VPUMenuTypes.REINFORCED_CHEST_MENU, ReinforcedChestScreen::new);
            registrar.register(VPUMenuTypes.REINFORCED_SHULKER_BOX_MENU, ReinforcedChestScreen::new);
        });
        registrars.entityRenderers(registrar -> {
            registrar.register(VPUEntities.OBSIDIAN_BOAT, context -> new ObsidianBoatRenderer<>(context, false));
            registrar.register(VPUEntities.OBSIDIAN_CHEST_BOAT, context -> new ObsidianBoatRenderer<>(context, true));
            registrar.register(VPUEntities.DEATH_SPIRIT, DeathSpiritRenderer::new);
        });
        registrars.blockEntityRenderers(registrar -> {
            registrar.register("reinforced_chest", VPUBlockEntities.REINFORCED_CHEST_BE, ReinforcedChestRenderer::new);
            registrar.register("reinforced_shulker_box", VPUBlockEntities.REINFORCED_SHULKER_BOX_BE, ReinforcedShulkerBoxRenderer::new);
            registrar.register("xp_bank", VPUBlockEntities.XP_BANK_BE, XpBankRenderer::new);
        });
        registrars.blockRenderTypes(registrar -> {
            registrar.setRenderLayer(VPUBlocks.FILTERED_HOPPER, RenderType.cutoutMipped());
            registrar.setRenderLayer(VPUBlocks.FAST_HOPPER, RenderType.cutoutMipped());
            registrar.setRenderLayer(VPUGlassBlocks.TINTED_GLASS_PANE, RenderType.translucent());
            registrar.setRenderLayer(VPUUtilityBlocks.XP_BANK, RenderType.cutout());
            VPUDecorBlocks.BRAZIERS.forEach(brazier -> registrar.setRenderLayer(brazier, RenderType.cutout()));
        });
        registrars.itemProperties(registrar -> VPUCobblemonItems.ITEMS.forEach(compass ->
                registrar.register(compass, ResourceLocation.withDefaultNamespace("angle"), new CompassItemPropertyFunction(
                        (level, stack, entity) -> stack.get(VPUDataComponents.BERRY_TARGET.value())))));
    }

    public static void openNameTagScreen(ItemStack stack) {
        Minecraft.getInstance().setScreen(new NameTagScreen(stack));
    }
}