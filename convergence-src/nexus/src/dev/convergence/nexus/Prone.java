package dev.convergence.nexus;

import dev.convergence.nexus.net.Net;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Lying down on purpose. The pose is the one the game uses for crawling under a low ceiling, so size, speed and animation come from the game. */
public final class Prone {
    private Prone() {}

    /** The pose itself is the memory: a set of players would mix up both sides, which are equal to each other in single player. */
    public static boolean is(Player p) { return p.getForcedPose() == Pose.SWIMMING; }

    /** Not while something else decides how the player lies, sits or floats. */
    public static boolean can(Player p) {
        return p.isAlive() && !p.isPassenger() && !p.isSleeping() && !p.isFallFlying() && !p.isSpectator() && !p.getAbilities().flying && !p.isInWater() && !p.isInLava()
                && (p.getForcedPose() == null || is(p));
    }

    public static void set(Player p, boolean on) {
        if (on && !can(p) || on == is(p)) return;
        p.setForcedPose(on ? Pose.SWIMMING : null); // under a low ceiling the game keeps the player down by itself
        p.refreshDimensions();
    }

    /** Runs on both sides, so a player who falls into water or mounts a horse gets up on both. */
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Pre e) {
        Player p = e.getEntity();
        if (!is(p) || can(p)) return;
        set(p, false);
        if (p instanceof ServerPlayer sp) Net.toPlayer(sp, new Net.Prone(false));
    }
}
