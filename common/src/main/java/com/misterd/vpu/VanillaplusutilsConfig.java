package com.misterd.vpu;

import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;
import net.blay09.mods.balm.api.config.reflection.Synced;

@Config(Vanillaplusutils.MOD_ID)
public class VanillaplusutilsConfig {

    @Synced
    @Comment("Lets players jump over fences, walls and fence gates")
    public boolean fenceAndWallJumping = true;

    @Comment("Chance per level of Reaping to drop the killed mob's spawn egg (0.0 - 1.0)")
    public double reapingChancePerLevel = 0.05;

    public Effigies effigies = new Effigies();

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
        @Comment("Chance for a zombie effigy to spawn a husk in deserts and badlands (0.0 - 1.0)")
        public double huskChance = 0.3;

        @Synced
        @Comment("Chance for a skeleton effigy to spawn a stray in snowy biomes (0.0 - 1.0)")
        public double strayChance = 0.3;

        @Synced
        @Comment("Chance for a skeleton effigy to spawn a bogged in swamps (0.0 - 1.0)")
        public double boggedChance = 0.3;

        @Synced
        @Comment("Chance for a spider effigy to spawn a cave spider in any biome (0.0 - 1.0)")
        public double caveSpiderChance = 0.05;
    }
}