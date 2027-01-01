package com.misterd.vpu.entity.client;

import com.misterd.vpu.Vanillaplusutils;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;

public class ObsidianBoatRenderer extends AbstractBoatRenderer {

    private final BoatModel model;

    public ObsidianBoatRenderer(EntityRendererProvider.Context context, boolean chestBoat) {
        super(context, Vanillaplusutils.id("textures/entity/" + (chestBoat ? "chest_boat" : "boat") + "/obsidian_boat.png"));
        this.model = new BoatModel(context.bakeLayer(chestBoat ? ModelLayers.OAK_CHEST_BOAT : ModelLayers.OAK_BOAT));
    }

    @Override
    protected EntityModel<BoatRenderState> model() {
        return model;
    }
}
