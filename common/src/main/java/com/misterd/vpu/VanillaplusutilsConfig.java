package com.misterd.vpu;

import com.misterd.vpu.client.HealthBars;
import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;
import net.blay09.mods.balm.api.config.reflection.Synced;
import net.minecraft.util.Mth;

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

    @Comment("Chance per level of Reaping to drop the killed mob's spawn egg, in percent (0 - 100)")
    public int reapingPercentPerLevel = 1;

    public Effigies effigies = new Effigies();

    @Comment("Health bars over mobs that were just hurt. Always off when Neat is installed")
    public HealthBars healthBars = new HealthBars();

    @Comment("Going back to where you last died, by using ender pearls on a lit brazier")
    public DeathTripSettings deathTrip = new DeathTripSettings();

    @Comment("Spawners upgraded once with Dragon's Breath")
    public SpawnerLevel1 spawnerLevel1 = new SpawnerLevel1();

    @Comment("Spawners upgraded twice with Dragon's Breath")
    public SpawnerLevel2 spawnerLevel2 = new SpawnerLevel2();

    @Comment("Spawners upgraded three times with Dragon's Breath")
    public SpawnerLevel3 spawnerLevel3 = new SpawnerLevel3();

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

    public static class Features {
        @Synced
        @Comment("Iron, emerald, diamond and netherite chests and barrels, and the chest upgrades")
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
        @Comment("Carving effigies and the mobs they spawn")
        public boolean effigies = true;

        @Synced
        @Comment("Picking up and upgrading spawners, and the Reaping enchantment")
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
        @Comment("Redstone cogs, which pass a signal on to every other side")
        public boolean redstoneCog = true;

        @Synced
        @Comment("Redstone clocks, which pulse on a timer")
        public boolean redstoneClock = true;

        @Synced
        @Comment("XP banks, which store your XP")
        public boolean xpBank = true;
    }

    public static class Effigies {
        @Comment("Width, height and depth of the spawn area around the pole's base, in blocks")
        public int spawnAreaSize = 9;

        @Comment("Radius in which existing mobs count towards the cap, in blocks")
        public int mobCapRadius = 32;

        @Comment("How many of its mobs an effigy allows within the cap radius")
        public int mobCap = 12;

        @Synced
        @Comment("How many effigies work on one pole")
        public int maxEffigiesPerPole = 4;

        @Comment("Minimum distance between two poles, in blocks. Poles closer than this stop working")
        public int minPoleDistance = 3;

        @Comment("How close a player has to be for the pole to work, in blocks")
        public int playerRange = 32;

        @Comment("Ticks between spawn attempts")
        public int ticksBetweenSpawns = 60;

        @Synced
        @Comment("Chance for a zombie effigy to spawn a husk in deserts and badlands, in percent (0 - 100)")
        public int huskPercent = 30;

        @Synced
        @Comment("Chance for a skeleton effigy to spawn a stray in snowy biomes, in percent (0 - 100)")
        public int strayPercent = 30;

        @Synced
        @Comment("Chance for a skeleton effigy to spawn a bogged in swamps, in percent (0 - 100)")
        public int boggedPercent = 30;

        @Synced
        @Comment("Chance for a spider effigy to spawn a cave spider in any biome, in percent (0 - 100)")
        public int caveSpiderPercent = 5;
    }

    public abstract static class SpawnerLevel {
        private static final int MAX_DELAY_SECONDS = 1600;

        @Synced
        @Comment("Shortest time between spawns, in seconds")
        public int minDelay;

        @Synced
        @Comment("Longest time between spawns, in seconds")
        public int maxDelay;

        @Synced
        @Comment("How close a player has to be for the spawner to work, in blocks")
        public int playerRange;

        @Synced
        @Comment("The spawner stops when this many of its mobs are nearby")
        public int mobLimit;

        @Synced
        @Comment("How many mobs it tries to spawn at a time. Vanilla is 4")
        public int mobsPerSpawn;

        protected SpawnerLevel(int minDelay, int maxDelay, int playerRange, int mobLimit, int mobsPerSpawn) {
            this.minDelay = minDelay;
            this.maxDelay = maxDelay;
            this.playerRange = playerRange;
            this.mobLimit = mobLimit;
            this.mobsPerSpawn = mobsPerSpawn;
        }

        public int getMinDelay() {
            return Mth.clamp(minDelay, 1, MAX_DELAY_SECONDS);
        }

        public int getMaxDelay() {
            return Mth.clamp(maxDelay, getMinDelay(), MAX_DELAY_SECONDS);
        }

        public int getPlayerRange() {
            return Math.max(playerRange, 1);
        }

        public int getMobLimit() {
            return Math.max(mobLimit, 1);
        }

        public int getMobsPerSpawn() {
            return Math.max(mobsPerSpawn, 1);
        }
    }

    public static class SpawnerLevel1 extends SpawnerLevel {
        public SpawnerLevel1() {
            super(8, 30, 20, 8, 4);
        }
    }

    public static class SpawnerLevel2 extends SpawnerLevel {
        public SpawnerLevel2() {
            super(5, 20, 24, 12, 6);
        }
    }

    public static class SpawnerLevel3 extends SpawnerLevel {
        public SpawnerLevel3() {
            super(4, 10, 32, 16, 8);
        }
    }
}