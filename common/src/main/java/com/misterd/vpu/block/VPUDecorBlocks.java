package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.BrazierBlock;
import com.misterd.vpu.block.custom.RopeBlock;
import com.misterd.vpu.block.custom.WeatheringBrazierBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public class VPUDecorBlocks {
    public static final List<DeferredBlock> BRAZIERS = new ArrayList<>();

    public static final DeferredBlock ROPE = VPUBlocks.registerBlock("rope",
            p -> new RopeBlock(p.strength(0.4F).sound(SoundType.WOOL).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY))
            {
                public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.translatable("tooltip.vpu.rope.line1").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));
                    tooltipComponents.add(Component.translatable("tooltip.vpu.rope.line2").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));
                    tooltipComponents.add(Component.translatable("tooltip.vpu.rope.line3").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                }
            }
    );

    public static final DeferredBlock BRAZIER = registerBrazier("brazier", SoundType.METAL, BrazierBlock::new);

    public static final Map<WeatherState, DeferredBlock> COPPER_BRAZIERS = registerCopperBraziers("", WeatheringBrazierBlock::new);
    public static final Map<WeatherState, DeferredBlock> WAXED_COPPER_BRAZIERS = registerCopperBraziers("waxed_", (state, p) -> new BrazierBlock(p));

    private static DeferredBlock registerBrazier(String name, SoundType sound, Function<BlockBehaviour.Properties, Block> factory) {
        DeferredBlock brazier = VPUBlocks.registerBlock(name, p -> factory.apply(p.strength(2F, 6F).sound(sound).noOcclusion()
                .pushReaction(PushReaction.DESTROY).lightLevel(state -> state.getValue(BrazierBlock.LIT) ? 15 : 0)));
        BRAZIERS.add(brazier);
        return brazier;
    }

    private static Map<WeatherState, DeferredBlock> registerCopperBraziers(String prefix, BiFunction<WeatherState, BlockBehaviour.Properties, Block> factory) {
        Map<WeatherState, DeferredBlock> braziers = new EnumMap<>(WeatherState.class);
        for (WeatherState state : WeatherState.values()) {
            String age = state == WeatherState.UNAFFECTED ? "" : state.getSerializedName() + "_";
            braziers.put(state, registerBrazier(prefix + age + "copper_brazier", SoundType.COPPER, p -> factory.apply(state, p)));
        }
        return braziers;
    }

    public static void register() {}
}