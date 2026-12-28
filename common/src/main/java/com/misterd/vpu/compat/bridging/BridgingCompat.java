package com.misterd.vpu.compat.bridging;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.item.custom.BuildersTrowelItem;
import com.mojang.logging.LogUtils;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class BridgingCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String BRIDGING_MOD = "bridgingmod";
    private static final String BRIDGING_PACKAGE = "me.cg360.mod.bridging.";

    @Nullable
    private static Method targetGetter;
    private static Method configGetter;
    private static Method crouchOnlyGetter;

    public static void register() {
        if (!Balm.isModLoaded(BRIDGING_MOD)) return;

        try {
            Class<?> handlerType = Class.forName(BRIDGING_PACKAGE + "compat.SpecialBridgingHandler");
            Object handler = Proxy.newProxyInstance(handlerType.getClassLoader(), new Class<?>[]{handlerType},
                    (proxy, method, arguments) -> handle(method.getName(), arguments));
            Class.forName(BRIDGING_PACKAGE + "compat.SpecialHandlers")
                    .getMethod("registerSpecialHandler", ResourceLocation.class, handlerType)
                    .invoke(null, Vanillaplusutils.id("builders_trowel"), handler);

            configGetter = Class.forName(BRIDGING_PACKAGE + "BridgingMod").getMethod("getConfig");
            crouchOnlyGetter = configGetter.getReturnType().getMethod("shouldOnlyBridgeWhenCrouched");
            targetGetter = Class.forName(BRIDGING_PACKAGE + "raytrace.BridgingStateTracker").getMethod("getLastTickTarget");
        } catch (ReflectiveOperationException e) {
            LOGGER.error("Failed to connect the Builder's Trowel to Bridging Mod", e);
        }
    }

    @Nullable
    public static BlockHitResult getTarget() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (targetGetter == null || player == null) return null;

        try {
            if ((boolean) crouchOnlyGetter.invoke(configGetter.invoke(null)) && !player.isCrouching()) return null;
            if (!(targetGetter.invoke(null) instanceof Tuple<?, ?> target)) return null;

            BlockPos pos = (BlockPos) target.getA();
            Direction side = (Direction) target.getB();
            return new BlockHitResult(Vec3.atCenterOf(pos), side.getOpposite(), pos, true);
        } catch (ReflectiveOperationException e) {
            LOGGER.error("Failed to read the target from Bridging Mod", e);
            targetGetter = null;
            return null;
        }
    }

    @Nullable
    private static Object handle(String method, Object[] arguments) {
        return switch (method) {
            case "canBePlaced" -> canBePlaced((ItemStack) arguments[0]);
            case "canBePlacedInWorld" -> ((Player) arguments[1]).mayUseItemAt((BlockPos) arguments[3], (Direction) arguments[4], (ItemStack) arguments[0]);
            default -> null;
        };
    }

    private static boolean canBePlaced(ItemStack trowel) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && BuildersTrowelItem.getAvailableBlocks(player, trowel) > 0;
    }
}