package com.misterd.vpu.block;

import com.misterd.vpu.block.custom.ReinforcedShulkerBoxBlock;
import com.misterd.vpu.Vanillaplusutils;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class VPUShulkerBlocks {
    public static final Map<DeferredBlock, Block> REINFORCED_SHULKER_BOXES = new LinkedHashMap<>();

    public static final DeferredBlock REINFORCED_SHULKER_BOX = registerShulkerBox("", null);

    private static final Map<DyeColor, DeferredBlock> DYED_SHULKER_BOXES = registerDyedShulkerBoxes();

    public static DeferredBlock byColor(@Nullable DyeColor color) {
        return color == null ? REINFORCED_SHULKER_BOX : DYED_SHULKER_BOXES.get(color);
    }

    private static Map<DyeColor, DeferredBlock> registerDyedShulkerBoxes() {
        Map<DyeColor, DeferredBlock> boxes = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            boxes.put(color, registerShulkerBox(color.getName() + "_", color));
        }
        return boxes;
    }

    private static DeferredBlock registerShulkerBox(String prefix, @Nullable DyeColor color) {
        Block vanillaBox = getVanillaBox(color);
        DeferredBlock box = Vanillaplusutils.blocks.register(prefix + "reinforced_shulker_box",
                        p -> new ReinforcedShulkerBoxBlock(color, p), p -> BlockBehaviour.Properties.ofFullCopy(vanillaBox))
                .withDefaultItem(p -> p.stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).dispensed(DispenseBehaviorIds.SHULKER_BOX))
                .asDeferredBlock();
        REINFORCED_SHULKER_BOXES.put(box, vanillaBox);
        return box;
    }

    private static Block getVanillaBox(@Nullable DyeColor color) {
        if (color == null) return Blocks.SHULKER_BOX;
        return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(color.getName() + "_shulker_box"));
    }

    public static void register() {}
}