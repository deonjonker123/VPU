package com.misterd.vpu.enchantment;

import com.misterd.vpu.advancement.VPUAdvancements;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LevelEvent;

public class ExtractionResultSlot extends Slot {

    private final Slot original;
    private final Container inputs;
    private final ContainerLevelAccess access;
    private final ExtractionMenu menu;

    public ExtractionResultSlot(Slot original, Container inputs, ContainerLevelAccess access, ExtractionMenu menu) {
        super(original.container, original.getContainerSlot(), original.x, original.y, original.getSection());
        this.original = original;
        this.inputs = inputs;
        this.access = access;
        this.menu = menu;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return original.mayPlace(stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        Extraction extraction = menu.vpu$getExtraction();
        return extraction == null ? original.mayPickup(player) : extraction.canAfford(player);
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        Extraction extraction = menu.vpu$getExtraction();
        if (extraction == null) {
            original.onTake(player, stack);
            return;
        }

        if (!player.hasInfiniteMaterials()) player.giveExperienceLevels(-extraction.getCost());

        ItemStack remainingItem = extraction.removeFrom(inputs.getItem(extraction.itemSlot()));
        ItemStack remainingBooks = inputs.getItem(extraction.bookSlot()).copy();
        remainingBooks.shrink(1);
        inputs.setItem(extraction.bookSlot(), remainingBooks);
        inputs.setItem(extraction.itemSlot(), remainingItem);

        access.execute((level, pos) -> level.levelEvent(LevelEvent.SOUND_GRINDSTONE_USED, pos, 0));
        VPUAdvancements.award(player, VPUAdvancements.EXTRACT_ENCHANTMENT);
    }
}