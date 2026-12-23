package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig.SpawnerLevel;
import com.misterd.vpu.util.SpawnerUpgrade;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.List;

public class SpawnerCategory extends AbstractRecipeCategory<SpawnerRecipe> {

    public static final RecipeType<SpawnerRecipe> TYPE = RecipeType.create(Vanillaplusutils.MOD_ID, "spawners", SpawnerRecipe.class);

    public SpawnerCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.vpu.spawners"), guiHelper.createDrawableItemStack(new ItemStack(Items.SPAWNER)), 180, 80);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SpawnerRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(34, 4).setStandardSlotBackground().addItemStack(getInputSpawner(recipe));
        builder.addInputSlot(72, 4).setStandardSlotBackground().addItemStacks(getUsedItems(recipe));
        builder.addOutputSlot(128, 4).setStandardSlotBackground().addItemStack(getOutputSpawner(recipe));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, SpawnerRecipe recipe, IFocusGroup focuses) {
        builder.addRecipePlusSign(55, 6);
        builder.addRecipeArrow(96, 4);

        int y = 28;
        for (Component line : getLines(recipe)) {
            builder.addText(line, 176, 10).setPosition(2, y).setColor(0xFF404040);
            y += 10;
        }
    }

    private static ItemStack getInputSpawner(SpawnerRecipe recipe) {
        CompoundTag tag = new CompoundTag();
        if (recipe.getLevel() > 1) SpawnerUpgrade.setLevel(tag, recipe.getLevel() - 1);
        return createSpawner(tag);
    }

    private static ItemStack getOutputSpawner(SpawnerRecipe recipe) {
        CompoundTag tag = new CompoundTag();
        if (recipe.getLevel() > 0) SpawnerUpgrade.setLevel(tag, recipe.getLevel());
        if (recipe == SpawnerRecipe.REDSTONE_CONTROL) SpawnerUpgrade.addRedstoneControl(tag);
        return createSpawner(tag);
    }

    private static ItemStack createSpawner(CompoundTag tag) {
        ItemStack spawner = new ItemStack(Items.SPAWNER);
        if (!tag.isEmpty()) BlockItem.setBlockEntityData(spawner, BlockEntityType.MOB_SPAWNER, tag);
        return spawner;
    }

    private static List<ItemStack> getUsedItems(SpawnerRecipe recipe) {
        return switch (recipe) {
            case PICK_UP -> getSilkTouchPickaxes();
            case LEVEL_1, LEVEL_2, LEVEL_3 -> List.of(new ItemStack(Items.DRAGON_BREATH));
            case REDSTONE_CONTROL -> List.of(new ItemStack(Items.COMPARATOR));
        };
    }

    private static List<ItemStack> getSilkTouchPickaxes() {
        Holder<Enchantment> silkTouch = Minecraft.getInstance().level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        List<ItemStack> pickaxes = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.PICKAXES).forEach(item -> {
            ItemStack pickaxe = new ItemStack(item.value());
            if (!pickaxe.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState())) return;
            pickaxe.enchant(silkTouch, 1);
            pickaxes.add(pickaxe);
        });
        return pickaxes;
    }

    private static List<Component> getLines(SpawnerRecipe recipe) {
        return switch (recipe) {
            case PICK_UP -> List.of(
                    Component.translatable("jei.vpu.spawners.pick_up"),
                    Component.translatable("jei.vpu.spawners.keeps_upgrades"));
            case LEVEL_1, LEVEL_2, LEVEL_3 -> getLevelLines(SpawnerUpgrade.getStats(recipe.getLevel()));
            case REDSTONE_CONTROL -> List.of(
                    Component.translatable("jei.vpu.spawners.right_click"),
                    Component.translatable("jei.vpu.spawners.redstone_control"));
        };
    }

    private static List<Component> getLevelLines(SpawnerLevel stats) {
        return List.of(
                Component.translatable("jei.vpu.spawners.right_click"),
                Component.translatable("tooltip.vpu.spawner.delay", stats.getMinDelay(), stats.getMaxDelay()),
                Component.translatable("tooltip.vpu.spawner.mobs_per_spawn", stats.getMobsPerSpawn()),
                Component.translatable("tooltip.vpu.spawner.range", stats.getPlayerRange()),
                Component.translatable("tooltip.vpu.spawner.mob_limit", stats.getMobLimit()));
    }
}