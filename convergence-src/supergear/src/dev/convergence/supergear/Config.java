package dev.convergence.supergear;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The server's rules for the armor, in config/supergear-server.toml. Clients get them from the server. */
final class Config {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue SET, FLIGHT, NIGHT_VISION;
    static final ModConfigSpec.DoubleValue CAP, TAKEN, REGEN;
    static final ModConfigSpec.IntValue SECOND_LIFE;

    static {
        var b = new ModConfigSpec.Builder().translation("supergear.configuration.setEffects");
        SET = b.comment("Whether the full set makes its wearer nearly unkillable. Off leaves what each piece does by itself.").define("setEffects", true);
        FLIGHT = b.translation("supergear.configuration.flight").comment("The chestplate lets its wearer fly as in creative mode.").define("flight", true);
        NIGHT_VISION = b.translation("supergear.configuration.nightVision").comment("The helmet gives night vision.").define("nightVision", true);
        CAP = b.translation("supergear.configuration.hitCap").comment("Full set: the most one hit can take, as a share of the wearer's full health. All hits of one second together take at most twice this.").defineInRange("hitCap", 0.04, 0.0, 1.0);
        TAKEN = b.translation("supergear.configuration.damageTaken").comment("Full set: how much of the damage left after armor gets through. Magic does half of that.").defineInRange("damageTaken", 0.2, 0.0, 1.0);
        REGEN = b.translation("supergear.configuration.regeneration").comment("Full set: health back each second, as a share of full health.").defineInRange("regeneration", 0.05, 0.0, 1.0);
        SECOND_LIFE = b.translation("supergear.configuration.secondLifeCooldown").comment("Full set: seconds until the armor can save its wearer from death again. -1 turns this off.").defineInRange("secondLifeCooldown", 120, -1, 86400);
        SPEC = b.build();
    }

    /** Item lists build tooltips before a world has loaded its config. */
    static <T> T get(ModConfigSpec.ConfigValue<T> v) { return SPEC.isLoaded() ? v.get() : v.getDefault(); }
}
