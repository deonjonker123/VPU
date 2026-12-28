package com.misterd.vpu.compat.jei;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.VanillaplusutilsConfig;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.block.custom.EffigyBlock;
import com.misterd.vpu.tag.VPUBlockTags;
import com.misterd.vpu.util.EffigyType;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EffigyCategory extends AbstractRecipeCategory<EffigyType> {

    public static final RecipeType<EffigyType> TYPE = RecipeType.create(Vanillaplusutils.MOD_ID, "effigies", EffigyType.class);

    private static final int TEXT_COLOR = 0xFF404040;
    private static final long SWAP_MILLIS = 2000L;
    private static final long TURN_MILLIS = 6000L;

    private static final int MOB_X = 66;
    private static final int MOB_FEET_Y = 66;
    private static final int MOB_HALF_WIDTH = 30;
    private static final int MOB_TOP_Y = 26;
    private static final float MOB_HEIGHT = 36.0F;
    private static final float MOB_WIDTH = 34.0F;
    private static final int NAME_Y = 70;

    private static final int POLE_X = 162;
    private static final int POLE_HALF_WIDTH = 12;
    private static final float POLE_BOTTOM_Y = 76.0F;
    private static final float POLE_HEIGHT = 70.0F;
    private static final float MAX_BLOCK_SIZE = 13.0F;
    private static final int MAX_SHOWN_EFFIGIES = 8;

    private final Map<EntityType<?>, LivingEntity> mobs = new HashMap<>();

    public EffigyCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.vpu.effigies"), guiHelper.createDrawableItemStack(new ItemStack(VPUBlocks.ZOMBIE_EFFIGY)), 180, 80);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, EffigyType type, IFocusGroup focuses) {
        builder.addInputSlot(10, 4).setStandardSlotBackground().addItemStacks(getCarvableLogs());
        builder.addInputSlot(48, 4).setStandardSlotBackground().addItemStack(new ItemStack(type.getCarvingItem()));
        builder.addOutputSlot(104, 4).setStandardSlotBackground().addItemStack(new ItemStack(VPUBlocks.EFFIGIES.get(type)));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, EffigyType type, IFocusGroup focuses) {
        builder.addRecipePlusSign(31, 6);
        builder.addRecipeArrow(72, 4);
    }

    @Override
    public void draw(EffigyType type, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        Spawn spawn = getShownSpawn(type);
        drawMob(graphics, spawn.mob());
        drawName(graphics, spawn);
        drawPole(graphics, type);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, EffigyType type, IRecipeSlotsView slots, double mouseX, double mouseY) {
        if (Math.abs(mouseX - POLE_X) <= POLE_HALF_WIDTH) {
            tooltip.add(Component.translatable("jei.vpu.effigies.pole", Vanillaplusutils.config().effigies.maxEffigiesPerPole));
            tooltip.add(Component.translatable("jei.vpu.effigies.light"));
        } else if (Math.abs(mouseX - MOB_X) <= MOB_HALF_WIDTH && mouseY >= MOB_TOP_Y) {
            Spawn spawn = getShownSpawn(type);
            tooltip.add(spawn.mob().getDescription());
            if (spawn.biomes() != null) tooltip.add(Component.translatable(spawn.biomes()).withStyle(ChatFormatting.GRAY));
        }
    }

    private void drawMob(GuiGraphics graphics, EntityType<?> type) {
        LivingEntity mob = getMob(type);
        if (mob == null) return;

        float scale = Math.min(MOB_HEIGHT / mob.getBbHeight(), MOB_WIDTH / mob.getBbWidth());
        float turn = (Util.getMillis() % TURN_MILLIS) * Mth.TWO_PI / TURN_MILLIS;
        Quaternionf rotation = new Quaternionf().rotateZ(Mth.PI).rotateX(-0.25F).rotateY(turn);
        InventoryScreen.renderEntityInInventory(graphics, MOB_X, MOB_FEET_Y, scale, new Vector3f(), rotation, null, mob);
    }

    @Nullable
    private LivingEntity getMob(EntityType<?> type) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return null;

        LivingEntity mob = mobs.get(type);
        if (mob == null || mob.level() != level) {
            mob = type.create(level) instanceof LivingEntity created ? created : null;
            mobs.put(type, mob);
        }
        return mob;
    }

    private static void drawName(GuiGraphics graphics, Spawn spawn) {
        Component name = spawn.biomes() == null
                ? spawn.mob().getDescription()
                : Component.translatable("jei.vpu.effigies.chance", spawn.mob().getDescription(), spawn.percent());
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, name, MOB_X - font.width(name) / 2, NAME_Y, TEXT_COLOR, false);
    }

    private static void drawPole(GuiGraphics graphics, EffigyType type) {
        int effigies = Mth.clamp(Vanillaplusutils.config().effigies.maxEffigiesPerPole, 1, MAX_SHOWN_EFFIGIES);
        float size = Math.min(MAX_BLOCK_SIZE, POLE_HEIGHT / ((effigies + 1) * 0.866F + 0.9F));
        BlockState effigy = VPUBlocks.EFFIGIES.get(type).asBlock().defaultBlockState();

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(POLE_X, POLE_BOTTOM_Y - size * 0.354F, 100.0F);
        pose.scale(size, -size, size);
        pose.mulPose(new Quaternionf().rotationXYZ(30.0F * Mth.DEG_TO_RAD, 225.0F * Mth.DEG_TO_RAD, 0.0F));
        drawBlock(graphics, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 0);
        for (int i = 1; i <= effigies; i++) {
            drawBlock(graphics, effigy.setValue(EffigyBlock.TOP, i == effigies), i);
        }
        graphics.flush();
        pose.popPose();
    }

    private static void drawBlock(GuiGraphics graphics, BlockState state, int height) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(-0.5F, height, -0.5F);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static List<ItemStack> getCarvableLogs() {
        List<ItemStack> logs = new ArrayList<>();
        BuiltInRegistries.BLOCK.getTagOrEmpty(VPUBlockTags.EFFIGY_CARVABLE).forEach(block -> logs.add(new ItemStack(block.value())));
        return logs;
    }

    private static Spawn getShownSpawn(EffigyType type) {
        List<Spawn> spawns = getSpawns(type);
        return spawns.get((int) (Util.getMillis() / SWAP_MILLIS % spawns.size()));
    }

    private static List<Spawn> getSpawns(EffigyType type) {
        VanillaplusutilsConfig.Effigies config = Vanillaplusutils.config().effigies;
        List<Spawn> spawns = new ArrayList<>();

        switch (type) {
            case ZOMBIE -> {
                spawns.add(new Spawn(EntityType.ZOMBIE, 100, null));
                addVariant(spawns, EntityType.HUSK, config.huskPercent, "jei.vpu.effigies.husk");
            }
            case SKELETON -> {
                spawns.add(new Spawn(EntityType.SKELETON, 100, null));
                addVariant(spawns, EntityType.STRAY, config.strayPercent, "jei.vpu.effigies.stray");
                addVariant(spawns, EntityType.BOGGED, config.boggedPercent, "jei.vpu.effigies.bogged");
            }
            case CREEPER -> spawns.add(new Spawn(EntityType.CREEPER, 100, null));
            case SPIDER -> spawns.add(new Spawn(EntityType.SPIDER, 100, null));
        }
        return spawns;
    }

    private static void addVariant(List<Spawn> spawns, EntityType<?> mob, int percent, String biomes) {
        if (percent > 0) spawns.add(new Spawn(mob, percent, biomes));
    }

    private record Spawn(EntityType<?> mob, int percent, @Nullable String biomes) {}
}