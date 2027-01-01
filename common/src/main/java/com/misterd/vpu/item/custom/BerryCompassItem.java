package com.misterd.vpu.item.custom;

import com.misterd.vpu.block.VPUCobblemonBlocks;
import com.misterd.vpu.item.VPUDataComponents;
import com.misterd.vpu.util.VPUFeatures;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class BerryCompassItem extends Item {

    private static final TagKey<Block> BERRIES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(VPUCobblemonBlocks.COBBLEMON, "berries"));
    private static final String BERRY_SUFFIX = "_berry";
    private static final int FRUIT_AGE = 5;
    private static final int RANGE = 256;
    private static final int SEARCH_INTERVAL = 20;

    public BerryCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player)) return;
        if ((entity.tickCount + slot) % SEARCH_INTERVAL != 0) return;

        GlobalPos target = findTarget(serverLevel, entity.blockPosition(), stack);
        if (target == null) {
            stack.remove(VPUDataComponents.BERRY_TARGET.value());
        } else if (!target.equals(stack.get(VPUDataComponents.BERRY_TARGET.value()))) {
            stack.set(VPUDataComponents.BERRY_TARGET.value(), target);
        }
    }

    @Nullable
    private static GlobalPos findTarget(ServerLevel level, BlockPos origin, ItemStack stack) {
        Block berry = getBerry(stack);
        if (berry == null || !VPUFeatures.isBerryCompassEnabled()) return null;

        BlockPos nearest = findNearest(level, origin, berry);
        return nearest == null ? null : GlobalPos.of(level.dimension(), nearest);
    }

    @Nullable
    private static Block getBerry(ItemStack stack) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (name == null) return null;

        String berry = name.getString().trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        String path = berry.endsWith(BERRY_SUFFIX) ? berry : berry + BERRY_SUFFIX;

        for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(BERRIES)) {
            Block block = holder.value();
            if (BuiltInRegistries.BLOCK.getKey(block).getPath().equals(path)) return block;
        }
        return null;
    }

    @Nullable
    private static BlockPos findNearest(ServerLevel level, BlockPos origin, Block berry) {
        int centerX = SectionPos.blockToSectionCoord(origin.getX());
        int centerZ = SectionPos.blockToSectionCoord(origin.getZ());
        int chunkRange = SectionPos.blockToSectionCoord(RANGE);

        BlockPos nearestFruit = null;
        BlockPos nearestGrowing = null;
        double fruitDistance = RANGE * RANGE;
        double growingDistance = RANGE * RANGE;
        for (int x = centerX - chunkRange; x <= centerX + chunkRange; x++) {
            for (int z = centerZ - chunkRange; z <= centerZ + chunkRange; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;

                for (BlockPos pos : chunk.getBlockEntitiesPos()) {
                    double distance = pos.distSqr(origin);
                    if (distance > fruitDistance) continue;

                    BlockState state = chunk.getBlockState(pos);
                    if (!state.is(berry)) continue;

                    if (hasFruit(state)) {
                        nearestFruit = pos;
                        fruitDistance = distance;
                    } else if (distance <= growingDistance) {
                        nearestGrowing = pos;
                        growingDistance = distance;
                    }
                }
            }
        }
        return nearestFruit == null ? nearestGrowing : nearestFruit;
    }

    private static boolean hasFruit(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && age.getName().equals("age")) return state.getValue(age) >= FRUIT_AGE;
        }
        return true;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(VPUDataComponents.BERRY_TARGET.value()) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(getStatus(stack).withStyle(ChatFormatting.GRAY));
    }

    private static MutableComponent getStatus(ItemStack stack) {
        if (!VPUFeatures.isBerryCompassEnabled()) return Component.translatable("tooltip.vpu.berry_compass.disabled");
        if (!stack.has(DataComponents.CUSTOM_NAME)) return Component.translatable("tooltip.vpu.berry_compass.unnamed");

        Block berry = getBerry(stack);
        if (berry == null) return Component.translatable("tooltip.vpu.berry_compass.unknown");

        Component berryName = Component.translatable(BuiltInRegistries.BLOCK.getKey(berry).toLanguageKey("item"));
        boolean found = stack.has(VPUDataComponents.BERRY_TARGET.value());
        return Component.translatable(found ? "tooltip.vpu.berry_compass.found" : "tooltip.vpu.berry_compass.not_found", berryName);
    }
}