package dev.convergence.worldrules;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The settings: how fast the Mana Siphon fills from players, and {@link MobFire}'s. */
public final class Siphon {
    static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue MANA, YIELD;

    static {
        var b = new ModConfigSpec.Builder();
        b.push("mana_siphon");
        MANA = b.comment("Mana the Mana Siphon takes from every player in range each time it draws: 2 times a second at 32 RPM, up to 10 times at 160 RPM.",
                "manaSiphonDrainPerOp in create_wizardry-common.toml counts for everything else.").defineInRange("playerManaPerDrain", 5, 1, 1000);
        YIELD = b.comment("Liquid mana in mB that it stores for playerManaPerMb (create_wizardry-common.toml, 1 in this pack) mana of a player.").defineInRange("mbPerMana", 4, 1, 100);
        b.pop();
        MobFire.config(b);
        SPEC = b.build();
    }

    private Siphon() {}
}
