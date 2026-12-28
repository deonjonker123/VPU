package com.misterd.vpu.mixin;

import com.misterd.vpu.util.TreeFelling;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {

    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    @Unique
    private TreeFelling.Tree vpu$tree;

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void vpu$findTree(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        vpu$tree = TreeFelling.find(player, level, pos);
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void vpu$fellTree(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        TreeFelling.Tree tree = vpu$tree;
        vpu$tree = null;
        if (tree != null && cir.getReturnValue()) TreeFelling.fell(player, level, tree);
    }
}