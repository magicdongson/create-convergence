package dev.convergence.wildorchard;

import net.neoforged.neoforge.common.ModConfigSpec;

final class Config {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.IntValue WILD_MINUTES, RIPENING, BLOSSOMING;

    static {
        var b = new ModConfigSpec.Builder();
        WILD_MINUTES = b.comment("Average minutes between tries to ripen one wild fruit near each player. Most tries miss a tree. 0 turns it off;",
            "fruit then only comes with new chunks (rarity: data/wildorchard/worldgen/placed_feature/wild_fruit.json).").defineInRange("wildFruitMinutes", 5, 0, 1440);
        RIPENING = b.comment("One in this many random ticks moves a fruit to its next stage. Higher is slower.").defineInRange("ripening", 4, 1, 1000);
        BLOSSOMING = b.comment("One in this many random ticks makes a leaf of a planted fruit tree blossom. Higher is slower.").defineInRange("blossoming", 8, 1, 1000);
        SPEC = b.build();
    }

    private Config() {}
}
