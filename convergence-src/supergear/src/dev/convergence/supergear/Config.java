package dev.convergence.supergear;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** The server's rules for the armor, in config/supergear-server.toml. Clients get them from the server. */
final class Config {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue SET, FLIGHT, NIGHT_VISION, BUFFS;
    static final ModConfigSpec.DoubleValue CAP, TAKEN, REGEN;
    static final ModConfigSpec.IntValue SECOND_LIFE, BUFF_LEVEL;
    static final ModConfigSpec.ConfigValue<List<? extends String>> OFF_AT_FIRST, NEVER;

    static {
        var b = new ModConfigSpec.Builder().translation("supergear.configuration.setEffects");
        SET = b.comment("Whether the full set makes its wearer nearly unkillable. Off leaves what each piece does by itself.").define("setEffects", true);
        FLIGHT = b.translation("supergear.configuration.flight").comment("The chestplate lets its wearer fly as in creative mode.").define("flight", true);
        NIGHT_VISION = b.translation("supergear.configuration.nightVision").comment("The helmet gives night vision.").define("nightVision", true);
        CAP = b.translation("supergear.configuration.hitCap").comment("Full set: the most one hit can take, as a share of the wearer's full health. All hits of one second together take at most twice this.").defineInRange("hitCap", 0.04, 0.0, 1.0);
        TAKEN = b.translation("supergear.configuration.damageTaken").comment("Full set: how much of the damage left after armor gets through. Magic does half of that.").defineInRange("damageTaken", 0.2, 0.0, 1.0);
        REGEN = b.translation("supergear.configuration.regeneration").comment("Full set: health back each second, as a share of full health.").defineInRange("regeneration", 0.05, 0.0, 1.0);
        SECOND_LIFE = b.translation("supergear.configuration.secondLifeCooldown").comment("Full set: seconds until the armor can save its wearer from death again. -1 turns this off.").defineInRange("secondLifeCooldown", 120, -1, 86400);
        BUFFS = b.translation("supergear.configuration.buffs").comment("Full set: every good effect of every mod at once, shown as the one effect Convergence.").define("buffs", true);
        BUFF_LEVEL = b.translation("supergear.configuration.buffLevel").comment("The level of these effects. Speed, Jump Boost and Step Height stay at 1.").defineInRange("buffLevel", 2, 1, 10);
        OFF_AT_FIRST = b.translation("supergear.configuration.buffsOffAtFirst").comment("Effects that start switched off, because having them all the time gets in the way. Every player can switch them on.").defineListAllowEmpty("buffsOffAtFirst", List.of(
                "cataclysm:ghost_form", "tyzs_skills:reprieve",                                                       // no attacking, no using items
                "irons_spellbooks:heartstop",                                                                         // half of all damage comes back when it ends
                "irons_spellbooks:oakskin", "farmers_spell:seal_oil",                                                 // slower steps or attacks
                "minecraft:slow_falling", "irons_spellbooks:ascension", "upfall:weightless", "ars_nouveau:bounce",    // no clean landing
                "kaleidoscope_cookery:flatulence", "irons_spellbooks:burning_dash", "irons_spellbooks:volt_strike",   // throw the wearer about
                "irons_spellbooks:evasion", "irons_spellbooks:abyssal_shroud", "kaleidoscope_cookery:projectile_dodge", // teleport the wearer when hit
                "irons_spellbooks:thunderstorm",                                                                      // strikes animals and villagers too
                "kaleidoscope_cookery:instant_smelting",                                                              // logs only drop charcoal
                "minecraft:invisibility", "irons_spellbooks:true_invisibility",                                       // hide the wearer and the armor
                "irons_spellbooks:angel_wings", "irons_spellbooks:planar_sight"                                       // cover it with big wings and an outline; Glide does the same as the wings
        ), () -> "", o -> o instanceof String);
        NEVER = b.translation("supergear.configuration.buffsNever").comment("Effects the armor never gives. At first those that do nothing for its wearer.").defineListAllowEmpty("buffsNever", List.of(
                "immersiveengineering:incognito",                                                                     // ends at once unless its wearer crouches in a crate
                "irons_spellbooks:vex_timer", "irons_spellbooks:polar_bear_timer", "irons_spellbooks:summon_swords_timer",
                "irons_spellbooks:raise_dead_timer", "irons_spellbooks:summon_horse_timer"                            // only for summoned creatures
        ), () -> "", o -> o instanceof String);
        SPEC = b.build();
    }

    /** Item lists build tooltips before a world has loaded its config. */
    static <T> T get(ModConfigSpec.ConfigValue<T> v) { return SPEC.isLoaded() ? v.get() : v.getDefault(); }
}
