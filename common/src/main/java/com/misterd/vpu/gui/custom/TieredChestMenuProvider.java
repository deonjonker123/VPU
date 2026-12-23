package com.misterd.vpu.gui.custom;

import com.misterd.vpu.util.ChestTier;
import net.blay09.mods.balm.api.menu.BalmMenuProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record TieredChestMenuProvider(List<? extends RandomizableContainerBlockEntity> chests) implements BalmMenuProvider<Integer> {

    private Container getContainer() {
        if (chests.size() == 1) return chests.getFirst();
        return new CompoundContainer(chests.getFirst(), chests.getLast());
    }

    @Override
    public Component getDisplayName() {
        for (RandomizableContainerBlockEntity chest : chests) {
            if (chest.hasCustomName()) return chest.getDisplayName();
        }
        Component name = chests.getFirst().getDisplayName();
        return chests.size() == 1 ? name : Component.translatable("container.vpu.large_chest", name);
    }

    @Override
    @Nullable
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        for (RandomizableContainerBlockEntity chest : chests) {
            if (!chest.canOpen(player)) return null;
        }
        chests.forEach(chest -> chest.unpackLootTable(player));
        return new TieredChestMenu(containerId, inventory, getContainer());
    }

    @Override
    public Integer getScreenOpeningData(ServerPlayer player) {
        return getContainer().getContainerSize() / ChestTier.COLUMNS;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Integer> getScreenStreamCodec() {
        return ByteBufCodecs.VAR_INT.cast();
    }
}