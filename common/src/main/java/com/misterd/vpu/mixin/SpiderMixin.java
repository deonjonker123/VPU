package com.misterd.vpu.mixin;

import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Spider.class)
public abstract class SpiderMixin {

    @Unique
    private static final int vpu$WATER_DEPTH = 4;

    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/spider/Spider;setClimbing(Z)V"))
    private boolean vpu$washOut(boolean climbing) {
        return climbing && !(VPUFeatures.config().washedOutSpiders && vpu$isOverWater());
    }

    @Unique
    private boolean vpu$isOverWater() {
        Spider spider = (Spider) (Object) this;
        if (spider.isInWater()) return true;

        Level level = spider.level();
        BlockPos.MutableBlockPos pos = spider.blockPosition().mutable();
        for (int i = 0; i <= vpu$WATER_DEPTH; i++) {
            if (level.getFluidState(pos).is(FluidTags.WATER)) return true;
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) return false;
            pos.move(0, -1, 0);
        }
        return false;
    }
}