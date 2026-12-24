package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.block.VPUBlocks;
import com.misterd.vpu.item.VPUItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class VPUAdvancementProvider extends FabricAdvancementProvider {

    private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace("textures/block/deepslate_bricks.png");

    public VPUAdvancementProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> output) {
        AdvancementHolder root = Advancement.Builder.advancement()
                .display(VPUItems.BUILDERS_TROWEL.asItem(), title(VPUAdvancements.ROOT), description(VPUAdvancements.ROOT),
                        BACKGROUND, AdvancementType.TASK, false, false, false)
                .addCriterion(VPUAdvancements.CRITERION, PlayerTrigger.TriggerInstance.tick())
                .save(output, id(VPUAdvancements.ROOT));

        task(output, root, VPUAdvancements.NAME_TAG, Items.NAME_TAG);
        task(output, root, VPUAdvancements.CHEST_UPGRADE, VPUItems.IRON_CHEST_UPGRADE.asItem());
        task(output, root, VPUAdvancements.REROLL_TRADES, Items.EMERALD);
        task(output, root, VPUAdvancements.ANVIL_REPAIR, Items.ANVIL);

        AdvancementHolder trowelRow = task(output, root, VPUAdvancements.TROWEL_ROW, VPUItems.BUILDERS_TROWEL.asItem());
        task(output, trowelRow, VPUAdvancements.TROWEL_LOCK, Items.IRON_BARS);

        AdvancementHolder effigy = task(output, root, VPUAdvancements.EFFIGY, VPUBlocks.ZOMBIE_EFFIGY);
        task(output, effigy, VPUAdvancements.REAPING, Items.ZOMBIE_SPAWN_EGG);

        AdvancementHolder reroll = task(output, root, VPUAdvancements.REROLL_ENCHANTMENTS, Items.ENCHANTING_TABLE);
        task(output, reroll, VPUAdvancements.CATALYST, Items.DIAMOND);
        task(output, reroll, VPUAdvancements.EXTRACT_ENCHANTMENT, Items.GRINDSTONE);

        AdvancementHolder pickup = save(output, root, VPUAdvancements.SPAWNER_PICKUP, Items.DIAMOND_PICKAXE, AdvancementType.GOAL,
                InventoryChangeTrigger.TriggerInstance.hasItems(Items.SPAWNER));
        AdvancementHolder upgrade = task(output, pickup, VPUAdvancements.SPAWNER_UPGRADE, Items.DRAGON_BREATH);
        save(output, upgrade, VPUAdvancements.SPAWNER_MAX, Items.SPAWNER, AdvancementType.CHALLENGE, awardedByCode());
        task(output, pickup, VPUAdvancements.SPAWNER_REDSTONE, Items.COMPARATOR);
    }

    private static AdvancementHolder task(Consumer<AdvancementHolder> output, AdvancementHolder parent, String name, ItemLike icon) {
        return save(output, parent, name, icon, AdvancementType.TASK, awardedByCode());
    }

    private static AdvancementHolder save(Consumer<AdvancementHolder> output, AdvancementHolder parent, String name, ItemLike icon, AdvancementType type, Criterion<?> criterion) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, title(name), description(name), null, type, true, true, false)
                .addCriterion(VPUAdvancements.CRITERION, criterion)
                .save(output, id(name));
    }

    private static Criterion<?> awardedByCode() {
        return CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance());
    }

    private static Component title(String name) {
        return Component.translatable("advancements.vpu." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements.vpu." + name + ".description");
    }

    private static String id(String name) {
        return Vanillaplusutils.id(name).toString();
    }
}