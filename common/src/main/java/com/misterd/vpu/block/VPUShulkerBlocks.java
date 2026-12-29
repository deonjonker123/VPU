package com.misterd.vpu.block;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.custom.ReinforcedShulkerBoxBlock;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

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
        Block vanillaBox = ShulkerBoxBlock.getBlockByColor(color);
        DeferredBlock box = Vanillaplusutils.blocks.register(prefix + "reinforced_shulker_box",
                        p -> new ReinforcedShulkerBoxBlock(color, BlockBehaviour.Properties.ofFullCopy(vanillaBox)), p -> p)
                .withDefaultItem(p -> p.stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY))
                .asDeferredBlock();
        REINFORCED_SHULKER_BOXES.put(box, vanillaBox);
        return box;
    }

    public static void register() {}
}