package dev.convergence.combine;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The server's rules, in config/combine-server.toml. Clients get them from the server. */
final class Config {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.DoubleValue WEAPON, EFFECT, COOLDOWN, LEECH;
    static final ModConfigSpec.IntValue TARGETS, PHOENIX;
    static final ModConfigSpec.BooleanValue ABILITIES, PLAYERS, TELEPORT;

    static {
        var b = new ModConfigSpec.Builder();
        WEAPON = b.comment("Damage of the combined weapons themselves, times this.").defineInRange("weaponDamage", 1.0, 0.1, 10.0);
        EFFECT = b.comment("Damage of everything they send out: waves, blades, lightning, bolts, abilities.").defineInRange("effectDamage", 1.0, 0.0, 10.0);
        COOLDOWN = b.comment("Waiting time of abilities, times this.").defineInRange("abilityCooldown", 1.0, 0.1, 20.0);
        LEECH = b.comment("Health that weapons drain, times this.").defineInRange("lifeSteal", 1.0, 0.0, 5.0);
        TARGETS = b.comment("The most foes one burst or shock wave can hurt.").defineInRange("maxTargets", 16, 1, 200);
        PHOENIX = b.comment("Seconds until the Phoenix Heart can save its wearer again.").defineInRange("phoenixCooldown", 600, 1, 86400);
        ABILITIES = b.comment("Abilities on right click.").define("abilities", true);
        PLAYERS = b.comment("Whether waves, blades and abilities may hurt other players. The server's PvP rule and teams always count too.").define("hurtPlayers", true);
        TELEPORT = b.comment("Whether weapons may move their holder through the air (Rift Step, Eclipse).").define("teleport", true);
        SPEC = b.build();
    }

    static <T> T get(ModConfigSpec.ConfigValue<T> v) { return SPEC.isLoaded() ? v.get() : v.getDefault(); }
}
