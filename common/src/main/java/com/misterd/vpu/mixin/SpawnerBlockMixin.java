package com.misterd.vpu.mixin;

import com.misterd.vpu.util.SpawnerUpgrade;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(SpawnerBlock.class)
public abstract class SpawnerBlockMixin extends BaseEntityBlock {

    protected SpawnerBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>(super.getDrops(state, params));
        ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
        BlockEntity spawner = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);

        if (tool != null && spawner != null && vpu$canPickUpSpawner(params.getLevel(), tool)) {
            CompoundTag tag = spawner.saveCustomOnly(params.getLevel().registryAccess());
            tag.remove("Delay");
            ItemStack drop = new ItemStack(Blocks.SPAWNER);
            BlockItem.setBlockEntityData(drop, spawner.getType(), tag);
            drops.add(drop);
        }
        return drops;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || !(placer instanceof Player player) || player.isCreative()) return;

        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        BlockEntity spawner = level.getBlockEntity(pos);
        if (data != null && spawner != null) data.loadInto(spawner, level.registryAccess());
    }

    @Inject(method = "appendHoverText", at = @At("TAIL"))
    private void vpu$showUpgrade(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag, CallbackInfo ci) {
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data != null) tooltip.addAll(SpawnerUpgrade.tooltip(data.copyTag()));
    }

    @Inject(method = "spawnAfterBreak", at = @At("HEAD"), cancellable = true)
    private void vpu$noExperienceWhenPickedUp(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience, CallbackInfo ci) {
        if (vpu$canPickUpSpawner(level, stack)) ci.cancel();
    }

    @Unique
    private static boolean vpu$canPickUpSpawner(ServerLevel level, ItemStack tool) {
        if (!VPUFeatures.config().spawners) return false;
        if (!tool.is(ItemTags.PICKAXES) || !tool.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState())) return false;
        var silkTouch = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0;
    }
}