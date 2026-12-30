package com.misterd.vpu.mixin;

import com.misterd.vpu.util.Mowing;
import com.misterd.vpu.util.TreeFelling;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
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

    @Unique
    private TagKey<Block> vpu$plants;

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void vpu$findConnected(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        vpu$tree = TreeFelling.find(player, level, pos);
        vpu$plants = Mowing.find(player, level, pos);
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void vpu$breakConnected(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        TreeFelling.Tree tree = vpu$tree;
        TagKey<Block> plants = vpu$plants;
        vpu$tree = null;
        vpu$plants = null;
        if (!cir.getReturnValue()) return;

        if (tree != null) TreeFelling.fell(player, level, tree);
        if (plants != null) Mowing.mow(player, level, pos, plants);
    }
}