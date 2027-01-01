package com.misterd.vpu.item.custom;

import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.item.VPUDataComponents;
import com.misterd.vpu.util.TrowelRow;
import com.misterd.vpu.util.TrowelUndo;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BuildersTrowelItem extends Item {

    public static final int MAX_LENGTH = 9;
    public static final int ALL_SLOTS_LOCKED = (1 << Inventory.getSelectionSize()) - 1;

    public BuildersTrowelItem(Properties properties) {
        super(properties);
    }

    public static boolean isHeldBy(Player player) {
        return player.isHolding(stack -> stack.getItem() instanceof BuildersTrowelItem);
    }

    public static int getLength(ItemStack stack) {
        return stack.getOrDefault(VPUDataComponents.TROWEL_LENGTH.value(), 1);
    }

    public static void changeLength(ItemStack stack, boolean longer) {
        int length = getLength(stack) + (longer ? 1 : -1);
        stack.set(VPUDataComponents.TROWEL_LENGTH.value(), Mth.clamp(length, 1, MAX_LENGTH));
    }

    public static boolean isSlotLocked(ItemStack trowel, int slot) {
        return Inventory.isHotbarSlot(slot) && (getLockedSlots(trowel) & 1 << slot) != 0;
    }

    public static void toggleSlotLock(ItemStack trowel, int slot) {
        trowel.set(VPUDataComponents.TROWEL_LOCKED_SLOTS.value(), getLockedSlots(trowel) ^ 1 << slot);
    }

    private static int getLockedSlots(ItemStack trowel) {
        return trowel.getOrDefault(VPUDataComponents.TROWEL_LOCKED_SLOTS.value(), 0);
    }

    public static int getAvailableBlocks(Player player, ItemStack trowel) {
        Inventory inventory = player.getInventory();
        List<ItemStack> blocks = getHotbarBlocks(inventory, trowel, true);
        if (!blocks.isEmpty() && player.hasInfiniteMaterials()) return MAX_LENGTH;

        int available = 0;
        for (int slot = 0; slot < inventory.getNonEquipmentItems().size(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (isSlotLocked(trowel, slot)) continue;
            if (blocks.stream().anyMatch(block -> ItemStack.isSameItemSameComponents(block, stack))) available += stack.getCount();
        }
        return available;
    }

    public static boolean hasRoom(Player player, ItemStack trowel, BlockPos pos) {
        CollisionContext context = CollisionContext.of(player);
        return getHotbarBlocks(player.getInventory(), trowel, true).stream()
                .map(stack -> ((BlockItem) stack.getItem()).getBlock().defaultBlockState())
                .anyMatch(state -> player.level().isUnobstructed(state, pos, context));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        ItemStack trowel = context.getItemInHand();
        int length = getLength(trowel);
        boolean row = length > 1;
        if (getHotbarBlocks(player.getInventory(), trowel, row).isEmpty()) return InteractionResult.PASS;

        Level level = context.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        InteractionHand hand = context.getHand();
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        List<TrowelUndo.Placement> placed = new ArrayList<>();
        if (row) {
            new TrowelRow(player, hand, trowel, hit).visit(length, target -> placeRandomBlock(level, player, hand, trowel, target, true, placed));
        } else {
            placeRandomBlock(level, player, hand, trowel, hit, false, placed);
        }
        if (placed.isEmpty()) return InteractionResult.FAIL;

        TrowelUndo.remember(player, placed);
        if (placed.size() > 1) VPUAdvancements.award(player, VPUAdvancements.TROWEL_ROW);
        SoundType sound = placed.getFirst().state().getSoundType();
        playSoundTo(player, sound);
        return InteractionResult.CONSUME;
    }

    private static void playSoundTo(Player player, SoundType sound) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        serverPlayer.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound.getPlaceSound()), SoundSource.BLOCKS,
                player.getX(), player.getY(), player.getZ(), (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F, player.getRandom().nextLong()));
    }

    private static boolean placeRandomBlock(Level level, Player player, InteractionHand hand, ItemStack trowel, BlockHitResult hit, boolean row, List<TrowelUndo.Placement> placed) {
        Inventory inventory = player.getInventory();
        ItemStack chosen = pickRandom(getHotbarBlocks(inventory, trowel, row), level.getRandom());
        if (chosen == null) return false;

        BlockPlaceContext context = new BlockPlaceContext(player, hand, chosen, hit);
        BlockPos pos = context.getClickedPos();
        if (row && !pos.equals(hit.getBlockPos())) return false;
        if (!level.mayInteract(player, pos)) return false;

        int slot = inventory.getNonEquipmentItems().indexOf(chosen);
        ItemStack used = chosen.copyWithCount(1);
        BlockState previous = level.getBlockState(pos);
        if (!chosen.useOn(context).consumesAction()) return false;

        if (inventory.getItem(slot).isEmpty()) refill(inventory, slot, used);
        return placed.add(new TrowelUndo.Placement(pos.immutable(), previous, level.getBlockState(pos), used));
    }

    private static void refill(Inventory inventory, int hotbarSlot, ItemStack used) {
        for (int slot = Inventory.getSelectionSize(); slot < inventory.getNonEquipmentItems().size(); slot++) {
            if (!ItemStack.isSameItemSameComponents(inventory.getItem(slot), used)) continue;
            inventory.setItem(hotbarSlot, inventory.removeItemNoUpdate(slot));
            return;
        }
    }

    private static List<ItemStack> getHotbarBlocks(Inventory inventory, ItemStack trowel, boolean row) {
        List<ItemStack> blocks = new ArrayList<>();
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            if (isSlotLocked(trowel, slot)) continue;
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof BlockItem item && (!row || isRowBlock(item))) blocks.add(stack);
        }
        return blocks;
    }

    private static boolean isRowBlock(BlockItem item) {
        BlockState state = item.getBlock().defaultBlockState();
        return !state.hasBlockEntity() && !state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF);
    }

    @Nullable
    private static ItemStack pickRandom(List<ItemStack> blocks, RandomSource random) {
        if (blocks.isEmpty()) return null;

        int roll = random.nextInt(blocks.stream().mapToInt(ItemStack::getCount).sum());
        for (ItemStack stack : blocks) {
            roll -= stack.getCount();
            if (roll < 0) return stack;
        }
        return blocks.getFirst();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("tooltip.vpu.builders_trowel").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.vpu.builders_trowel.length", getLength(stack)).withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.vpu.builders_trowel.scroll").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Component.translatable("tooltip.vpu.builders_trowel.lock").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Component.translatable("tooltip.vpu.builders_trowel.undo", Component.keybind("key.vpu.undo_trowel")).withStyle(ChatFormatting.DARK_GRAY));
    }
}