package com.misterd.vpu;

import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;
import net.blay09.mods.balm.api.config.reflection.Synced;

@Config(Vanillaplusutils.MOD_ID)
public class VanillaplusutilsConfig {

    @Comment("Turns whole parts of the mod on or off. Needs a restart")
    public Features features = new Features();

    @Synced
    @Comment("Lets players jump over fences, walls and fence gates")
    public boolean fenceAndWallJumping = true;

    @Synced
    @Comment("How much faster players climb up and down ladders, in percent. 0 is vanilla speed")
    public int ladderSpeedPercent = 100;

    @Comment("Mowing an area with a hoe costs 1 durability per swing. When off, it's free")
    public boolean mowingDurability = false;

    @Comment("Health bars over mobs that were just hurt. Always off when Neat is installed")
    public HealthBars healthBars = new HealthBars();

    public static class HealthBars {
        @Comment("Shows a health bar over mobs that were just hurt")
        public boolean enabled = true;

        @Comment("Shows bars for any damage, instead of only yours and your pets'")
        public boolean anyDamage = false;

        @Comment("How long a bar stays after the last hit, in seconds")
        public int seconds = 5;
    }

    public static class Features {
        @Synced
        @Comment("Reinforced chests, barrels and shulker boxes, and the upgrade")
        public boolean chestsAndBarrels = true;

        @Synced
        @Comment("Filtered and fast hoppers")
        public boolean hoppers = true;

        @Synced
        @Comment("Emerald tools, armor, horse armor, nautilus armor and spear")
        public boolean emeraldGear = true;

        @Synced
        @Comment("Paxels. The emerald paxel also needs emerald gear")
        public boolean paxels = true;

        @Synced
        @Comment("Obsidian boat and obsidian chest boat")
        public boolean obsidianBoats = true;

        @Synced
        @Comment("An elytra slot, so you can fly with a chestplate on. Needs Trinkets or Curios. Always off when another elytra slot mod is installed")
        public boolean elytraSlot = true;

        @Synced
        @Comment("Picking up spawners with Silk Touch")
        public boolean spawners = true;

        @Synced
        @Comment("Rerolls and catalysts in the enchanting table, pulling enchantments off in the grindstone, and the anvil changes")
        public boolean enchanting = true;

        @Synced
        @Comment("Hanging carpets on walls")
        public boolean wallCarpets = true;

        @Synced
        @Comment("Placing torches from the inventory by right-clicking with a pickaxe or paxel")
        public boolean pickaxeTorches = true;

        @Synced
        @Comment("Climbable ropes")
        public boolean ropes = true;

        @Synced
        @Comment("Iron and copper braziers")
        public boolean braziers = true;

        @Synced
        @Comment("Chopping down whole trees with an axe or paxel")
        public boolean treeFelling = true;

        @Synced
        @Comment("Clearing wild grass or flowers in an area with a hoe")
        public boolean mowing = true;

        @Synced
        @Comment("Redstone cogs, which pass a signal on to every other side")
        public boolean redstoneCog = true;

        @Synced
        @Comment("Redstone clocks, which pulse on a timer")
        public boolean redstoneClock = true;

        @Synced
        @Comment("XP banks, which store your XP")
        public boolean xpBank = true;

        @Synced
        @Comment("Stops spiders from climbing while they're in water or hanging over it")
        public boolean washedOutSpiders = true;
    }
}