package dev.convergence.bossbags;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Rewards that a dying boss puts straight into inventories. For the mixin, which lives in another package. */
public final class HandOut {
    /** The client plays every death, too, with the mob's own code. What that gives a player there is a ghost the server knows nothing of. */
    private static long clientDeath = -1;

    private HandOut() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void death(LivingDeathEvent e) { if (e.getEntity().level().isClientSide) clientDeath = e.getEntity().level().getGameTime(); }

    public static boolean stop(Player p, ItemStack s) { return p.level().isClientSide ? clientDeath == p.level().getGameTime() : Fights.replaced(s, null); }
}
