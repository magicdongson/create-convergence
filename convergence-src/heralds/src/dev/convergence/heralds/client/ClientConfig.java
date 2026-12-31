package dev.convergence.heralds.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What this player sees. None of it changes the game. */
public final class ClientConfig {
    static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue BOSSES, MINIBOSSES, SOUND, MAP, EDGE, PORTRAITS;
    public static final ModConfigSpec.IntValue BOSS_SECONDS, MINIBOSS_SECONDS, SCALE;

    static {
        var b = new ModConfigSpec.Builder();
        b.push("messages");
        BOSSES = b.comment("Show when a boss comes.").define("bosses", true);
        MINIBOSSES = b.comment("Show when a miniboss comes.").define("minibosses", true);
        BOSS_SECONDS = b.comment("How long a boss stays on the screen.").defineInRange("bossSeconds", 8, 2, 30);
        MINIBOSS_SECONDS = b.comment("The same for a miniboss.").defineInRange("minibossSeconds", 6, 2, 30);
        SCALE = b.comment("Size in percent.").defineInRange("size", 100, 50, 200);
        SOUND = b.comment("A quiet bell with it.").define("sound", true);
        b.pop().push("map");
        MAP = b.comment("Bosses and minibosses have a frame of their own on Diorama's map.").define("frames", true);
        EDGE = b.comment("A boss just outside the small map is shown at its edge.").define("bossAtTheEdge", true);
        PORTRAITS = b.comment("Mobs for which Diorama has neither an icon nor a face are shown with a small picture of themselves instead of a dot.").define("portraits", true);
        SPEC = b.pop().build();
    }

    private ClientConfig() {}
}
