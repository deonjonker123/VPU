package com.misterd.vpu.gui.custom;

import com.misterd.vpu.item.custom.CraftingStickItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;

public class CraftingStickMenu extends CraftingMenu {

    public CraftingStickMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(containerId, inventory, access);
    }

    @Override
    public boolean stillValid(Player player) {
        return CraftingStickItem.isCraftingStick(getCarried()) || CraftingStickItem.isCarriedBy(player);
    }
}