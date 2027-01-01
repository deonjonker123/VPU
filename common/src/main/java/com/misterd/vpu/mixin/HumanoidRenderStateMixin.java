package com.misterd.vpu.mixin;

import com.misterd.vpu.client.ElytraRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(HumanoidRenderState.class)
public abstract class HumanoidRenderStateMixin implements ElytraRenderState {

    @Unique
    private ItemStack vpu$elytra = ItemStack.EMPTY;

    @Override
    public ItemStack vpu$getElytra() {
        return vpu$elytra;
    }

    @Override
    public void vpu$setElytra(ItemStack elytra) {
        vpu$elytra = elytra;
    }
}
