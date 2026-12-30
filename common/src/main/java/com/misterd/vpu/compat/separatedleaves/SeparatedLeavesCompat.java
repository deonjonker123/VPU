package com.misterd.vpu.compat.separatedleaves;

import com.mojang.logging.LogUtils;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;

public class SeparatedLeavesCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String SEPARATED_LEAVES = "separatedleaves";
    private static final String RELOAD_CLASS = "nl.teamdiopside.separatedleaves.Reload";
    private static final ResourceLocation ALLOW_MISMATCHED = ResourceLocation.fromNamespaceAndPath(SEPARATED_LEAVES, "allow_mismatched_leaves");
    private static final TagKey<Biome> MISMATCHED_BIOMES = TagKey.create(Registries.BIOME, ALLOW_MISMATCHED);
    private static final TagKey<Structure> MISMATCHED_STRUCTURES = TagKey.create(Registries.STRUCTURE, ALLOW_MISMATCHED);

    private static List<?> rules = List.of();
    private static Set<?> biomeNamespaces = Set.of();
    private static Method leavesGetter;
    private static Method logsGetter;
    private static boolean connected;

    public static void register() {
        if (!Balm.isModLoaded(SEPARATED_LEAVES)) return;

        try {
            Class<?> reload = Class.forName(RELOAD_CLASS);
            Class<?> rule = Class.forName(RELOAD_CLASS + "$LeavesRule");
            leavesGetter = rule.getMethod("leaves");
            logsGetter = rule.getMethod("logs");
            rules = (List<?>) reload.getField("LEAVES_RULES").get(null);
            biomeNamespaces = (Set<?>) reload.getField("BIOME_NAMESPACES").get(null);
            connected = true;
        } catch (ReflectiveOperationException | ClassCastException e) {
            LOGGER.error("Failed to connect tree felling to Separated Leaves", e);
        }
    }

    public static boolean isActive(ServerLevel level, BlockPos pos) {
        if (!connected) return false;

        Holder<Biome> biome = level.getBiome(pos);
        boolean knownBiome = biome.unwrapKey().map(key -> biomeNamespaces.contains(key.location().getNamespace())).orElse(false);
        if (!knownBiome || biome.is(MISMATCHED_BIOMES)) return false;
        return !level.structureManager().getStructureWithPieceAt(pos, MISMATCHED_STRUCTURES).isValid();
    }

    public static boolean connects(BlockState leaf, BlockState support) {
        Block leafBlock = leaf.getBlock();
        Block supportBlock = support.getBlock();
        boolean hasRule = false;
        try {
            for (Object rule : rules) {
                Set<?> leaves = (Set<?>) leavesGetter.invoke(rule);
                if (!leaves.contains(leafBlock)) continue;

                hasRule = true;
                if (leaves.contains(supportBlock) || ((Set<?>) logsGetter.invoke(rule)).contains(supportBlock)) return true;
            }
        } catch (ReflectiveOperationException e) {
            LOGGER.error("Failed to read the Separated Leaves rules", e);
            return true;
        }
        return !hasRule;
    }
}