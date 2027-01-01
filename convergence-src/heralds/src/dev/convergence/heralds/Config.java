package dev.convergence.heralds;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The server's settings. What each player sees is in client.ClientConfig. */
final class Config {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ON, BY_HAND, SPOTS;
    static final ModConfigSpec.IntValue BOSS_RANGE, MINIBOSS_RANGE, BOSS_NEAR, MINIBOSS_NEAR;
    static final ModConfigSpec.ConfigValue<List<? extends String>> MORE_BOSSES, MORE_MINIBOSSES, NEVER, MARKS;

    static {
        var b = new ModConfigSpec.Builder();
        b.push("announcements");
        ON = b.comment("Players are told when a boss or miniboss comes.").define("enabled", true);
        BOSS_RANGE = b.comment("Who is told when a boss comes into the world: everybody in the same dimension this many blocks around it.").defineInRange("bossRange", 192, 16, 1024);
        MINIBOSS_RANGE = b.comment("The same for a miniboss.").defineInRange("minibossRange", 128, 16, 1024);
        BOSS_NEAR = b.comment("A boss that waits in its arena is told of when a player comes this close.").defineInRange("bossNear", 40, 8, 256);
        MINIBOSS_NEAR = b.comment("The same for a miniboss that waits in a ruin.").defineInRange("minibossNear", 28, 8, 256);
        BY_HAND = b.comment("Also those from commands and spawn eggs.").define("commandsAndEggs", false);
        SPOTS = b.comment("A boss or miniboss that has come has a place on the map until it is dead or gone. Each player can turn it off for themselves.").define("waypoints", true);
        b.pop().push("who");
        MORE_BOSSES = list(b.comment("Mobs that count as bosses besides the tag heralds:bosses, for example \"minecraft:ravager\"."), "moreBosses", List.of());
        MORE_MINIBOSSES = list(b.comment("The same for minibosses and heralds:minibosses."), "moreMinibosses", List.of());
        NEVER = list(b.comment("Mobs never announced or marked, whatever tag they have."), "never", List.of());
        MARKS = list(b.comment("A mob with one of these words in its own data is a miniboss. The elites of World Tiers have the first."), "marks", List.of("worldtiers:elite"));
        SPEC = b.pop().build();
    }

    private static ModConfigSpec.ConfigValue<List<? extends String>> list(ModConfigSpec.Builder b, String name, List<String> of) { return b.defineListAllowEmpty(name, of, () -> "", o -> o instanceof String); }

    private Config() {}
}
