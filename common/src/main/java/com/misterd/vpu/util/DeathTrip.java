package com.misterd.vpu.util;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.block.custom.BrazierBlock;
import com.misterd.vpu.entity.custom.DeathSpirit;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.LivingDamageEvent;
import net.blay09.mods.balm.api.event.PlayerLogoutEvent;
import net.blay09.mods.balm.api.event.TickPhase;
import net.blay09.mods.balm.api.event.TickType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DeathTrip {
    private static final int CHANNEL_TICKS = 60;
    private static final int MIN_CONFIRM_TICKS = 10;
    private static final int MAX_CONFIRM_TICKS = 200;
    private static final int SEARCH_RADIUS = 16;

    private static final Map<UUID, Offer> OFFERS = new HashMap<>();
    private static final Map<UUID, Channel> CHANNELS = new HashMap<>();
    private static final Map<UUID, Home> HOMES = new HashMap<>();
    private static final Map<UUID, Integer> PROTECTED = new HashMap<>();

    private record Offer(GlobalPos brazier, int clicked) {}

    private record Channel(GlobalPos brazier, Vec3 start, int end, @Nullable InteractionHand hand) {
        private boolean isGoingHome() {
            return hand == null;
        }
    }

    private record Home(GlobalPos brazier, int end) {}

    public static void register() {
        Balm.getEvents().onEvent(PlayerLogoutEvent.class, event -> forget(event.getPlayer().getUUID()));
        Balm.getEvents().onEvent(LivingDamageEvent.class, DeathTrip::onDamage);
        Balm.getEvents().onTickEvent(TickType.Server, TickPhase.Start, DeathTrip::onTick);
    }

    public static VanillaplusutilsConfig.DeathTripSettings config() {
        return Vanillaplusutils.config().deathTrip;
    }

    public static boolean isPayment(ItemStack stack) {
        return config().enabled && stack.is(getItem());
    }

    public static boolean isProtected(LivingEntity entity) {
        return entity instanceof ServerPlayer && PROTECTED.containsKey(entity.getUUID());
    }

    public static void onDeath(ServerPlayer player) {
        forget(player.getUUID());
        DeathRecords.get(player.server).remember(player.getUUID(), player.server.overworld().getGameTime(), config().repeatDeathMinutes * 1200L);
    }

    public static void useBrazier(ServerPlayer player, BlockPos pos, InteractionHand hand) {
        if (CHANNELS.containsKey(player.getUUID())) return;

        GlobalPos death = getDeath(player);
        if (death == null) {
            sendMessage(player, "none");
            return;
        }

        GlobalPos brazier = GlobalPos.of(player.level().dimension(), pos);
        int cost = getCost(player, brazier, death);
        if (!canPay(player, hand, cost)) {
            sendMessage(player, "cost", cost, getItem().getDescription());
            return;
        }

        int now = player.server.getTickCount();
        Offer offer = OFFERS.put(player.getUUID(), new Offer(brazier, now));
        if (offer != null && offer.brazier().equals(brazier)) {
            int waited = now - offer.clicked();
            if (waited < MIN_CONFIRM_TICKS) return;
            if (waited <= MAX_CONFIRM_TICKS) {
                OFFERS.remove(player.getUUID());
                startChannel(player, brazier, hand);
                return;
            }
        }

        if (brazier.dimension().equals(death.dimension())) {
            sendMessage(player, "offer", (int) getDistance(brazier, death), cost, getItem().getDescription());
        } else {
            sendMessage(player, "offer_dimension", cost, getItem().getDescription());
        }
    }

    public static void goHome(ServerPlayer player) {
        if (!config().enabled || !config().tripHome || CHANNELS.containsKey(player.getUUID())) return;

        Home home = HOMES.get(player.getUUID());
        if (home == null) {
            sendMessage(player, "no_home");
            return;
        }
        startChannel(player, home.brazier(), null);
    }

    private static void startChannel(ServerPlayer player, GlobalPos brazier, @Nullable InteractionHand hand) {
        CHANNELS.put(player.getUUID(), new Channel(brazier, player.position(), player.server.getTickCount() + CHANNEL_TICKS, hand));
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1.0F, 1.0F);
        sendMessage(player, "start");
    }

    private static void onDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && CHANNELS.remove(player.getUUID()) != null) sendMessage(player, "cancelled");
        if (event.getDamageSource().getEntity() instanceof ServerPlayer attacker && attacker != event.getEntity()) PROTECTED.remove(attacker.getUUID());
    }

    private static void onTick(MinecraftServer server) {
        int now = server.getTickCount();
        PROTECTED.values().removeIf(end -> now >= end);
        HOMES.values().removeIf(home -> now >= home.end());
        if (CHANNELS.isEmpty()) return;

        for (UUID id : List.copyOf(CHANNELS.keySet())) {
            Channel channel = CHANNELS.get(id);
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (channel == null) continue;
            if (player == null) {
                CHANNELS.remove(id);
            } else if (!canContinue(player, channel)) {
                CHANNELS.remove(id);
                sendMessage(player, "cancelled");
            } else if (now < channel.end()) {
                spawnParticles(player, channel);
            } else {
                CHANNELS.remove(id);
                finish(player, channel);
            }
        }
    }

    private static boolean canContinue(ServerPlayer player, Channel channel) {
        if (!player.isAlive() || player.isSpectator()) return false;
        if (channel.isGoingHome()) return player.position().closerThan(channel.start(), 0.5);
        if (!player.level().dimension().equals(channel.brazier().dimension())) return false;

        BlockState state = player.level().getBlockState(channel.brazier().pos());
        return player.position().closerThan(channel.start(), 1.5)
                && state.getBlock() instanceof BrazierBlock && state.getValue(BrazierBlock.LIT);
    }

    private static void spawnParticles(ServerPlayer player, Channel channel) {
        Vec3 center = channel.isGoingHome() ? player.position() : Vec3.atBottomCenterOf(channel.brazier().pos()).add(0.0, 1.0, 0.0);
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.DRAGON_BREATH, center.x, center.y, center.z, 4, 0.15, 0.2, 0.15, 0.01);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z, 4, 0.2, 0.3, 0.2, 0.02);
    }

    private static void finish(ServerPlayer player, Channel channel) {
        if (channel.isGoingHome()) {
            if (travel(player, channel.brazier())) HOMES.remove(player.getUUID());
            return;
        }

        GlobalPos death = getDeath(player);
        if (death == null) return;

        int cost = getCost(player, channel.brazier(), death);
        if (!canPay(player, channel.hand(), cost)) {
            sendMessage(player, "cost", cost, getItem().getDescription());
            return;
        }

        ItemStack payment = player.getItemInHand(channel.hand());
        if (!travel(player, death)) return;

        payment.consume(cost, player);
        DeathRecords.get(player.server).close(player.getUUID());
        int now = player.server.getTickCount();
        PROTECTED.put(player.getUUID(), now + Math.max(config().safeSeconds, 0) * 20);
        if (config().tripHome) {
            int minutes = Math.max(config().tripHomeMinutes, 1);
            HOMES.put(player.getUUID(), new Home(channel.brazier(), now + minutes * 1200));
            sendMessage(player, "home", Component.keybind("key.vpu.trip_home"), minutes);
        }
    }

    private static boolean travel(ServerPlayer player, GlobalPos target) {
        ServerLevel level = player.server.getLevel(target.dimension());
        Vec3 spot = level == null ? null : findSpot(level, target.pos());
        if (spot == null) {
            sendMessage(player, "no_spot");
            return false;
        }

        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.teleportTo(level, spot.x, spot.y, spot.z, player.getYRot(), player.getXRot());
        player.resetFallDistance();
        level.playSound(null, BlockPos.containing(spot), SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Nullable
    public static Vec3 findSpot(ServerLevel level, BlockPos target) {
        BlockPos center = target.atY(Mth.clamp(target.getY(), level.getMinBuildHeight(), level.getMaxBuildHeight() - 1));
        return BlockPos.findClosestMatch(center, SEARCH_RADIUS, SEARCH_RADIUS, pos -> getSafeSpot(level, pos, false) != null)
                .map(pos -> getSafeSpot(level, pos, false))
                .or(() -> BlockPos.findClosestMatch(center, SEARCH_RADIUS, SEARCH_RADIUS, pos -> getSafeSpot(level, pos, true) != null)
                        .map(pos -> getSafeSpot(level, pos, true)))
                .orElse(null);
    }

    @Nullable
    private static Vec3 getSafeSpot(ServerLevel level, BlockPos pos, boolean allowWater) {
        if (level.isOutsideBuildHeight(pos)) return null;
        if (!isFluidSafe(level.getFluidState(pos), allowWater) || !isFluidSafe(level.getFluidState(pos.above()), allowWater)) return null;

        Vec3 spot = DismountHelper.findSafeDismountLocation(EntityType.PLAYER, level, pos, true);
        if (spot == null) return null;
        boolean occupied = !level.getEntitiesOfClass(DeathSpirit.class, EntityType.PLAYER.getDimensions().makeBoundingBox(spot)).isEmpty();
        return occupied ? null : spot;
    }

    private static boolean isFluidSafe(FluidState fluid, boolean allowWater) {
        return fluid.isEmpty() || allowWater && fluid.is(FluidTags.WATER);
    }

    @Nullable
    private static GlobalPos getDeath(ServerPlayer player) {
        if (!DeathRecords.get(player.server).isOpen(player.getUUID())) return null;
        return player.getLastDeathLocation().orElse(null);
    }

    private static int getCost(ServerPlayer player, GlobalPos brazier, GlobalPos death) {
        int cost = getDistanceStep(brazier, death) * Math.max(config().itemsPerStep, 1);
        cost += DeathRecords.get(player.server).getStreak(player.getUUID()) * Math.max(config().repeatDeathCost, 0);
        return Mth.clamp(cost, 1, getItem().getDefaultMaxStackSize());
    }

    private static int getDistanceStep(GlobalPos brazier, GlobalPos death) {
        if (!brazier.dimension().equals(death.dimension())) return 4;

        double distance = getDistance(brazier, death);
        if (distance <= config().shortDistance) return 1;
        if (distance <= config().mediumDistance) return 2;
        return distance <= config().longDistance ? 3 : 4;
    }

    private static double getDistance(GlobalPos brazier, GlobalPos death) {
        return Math.sqrt(brazier.pos().distSqr(death.pos()));
    }

    private static boolean canPay(ServerPlayer player, InteractionHand hand, int cost) {
        ItemStack stack = player.getItemInHand(hand);
        return isPayment(stack) && (player.hasInfiniteMaterials() || stack.getCount() >= cost);
    }

    private static Item getItem() {
        ResourceLocation id = ResourceLocation.tryParse(config().item);
        return id == null ? Items.ENDER_PEARL : BuiltInRegistries.ITEM.getOptional(id).orElse(Items.ENDER_PEARL);
    }

    private static void forget(UUID id) {
        OFFERS.remove(id);
        CHANNELS.remove(id);
        HOMES.remove(id);
        PROTECTED.remove(id);
    }

    private static void sendMessage(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("message.vpu.death_trip." + key, args), true);
    }
}