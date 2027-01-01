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

    @Comment("Going back to where you last died, by using ender pearls on a lit brazier")
    public DeathTripSettings deathTrip = new DeathTripSettings();

    @Comment("Extras for Cobblemon. Only does something when Cobblemon is installed")
    public CobblemonSettings cobblemon = new CobblemonSettings();

    public static class HealthBars {
        @Comment("Shows a health bar over mobs that were just hurt")
        public boolean enabled = true;

        @Comment("Shows bars for any damage, instead of only yours and your pets'")
        public boolean anyDamage = false;

        @Comment("How long a bar stays after the last hit, in seconds")
        public int seconds = 5;
    }

    public static class DeathTripSettings {
        @Synced
        @Comment("Lets players pay at a lit brazier to go back to where they last died")
        public boolean enabled = true;

        @Comment("Leaves a spirit with your items where you die. Needs death trips to be on. When off, items drop like in vanilla")
        public boolean spirits = true;

        @Comment("How much XP you lose when a spirit takes your items, in percent (0 - 100)")
        public int xpLossPercent = 50;

        @Synced
        @Comment("The item it costs")
        public String item = "minecraft:ender_pearl";

        @Comment("How many items each distance step costs. There are four steps, and another dimension is always the fourth")
        public int itemsPerStep = 1;

        @Comment("Deaths up to this far away cost one step, in blocks")
        public int shortDistance = 500;

        @Comment("Deaths up to this far away cost two steps, in blocks")
        public int mediumDistance = 1500;

        @Comment("Deaths up to this far away cost three steps, in blocks. Anything further costs four")
        public int longDistance = 3000;

        @Comment("Extra items for each death in a row")
        public int repeatDeathCost = 1;

        @Comment("Deaths closer together than this count as in a row, in minutes")
        public int repeatDeathMinutes = 20;

        @Comment("How long mobs ignore you after arriving, in seconds. Hitting something ends it early")
        public int safeSeconds = 10;

        @Synced
        @Comment("Lets players go back to the brazier afterwards, for free")
        public boolean tripHome = false;

        @Comment("How long players have to go home, in minutes")
        public int tripHomeMinutes = 5;
    }

    public static class CobblemonSettings {
        @Synced
        @Comment("Turns all the Cobblemon extras below on or off")
        public boolean allFeatures = false;

        @Comment("Shows regions and generations in the Pokedex, including on evolutions. Needs Cobblemon 1.8.2 or newer for the evolutions")
        public boolean pokedexGenerations = true;

        @Comment("Shows evolution trees once you've encountered a Pokemon, instead of once you've caught it. Needs Cobblemon 1.8.2 or newer")
        public boolean earlyEvolutionTrees = true;

        @Synced
        @Comment("Candles that stop Pokemon from spawning nearby while they're lit. Shinies still spawn. Needs a restart")
        public boolean repelCandle = true;

        @Synced
        @Comment("How far a repel candle reaches in each direction, in blocks. Height doesn't matter")
        public int repelRadius = 64;

        @Synced
        @Comment("A compass that points to the berry you name it after. Needs a restart")
        public boolean berryCompass = false;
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