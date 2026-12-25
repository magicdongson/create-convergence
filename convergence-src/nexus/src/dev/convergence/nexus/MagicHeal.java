package dev.convergence.nexus;

import dev.convergence.nexus.module.Limbs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;

/**
 * Healing spells also treat injured body parts. The spells call {@link #heal} in place of the player's own healing, so potions, food,
 * bandages and natural healing stay as they are.
 */
public final class MagicHeal {
    public enum Kind {
        /** A share of the healing goes to the most injured body part. */
        ONE,
        /** The same share, spread over all injured body parts. */
        ALL,
        /** Every body part is healed completely, which also frees the locked hearts. */
        FULL
    }

    private static final boolean LSO = ModList.get().isLoaded("legendarysurvivaloverhaul");
    /** Set only while a spell is healing this player. */
    private static ServerPlayer healing;
    private static float healed;

    private MagicHeal() {}

    public static void heal(LivingEntity target, float amount, Kind kind) {
        double share = ServerConfig.limbShare();
        if (!LSO || share <= 0 || !(target instanceof ServerPlayer p) || !p.isAlive() || !Limbs.on()) {
            target.heal(amount);
            return;
        }
        if (kind == Kind.FULL) {
            Limbs.healAll(p); // first, so that the freed hearts are filled as well
            p.heal(Math.max(amount, p.getMaxHealth()));
            return;
        }
        healing = p;
        healed = 0;
        try {
            p.heal(amount);
        } finally {
            healing = null;
        }
        if (healed > 0) Limbs.heal(p, (float) (healed * share), kind == Kind.ALL);
    }

    /** What is left after other mods raised, lowered or stopped the healing. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onHeal(LivingHealEvent e) {
        if (healing != null && e.getEntity() == healing) healed = e.getAmount();
    }
}
