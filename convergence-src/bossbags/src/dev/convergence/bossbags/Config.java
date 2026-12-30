package dev.convergence.bossbags;

import net.neoforged.neoforge.common.ModConfigSpec;

final class Config {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ENABLED, KEEP_CREDIT;
    static final ModConfigSpec.IntValue NEAR, GROUND_SECONDS, FORGET_SECONDS;

    static {
        var b = new ModConfigSpec.Builder();
        ENABLED = b.comment("Off: bosses drop their loot as their mods do. Bags that exist already can still be opened.").define("enabled", true);
        KEEP_CREDIT = b.comment("If a boss that players fought dies by lava, a fall or a machine, the player who hurt it most gets the credit for the kill.").define("keep_credit", true);
        NEAR = b.comment("A bag lies where the boss fell for a player this near, in blocks. Others get it straight into their inventory.").defineInRange("near", 64, 0, 512);
        GROUND_SECONDS = b.comment("A bag nobody has picked up for so long goes to its owner by itself.").defineInRange("ground_seconds", 300, 5, 86400);
        FORGET_SECONDS = b.comment("A boss that is unhurt again and that nobody has hit for so long forgets who fought it.").defineInRange("forget_seconds", 300, 5, 86400);
        SPEC = b.build();
    }

    private Config() {}
}
