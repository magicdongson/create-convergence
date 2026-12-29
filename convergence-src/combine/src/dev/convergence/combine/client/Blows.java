package dev.convergence.combine.client;

import net.bettercombat.api.MinecraftClient_BetterCombat;
import net.minecraft.client.Minecraft;

/** The one question the mod has for Better Combat. Only loaded when that mod is there. */
final class Blows {
    static boolean offhand() {
        var hand = ((MinecraftClient_BetterCombat) Minecraft.getInstance()).getCurrentAttackHand();
        return hand != null && hand.isOffHand();
    }
    private Blows() {}
}
