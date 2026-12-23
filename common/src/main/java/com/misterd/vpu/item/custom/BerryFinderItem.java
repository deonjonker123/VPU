package com.misterd.vpu.item.custom;

import com.misterd.vpu.block.VPUCobblemonBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class BerryFinderItem extends Item {

    private static final TagKey<Block> BERRIES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(VPUCobblemonBlocks.COBBLEMON, "berries"));
    private static final String BERRY_SUFFIX = "_berry";
    private static final int RANGE = 256;
    private static final int COOLDOWN = 40;

    public BerryFinderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) player.sendSystemMessage(search(serverLevel, player, stack));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private Component search(ServerLevel level, Player player, ItemStack stack) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (name == null) return Component.translatable("message.vpu.berryfinder.unnamed").withStyle(ChatFormatting.RED);

        Block berry = getBerry(name.getString());
        if (berry == null) return Component.translatable("message.vpu.berryfinder.unknown", name.getString()).withStyle(ChatFormatting.RED);

        player.getCooldowns().addCooldown(this, COOLDOWN);

        BlockPos origin = player.blockPosition();
        BlockPos nearest = findNearest(level, origin, berry);
        Component berryName = getBerryName(berry);
        if (nearest == null) return Component.translatable("message.vpu.berryfinder.not_found", berryName, RANGE).withStyle(ChatFormatting.RED);

        long distance = Math.round(Math.sqrt(nearest.distSqr(origin)));
        return Component.translatable("message.vpu.berryfinder.found", berryName, nearest.getX(), nearest.getY(), nearest.getZ(), distance)
                .withStyle(ChatFormatting.GREEN);
    }

    @Nullable
    private static Block getBerry(String name) {
        String berry = name.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        String path = berry.endsWith(BERRY_SUFFIX) ? berry : berry + BERRY_SUFFIX;

        for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(BERRIES)) {
            Block block = holder.value();
            if (BuiltInRegistries.BLOCK.getKey(block).getPath().equals(path)) return block;
        }
        return null;
    }

    private static Component getBerryName(Block berry) {
        return Component.translatable(BuiltInRegistries.BLOCK.getKey(berry).toLanguageKey("item"));
    }

    @Nullable
    private static BlockPos findNearest(ServerLevel level, BlockPos origin, Block berry) {
        int centerX = SectionPos.blockToSectionCoord(origin.getX());
        int centerZ = SectionPos.blockToSectionCoord(origin.getZ());
        int chunkRange = SectionPos.blockToSectionCoord(RANGE);

        BlockPos nearest = null;
        double nearestDistance = RANGE * RANGE;
        for (int x = centerX - chunkRange; x <= centerX + chunkRange; x++) {
            for (int z = centerZ - chunkRange; z <= centerZ + chunkRange; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;

                for (BlockPos pos : chunk.getBlockEntitiesPos()) {
                    double distance = pos.distSqr(origin);
                    if (distance <= nearestDistance && chunk.getBlockState(pos).is(berry)) {
                        nearest = pos;
                        nearestDistance = distance;
                    }
                }
            }
        }
        return nearest;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_NAME) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.vpu.berryfinder").withStyle(ChatFormatting.GOLD));
    }
}