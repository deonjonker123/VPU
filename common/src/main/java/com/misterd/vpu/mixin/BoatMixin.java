package com.misterd.vpu.mixin;

import com.misterd.vpu.entity.LavaBoat;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBoat.class)
public abstract class BoatMixin {

    @Unique
    private static final double VPU_LAVA_FLOAT_OFFSET = 0.25;

    @Shadow
    private double waterLevel;

    @Shadow
    private double lastYd;

    @Inject(method = "checkInWater", at = @At("HEAD"), cancellable = true)
    private void vpu$checkInLava(CallbackInfoReturnable<Boolean> cir) {
        if (!(this instanceof LavaBoat)) return;
        AbstractBoat boat = (AbstractBoat) (Object) this;
        AABB box = boat.getBoundingBox();
        double surface = vpu$getLavaSurface(boat.level(), box, Mth.floor(box.minY), Mth.ceil(box.minY + 0.001));
        waterLevel = surface + VPU_LAVA_FLOAT_OFFSET;
        cir.setReturnValue(box.minY < surface);
    }

    @Inject(method = "isUnderwater", at = @At("HEAD"), cancellable = true)
    private void vpu$isUnderLava(CallbackInfoReturnable<AbstractBoat.Status> cir) {
        if (!(this instanceof LavaBoat)) return;
        AbstractBoat boat = (AbstractBoat) (Object) this;
        AABB box = boat.getBoundingBox();
        double top = box.maxY + 0.001;
        double surface = vpu$getLavaSurface(boat.level(), box, Mth.floor(box.maxY), Mth.ceil(top));
        cir.setReturnValue(top < surface ? AbstractBoat.Status.UNDER_WATER : null);
    }

    @Inject(method = "getWaterLevelAbove", at = @At("HEAD"), cancellable = true)
    private void vpu$getLavaLevelAbove(CallbackInfoReturnable<Float> cir) {
        if (!(this instanceof LavaBoat)) return;
        AbstractBoat boat = (AbstractBoat) (Object) this;
        AABB box = boat.getBoundingBox();
        int maxY = Mth.ceil(box.maxY - lastYd);
        for (int y = Mth.floor(box.maxY); y < maxY; y++) {
            double surface = Math.max(vpu$getLavaSurface(boat.level(), box, y, y + 1), y);
            if (surface < y + 1) {
                cir.setReturnValue((float) surface);
                return;
            }
        }
        cir.setReturnValue((float) (maxY + 1));
    }

    @Unique
    private static double vpu$getLavaSurface(Level level, AABB box, int minY, int maxY) {
        double surface = -Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), minY, Mth.floor(box.minZ),
                Mth.ceil(box.maxX) - 1, maxY - 1, Mth.ceil(box.maxZ) - 1)) {
            FluidState fluid = level.getFluidState(pos);
            if (fluid.is(FluidTags.LAVA)) surface = Math.max(surface, pos.getY() + fluid.getHeight(level, pos));
        }
        return surface;
    }
}