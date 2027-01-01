package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.BrazierBlock;
import com.misterd.vpu.block.custom.RopeBlock;
import com.misterd.vpu.block.custom.WeatheringBrazierBlock;
import com.misterd.vpu.item.custom.RopeItem;
import com.misterd.vpu.Vanillaplusutils;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public class VPUDecorBlocks {
    public static final List<DeferredBlock> BRAZIERS = new ArrayList<>();

    public static final DeferredBlock ROPE = Vanillaplusutils.blocks.register("rope", RopeBlock::new,
                    p -> p.strength(0.4F).sound(BlockSoundSets.WOOL).noCollision().noOcclusion().pushReaction(PushReaction.POPPED))
            .withItem(RopeItem::new)
            .asDeferredBlock();

    public static final DeferredBlock BRAZIER = registerBrazier("brazier", BlockSoundSets.METAL, BrazierBlock::new);

    public static final Map<WeatherState, DeferredBlock> COPPER_BRAZIERS = registerCopperBraziers("", WeatheringBrazierBlock::new);
    public static final Map<WeatherState, DeferredBlock> WAXED_COPPER_BRAZIERS = registerCopperBraziers("waxed_", (state, p) -> new BrazierBlock(p));

    private static DeferredBlock registerBrazier(String name, ResourceKey<BlockSoundSet> sound, Function<BlockBehaviour.Properties, Block> factory) {
        DeferredBlock brazier = VPUBlocks.registerBlock(name, p -> factory.apply(p.strength(2F, 6F).sound(sound).noOcclusion()
                .pushReaction(PushReaction.POPPED).lightLevel(state -> state.getValue(BrazierBlock.LIT) ? 15 : 0)));
        BRAZIERS.add(brazier);
        return brazier;
    }

    private static Map<WeatherState, DeferredBlock> registerCopperBraziers(String prefix, BiFunction<WeatherState, BlockBehaviour.Properties, Block> factory) {
        Map<WeatherState, DeferredBlock> braziers = new EnumMap<>(WeatherState.class);
        for (WeatherState state : WeatherState.values()) {
            String age = state == WeatherState.UNAFFECTED ? "" : state.getSerializedName() + "_";
            braziers.put(state, registerBrazier(prefix + age + "copper_brazier", BlockSoundSets.COPPER, p -> factory.apply(state, p)));
        }
        return braziers;
    }

    public static void register() {}
}