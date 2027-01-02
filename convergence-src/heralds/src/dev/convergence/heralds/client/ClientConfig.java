package dev.convergence.heralds.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What this player sees. None of it changes the game. */
public final class ClientConfig {
    static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue BOSSES, MINIBOSSES, SOUND, MAP, EDGE, PORTRAITS, CHAT, BOSS_SPOTS, MINIBOSS_SPOTS, BAR;
    public static final ModConfigSpec.IntValue BOSS_SECONDS, MINIBOSS_SECONDS, SCALE, SPOT_DISTANCE;

    static {
        var b = new ModConfigSpec.Builder();
        b.push("messages");
        BOSSES = b.comment("Show when a boss comes.").define("bosses", true);
        MINIBOSSES = b.comment("Show when a miniboss comes.").define("minibosses", true);
        BOSS_SECONDS = b.comment("How long a boss stays on the screen.").defineInRange("bossSeconds", 8, 2, 30);
        MINIBOSS_SECONDS = b.comment("The same for a miniboss.").defineInRange("minibossSeconds", 6, 2, 30);
        SCALE = b.comment("Size in percent.").defineInRange("size", 100, 50, 200);
        SOUND = b.comment("A quiet bell with it.").define("sound", true);
        CHAT = b.comment("Also write it in the chat, with the coordinates.").define("chat", true);
        b.pop().push("map");
        BOSS_SPOTS = b.comment("A boss that has come has a waypoint until it is dead or gone. Needs Diorama. It is never saved.").define("bossWaypoints", true);
        MINIBOSS_SPOTS = b.comment("The same for minibosses.").define("minibossWaypoints", true);
        SPOT_DISTANCE = b.comment("A waypoint of a boss or miniboss is hidden while you are more than this many blocks away from it, or in another dimension. It comes back when you come back.", "The coordinates stay in the chat. 0: always shown.").defineInRange("waypointDistance", 200, 0, 100000);
        MAP = b.comment("Bosses and minibosses have a frame of their own on Diorama's map.").define("frames", true);
        EDGE = b.comment("A boss just outside the small map is shown at its edge.").define("bossAtTheEdge", true);
        PORTRAITS = b.comment("Mobs for which Diorama has neither an icon nor a face are shown with a small picture of themselves instead of a dot.").define("portraits", true);
        b.pop().push("hud");
        BAR = b.comment("Iron's Spells' bar for summons and repeated casts stands right below Jade's box. Off: where Iron's own settings put it. Only while its anchor there is TopCenter.").define("summonBarBelowJade", true);
        SPEC = b.pop().build();
    }

    private ClientConfig() {}
}
