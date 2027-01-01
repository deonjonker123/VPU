package com.misterd.vpu.util;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.compat.accessories.AccessoryCompat;
import com.misterd.vpu.entity.VPUEntities;
import com.misterd.vpu.entity.custom.DeathSpirit;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.PlayerLogoutEvent;
import net.blay09.mods.balm.api.event.TickPhase;
import net.blay09.mods.balm.api.event.TickType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class Spirits {
    private static final Map<UUID, Ground> LAST_GROUND = new HashMap<>();
    private static final Map<UUID, GlobalPos> NEW_SPIRITS = new HashMap<>();

    private record Ground(ResourceKey<Level> dimension, Vec3 position) {}

    private record InventorySlot(Inventory inventory, int index) implements ItemSlot {

        @Override
        public ItemStack get() {
            return inventory.getItem(index);
        }

        @Override
        public boolean set(ItemStack stack) {
            inventory.setItem(index, stack);
            return true;
        }

        @Override
        public boolean dropsOnDeath() {
            return !EnchantmentHelper.has(get(), EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP);
        }
    }

    public static void register() {
        Balm.getEvents().onTickEvent(TickType.ServerPlayer, TickPhase.End, Spirits::rememberGround);
        Balm.getEvents().onEvent(PlayerLogoutEvent.class, event -> LAST_GROUND.remove(event.getPlayer().getUUID()));
    }

    public static VanillaplusutilsConfig.SpiritSettings config() {
        return Vanillaplusutils.config().spirits;
    }

    public static String getInventoryKey(int index) {
        return "inventory:" + index;
    }

    public static void onDeath(ServerPlayer player) {
        if (!config().enabled) return;

        ServerLevel level = player.serverLevel();
        if (level.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;

        Vec3 position = findPosition(player);
        Map<String, ItemStack> items = takeItems(player);
        if (items.isEmpty()) return;

        BlockPos pos = BlockPos.containing(position);
        level.getChunkAt(pos);
        DeathSpirit spirit = new DeathSpirit(VPUEntities.DEATH_SPIRIT.value(), level);
        spirit.setPos(position);
        spirit.fill(player.getUUID(), items, getKeptExperience(player));
        player.skipDropExperience();

        if (!level.addFreshEntity(spirit)) {
            spirit.dropContents();
            return;
        }
        NEW_SPIRITS.put(player.getUUID(), GlobalPos.of(level.dimension(), pos));
        level.playSound(null, pos, SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void updateDeathLocation(ServerPlayer player) {
        GlobalPos spirit = NEW_SPIRITS.remove(player.getUUID());
        if (spirit != null) player.setLastDeathLocation(Optional.of(spirit));
    }

    public static void collect(ServerPlayer player, DeathSpirit spirit) {
        if (!player.isAlive() || player.isSpectator() || spirit.isRising()) return;

        Map<String, ItemSlot> slots = getSlots(player);
        List<ItemStack> leftovers = new ArrayList<>();
        spirit.takeItems().forEach((key, stack) -> {
            ItemSlot slot = slots.get(key);
            if (slot == null || !slot.get().isEmpty() || !slot.set(stack)) leftovers.add(stack);
        });
        leftovers.forEach(player.getInventory()::placeItemBackInInventory);
        player.giveExperiencePoints(spirit.takeExperience());
        spirit.rise();

        ServerLevel level = player.serverLevel();
        level.playSound(null, spirit.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.0F, 1.5F);
        level.sendParticles(ParticleTypes.SOUL, spirit.getX(), spirit.getY() + 1.0, spirit.getZ(), 20, 0.4, 0.6, 0.4, 0.02);
    }

    private static Map<String, ItemSlot> getSlots(Player player) {
        Map<String, ItemSlot> slots = new LinkedHashMap<>();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            slots.put(getInventoryKey(i), new InventorySlot(inventory, i));
        }
        slots.putAll(AccessoryCompat.getSlots(player));
        return slots;
    }

    private static Map<String, ItemStack> takeItems(Player player) {
        Map<String, ItemStack> items = new LinkedHashMap<>();
        getSlots(player).forEach((key, slot) -> {
            ItemStack stack = slot.get().copy();
            if (stack.isEmpty() || !slot.dropsOnDeath()) return;
            if (slot.set(ItemStack.EMPTY)) items.put(key, stack);
        });
        return items;
    }

    private static void rememberGround(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator() || !player.onGround() || player.isInLava()) return;
        LAST_GROUND.put(player.getUUID(), new Ground(player.level().dimension(), player.position()));
    }

    private static Vec3 findPosition(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        if (pos.getY() >= level.getMinBuildHeight()) {
            if (player.onGround() && !player.isInLava() && fits(level, player.position())) return player.position();

            BlockPos floor = findFloor(level, pos);
            if (floor != null) {
                Vec3 position = floor.equals(pos) ? player.position() : Vec3.atBottomCenterOf(floor);
                if (fits(level, position)) return position;
            }

            Vec3 spot = DeathTrip.findSpot(level, pos);
            if (spot != null) return spot;
        }

        Ground ground = LAST_GROUND.get(player.getUUID());
        if (ground != null && ground.dimension().equals(level.dimension())) return ground.position();
        return new Vec3(player.getX(), Mth.clamp(player.getY(), level.getMinBuildHeight(), level.getMaxBuildHeight()), player.getZ());
    }

    @Nullable
    private static BlockPos findFloor(ServerLevel level, BlockPos start) {
        BlockPos.MutableBlockPos pos = start.mutable();
        while (pos.getY() >= level.getMinBuildHeight()) {
            if (level.getFluidState(pos).is(FluidTags.LAVA)) return null;

            BlockPos below = pos.below();
            if (level.getFluidState(pos).is(FluidTags.WATER) || level.getFluidState(below).is(FluidTags.WATER)) return pos.immutable();
            if (isSolid(level, pos) || isSolid(level, below)) return pos.immutable();
            pos.move(Direction.DOWN);
        }
        return null;
    }

    private static boolean isSolid(ServerLevel level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static boolean fits(ServerLevel level, Vec3 position) {
        return level.noCollision(VPUEntities.DEATH_SPIRIT.value().getDimensions().makeBoundingBox(position).deflate(0.05));
    }

    private static int getKeptExperience(ServerPlayer player) {
        double level = player.experienceLevel;
        double points = level * level + 6.0 * level;
        if (level > 31) {
            points = 4.5 * level * level - 162.5 * level + 2220.0;
        } else if (level > 16) {
            points = 2.5 * level * level - 40.5 * level + 360.0;
        }
        points += player.experienceProgress * player.getXpNeededForNextLevel();

        int loss = Mth.clamp(config().xpLossPercent, 0, 100);
        return (int) (points * (100 - loss) / 100.0);
    }
}