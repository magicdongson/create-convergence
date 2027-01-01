package dev.convergence.worldtiers;

import net.neoforged.neoforge.common.ModConfigSpec;

final class Config {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue DEEDS, GATE, LIGHT, GUESTS, TITLE, ELITES, TRIAL, DOORS;
    static final ModConfigSpec.IntValue WITNESS, MOUNDS;
    static final ModConfigSpec.DoubleValue ELITE_CHANCE;

    static {
        var b = new ModConfigSpec.Builder();
        DEEDS = b.comment("Beating the foes of the next tier raises the world's tier. Off: only an operator can, with /worldtiers set.").define("deeds", true);
        WITNESS = b.comment("A foe that no player killed directly still counts if a player is within this many blocks, for example when a summoned creature strikes last. 0: never.").defineInRange("witness_distance", 64, 0, 256);
        GATE = b.comment("Hold the mobs of later tiers back. Off: mobs spawn as their own mods want, and the light rule is off too. Mobs whose mod has no such rule still follow ours.").define("hold_back_mobs", true);
        LIGHT = b.comment("The listed mobs need block light 0 to spawn in the wild, as vanilla monsters do. Lairs and spawners are not affected.").define("light_rule", true);
        GUESTS = b.comment("Higher tiers bring more mobs to some places.").define("new_mobs", true);
        TITLE = b.comment("Show the new tier in large letters and play a sound. The chat line always comes.").define("title", true);
        ELITES = b.comment("Now and then a mob is an elite, with a name, a sign and moves of its own. Off: no new ones come.").define("elites", true);
        TRIAL = b.comment("Also those elites that are still on trial. /worldtiers elite calls them in any case.").define("trial_elites", false);
        ELITE_CHANCE = b.comment("Multiplies the chance of every elite. The limits (light, beds, distance, ten minutes) stay.").defineInRange("elite_chance", 1.0, 0.0, 100.0);
        DOORS = b.comment("Undead Revamped gives 13 kinds of its mobs the wish to break doors, on every difficulty. Off: none of them does. Takes effect when a mob is loaded.").define("undead_break_doors", false);
        MOUNDS = b.comment("Cloggers hide in the ground and used to come only with new land. One digs itself in on land that is already there about once in this many minutes of play, near a player in the Overworld. 0: never.").defineInRange("clogger_minutes", 60, 0, 100000);
        SPEC = b.build();
    }

    private Config() {}
}
