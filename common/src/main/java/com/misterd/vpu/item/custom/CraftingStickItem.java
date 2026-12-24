package com.misterd.vpu.item.custom;

import com.misterd.vpu.gui.custom.CraftingStickMenu;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CraftingStickItem extends Item {

    private static final Component TITLE = Component.translatable("container.crafting");

    public CraftingStickItem(Properties properties) {
        super(properties);
    }

    public static boolean isCraftingStick(ItemStack stack) {
        return stack.getItem() instanceof CraftingStickItem;
    }

    public static boolean isCarriedBy(Player player) {
        return player.getInventory().contains(CraftingStickItem::isCraftingStick)
                || Balm.getModSupport().trinkets().isEquipped(player, CraftingStickItem::isCraftingStick);
    }

    public static void openMenu(ServerPlayer player) {
        ContainerLevelAccess access = ContainerLevelAccess.create(player.level(), player.blockPosition());
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, opener) -> new CraftingStickMenu(containerId, inventory, access), TITLE));
        player.awardStat(Stats.INTERACT_WITH_CRAFTING_TABLE);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) openMenu(serverPlayer);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}