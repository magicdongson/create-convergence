package dev.convergence.worldtiers;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** The rules without any Minecraft class, so test/TierRulesTest.java can run them in a plain JVM. */
public final class TierRules {
    private TierRules() {}

    /** What a mob needs to spawn in the wild. light is the highest block light allowed, 15 for any.
     *  plain: its mod gave it no rule for wild spawns, so it gets that of vanilla monsters: on the ground and in the dark. */
    public record Gate(int tier, int light, boolean plain) {}

    /** A patrol that another mod sends to a player. share.get(tier): how many of its patrols come, 0 to 1; above the list the last one counts. */
    public record Patrol(int firstDay, List<Double> share) {
        public double share(int tier, long day) {
            return day < firstDay || share.isEmpty() ? 0 : share.get(Math.max(0, Math.min(tier, share.size() - 1)));
        }
    }

    public enum Verdict { ALLOWED, TIER_TOO_LOW, TOO_BRIGHT, NO_GROUND }

    /** deeds.get(n) are the deeds that open tier n, any one is enough. Deeds done early wait here until the tiers before are open. */
    public static int climb(List<Set<String>> deeds, int tier, Set<String> done) {
        while (tier + 1 < deeds.size() && deeds.get(tier + 1).stream().anyMatch(done::contains)) tier++;
        return tier;
    }

    /** An operator lowered the tier: forget the deeds above it, or the next deed would bring the old tier straight back. */
    public static Set<String> keep(List<Set<String>> deeds, int tier, Set<String> done) {
        Set<String> kept = new TreeSet<>(done);
        for (int n = tier + 1; n < deeds.size(); n++) kept.removeAll(deeds.get(n));
        return kept;
    }

    public static int clamp(List<Set<String>> deeds, int tier) {
        return Math.max(0, Math.min(tier, deeds.size() - 1));
    }

    public static Verdict judge(Gate gate, int tier, int blockLight, boolean onGround, boolean dark, boolean lightRule) {
        if (tier < gate.tier) return Verdict.TIER_TOO_LOW;
        if (lightRule && blockLight > gate.light) return Verdict.TOO_BRIGHT;
        if (gate.plain && !onGround) return Verdict.NO_GROUND;
        return gate.plain && !dark ? Verdict.TOO_BRIGHT : Verdict.ALLOWED;
    }
}
