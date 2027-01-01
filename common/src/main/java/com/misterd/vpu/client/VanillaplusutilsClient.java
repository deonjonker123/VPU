package com.misterd.vpu.client;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.blockentity.client.ReinforcedShulkerBoxRenderer;
import com.misterd.vpu.compat.bridging.BridgingCompat;
import com.misterd.vpu.entity.VPUEntities;
import com.misterd.vpu.entity.client.ObsidianBoatRenderer;
import com.misterd.vpu.event.LadderSpeed;
import com.misterd.vpu.gui.VPUMenuTypes;
import com.misterd.vpu.gui.custom.FilteredHopperScreen;
import com.misterd.vpu.gui.custom.NameTagScreen;
import com.misterd.vpu.gui.custom.ReinforcedShulkerBoxScreen;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;

public class VanillaplusutilsClient {

    public static void initialize(BalmClientRegistrars registrars) {
        VPUKeyMappings.register();
        BridgingCompat.register();
        LadderSpeed.setSlideKey(() -> Minecraft.getInstance().options.keySprint.isDown());

        registrars.menuScreens(registrar -> {
            registrar.register(VPUMenuTypes.FILTERED_HOPPER_MENU, FilteredHopperScreen::new);
            registrar.register(VPUMenuTypes.REINFORCED_SHULKER_BOX_MENU, ReinforcedShulkerBoxScreen::new);
        });
        registrars.entityRenderers(registrar -> {
            registrar.<AbstractBoat>register(VPUEntities.OBSIDIAN_BOAT, context -> new ObsidianBoatRenderer(context, false));
            registrar.<AbstractBoat>register(VPUEntities.OBSIDIAN_CHEST_BOAT, context -> new ObsidianBoatRenderer(context, true));
        });
        registrars.blockEntityRenderers(registrar -> {
            registrar.register("reinforced_shulker_box_be", VPUBlockEntities.REINFORCED_SHULKER_BOX_BE, ReinforcedShulkerBoxRenderer::new);
        });
    }

    public static void openNameTagScreen(ItemStack stack) {
        Minecraft.getInstance().gui.setScreen(new NameTagScreen(stack));
    }
}
