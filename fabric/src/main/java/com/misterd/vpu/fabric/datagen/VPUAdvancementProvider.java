package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.advancement.VPUAdvancements;
import com.misterd.vpu.item.VPUItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.*;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class VPUAdvancementProvider extends FabricAdvancementProvider {

    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("block/deepslate_bricks");

    public VPUAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> output) {
        AdvancementHolder root = save(output, VPUAdvancements.ROOT, Advancement.Builder.advancement()
                .rootDisplay(VPUItems.BUILDERS_TROWEL.asItem(), title(VPUAdvancements.ROOT), description(VPUAdvancements.ROOT),
                        BACKGROUND, AdvancementType.TASK, false, false, false)
                .addCriterion(VPUAdvancements.CRITERION, PlayerTrigger.TriggerInstance.tick()));

        task(output, root, VPUAdvancements.NAME_TAG, Items.NAME_TAG);
        task(output, root, VPUAdvancements.REROLL_TRADES, Items.EMERALD);
        task(output, root, VPUAdvancements.ANVIL_REPAIR, Items.ANVIL);

        AdvancementHolder trowelRow = task(output, root, VPUAdvancements.TROWEL_ROW, VPUItems.BUILDERS_TROWEL.asItem());
        task(output, trowelRow, VPUAdvancements.TROWEL_LOCK, Items.IRON_BARS);

        AdvancementHolder reroll = task(output, root, VPUAdvancements.REROLL_ENCHANTMENTS, Items.ENCHANTING_TABLE);
        task(output, reroll, VPUAdvancements.EXTRACT_ENCHANTMENT, Items.GRINDSTONE);

        save(output, root, VPUAdvancements.SPAWNER_PICKUP, Items.DIAMOND_PICKAXE, AdvancementType.GOAL,
                InventoryChangeTrigger.TriggerInstance.hasItems(Items.SPAWNER));
    }

    private static AdvancementHolder task(Consumer<AdvancementHolder> output, AdvancementHolder parent, String name, ItemLike icon) {
        return save(output, parent, name, icon, AdvancementType.TASK, awardedByCode());
    }

    private static AdvancementHolder save(Consumer<AdvancementHolder> output, AdvancementHolder parent, String name, ItemLike icon, AdvancementType type, Criterion<?> criterion) {
        return save(output, name, Advancement.Builder.advancement()
                .parent(parent)
                .display(icon.asItem(), title(name), description(name), type, true, true, false)
                .addCriterion(VPUAdvancements.CRITERION, criterion));
    }

    private static AdvancementHolder save(Consumer<AdvancementHolder> output, String name, Advancement.Builder builder) {
        AdvancementHolder advancement = builder.build(Vanillaplusutils.id(name));
        output.accept(advancement);
        return advancement;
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
}