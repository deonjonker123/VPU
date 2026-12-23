package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.tag.VPUBlockTags;
import com.misterd.vpu.util.EffigyType;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class EffigyCategory extends AbstractRecipeCategory<EffigyType> {

    public static final RecipeType<EffigyType> TYPE = RecipeType.create(Vanillaplusutils.MOD_ID, "effigies", EffigyType.class);

    public EffigyCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.vpu.effigies"), guiHelper.createDrawableItemStack(new ItemStack(VPUBlocks.ZOMBIE_EFFIGY)), 180, 80);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, EffigyType type, IFocusGroup focuses) {
        builder.addInputSlot(34, 4).setStandardSlotBackground().addItemStacks(getCarvableLogs());
        builder.addInputSlot(72, 4).setStandardSlotBackground().addItemStack(new ItemStack(type.getCarvingItem()));
        builder.addOutputSlot(128, 4).setStandardSlotBackground().addItemStack(new ItemStack(VPUBlocks.EFFIGIES.get(type)));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, EffigyType type, IFocusGroup focuses) {
        builder.addRecipePlusSign(55, 6);
        builder.addRecipeArrow(96, 4);

        int y = 28;
        for (Component line : getLines(type)) {
            builder.addText(line, 176, 10).setPosition(2, y).setColor(0xFF404040);
            y += 10;
        }
    }

    private static List<ItemStack> getCarvableLogs() {
        List<ItemStack> logs = new ArrayList<>();
        BuiltInRegistries.BLOCK.getTagOrEmpty(VPUBlockTags.EFFIGY_CARVABLE).forEach(block -> logs.add(new ItemStack(block.value())));
        return logs;
    }

    private static List<Component> getLines(EffigyType type) {
        VanillaplusutilsConfig.Effigies config = Vanillaplusutils.config().effigies;
        List<Component> lines = new ArrayList<>();

        switch (type) {
            case ZOMBIE -> {
                lines.add(spawns(EntityType.ZOMBIE));
                lines.add(variant(EntityType.HUSK, config.huskChance, "jei.vpu.effigies.husk"));
            }
            case SKELETON -> {
                lines.add(spawns(EntityType.SKELETON));
                lines.add(variant(EntityType.STRAY, config.strayChance, "jei.vpu.effigies.stray"));
                lines.add(variant(EntityType.BOGGED, config.boggedChance, "jei.vpu.effigies.bogged"));
            }
            case CREEPER -> lines.add(spawns(EntityType.CREEPER));
            case SPIDER -> {
                lines.add(spawns(EntityType.SPIDER));
                lines.add(variant(EntityType.CAVE_SPIDER, config.caveSpiderChance, "jei.vpu.effigies.cave_spider"));
            }
        }

        lines.add(Component.translatable("jei.vpu.effigies.pole", config.maxEffigiesPerPole));
        lines.add(Component.translatable("jei.vpu.effigies.light"));
        return lines;
    }

    private static Component spawns(EntityType<?> mob) {
        return Component.translatable("jei.vpu.effigies.spawns", mob.getDescription());
    }

    private static Component variant(EntityType<?> mob, double chance, String key) {
        return Component.translatable(key, mob.getDescription(), Math.round(chance * 100));
    }
}