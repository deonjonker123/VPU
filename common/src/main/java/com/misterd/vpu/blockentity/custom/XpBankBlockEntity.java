package com.misterd.vpu.blockentity.custom;

import com.misterd.vpu.blockentity.VPUBlockEntities;
import com.misterd.vpu.item.VPUDataComponents;
import com.misterd.vpu.util.Experience;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class XpBankBlockEntity extends BlockEntity {

    private static final String EXPERIENCE_KEY = "Experience";

    private int experience;
    private Component label = Component.empty();

    public XpBankBlockEntity(BlockPos pos, BlockState state) {
        super(VPUBlockEntities.XP_BANK_BE.get(), pos, state);
    }

    public int getExperience() {
        return experience;
    }

    public Component getLabel() {
        return label;
    }

    public boolean depositAll(Player player) {
        int amount = Experience.getTotal(player);
        if (amount <= 0 || amount > Integer.MAX_VALUE - experience) return false;

        player.giveExperienceLevels(-(player.experienceLevel + 1));
        updateExperience(experience + amount);
        return true;
    }

    public boolean withdrawLevel(Player player) {
        if (experience <= 0) return false;

        int needed = Math.max(1, player.getXpNeededForNextLevel() - Experience.getProgress(player));
        if (experience >= needed) {
            player.experienceProgress = 0.0F;
            player.giveExperienceLevels(1);
            updateExperience(experience - needed);
        } else {
            player.giveExperiencePoints(experience);
            updateExperience(0);
        }
        return true;
    }

    private void updateExperience(int amount) {
        setExperience(amount);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    private void setExperience(int amount) {
        experience = Math.max(0, amount);
        label = Experience.getLabel(experience);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(EXPERIENCE_KEY, experience);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        setExperience(tag.getInt(EXPERIENCE_KEY));
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        setExperience(input.getOrDefault(VPUDataComponents.STORED_XP.value(), 0));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (experience > 0) components.set(VPUDataComponents.STORED_XP.value(), experience);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove(EXPERIENCE_KEY);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}