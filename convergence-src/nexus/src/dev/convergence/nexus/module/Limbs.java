package dev.convergence.nexus.module;

import net.minecraft.world.entity.player.Player;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum;
import sfiomn.legendarysurvivaloverhaul.config.Config;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** Legendary Survival Overhaul's body parts, healed without the food cost of its natural healing. */
public final class Limbs {
    private Limbs() {}

    public static boolean on() { return Config.Baked.localizedBodyDamageEnabled; }

    public static float missing(Player p, BodyPartEnum b) {
        return Math.max(0, (1 - BodyDamageUtil.getHealthRatio(p, b)) * BodyDamageUtil.getMaxHealth(p, b));
    }

    /** Heals the most injured body part, or all of them in proportion to their injuries. */
    public static void heal(Player p, float amount, boolean all) {
        BodyPartEnum worst = null;
        float lowest = 1, total = 0;
        for (BodyPartEnum b : BodyPartEnum.values()) {
            float r = BodyDamageUtil.getHealthRatio(p, b);
            if (r < lowest) { lowest = r; worst = b; }
            total += missing(p, b);
        }
        if (worst == null || total <= 0) return;
        if (!all) BodyDamageUtil.healBodyPart(p, worst, amount);
        else for (BodyPartEnum b : BodyPartEnum.values()) {
            float m = missing(p, b);
            if (m > 0) BodyDamageUtil.healBodyPart(p, b, Math.min(m, amount * m / total));
        }
        unlockHearts(p);
    }

    public static void healAll(Player p) {
        for (BodyPartEnum b : BodyPartEnum.values())
            if (BodyDamageUtil.getHealthRatio(p, b) < 1) BodyDamageUtil.healBodyPart(p, b, BodyDamageUtil.getMaxHealth(p, b));
        unlockHearts(p);
    }

    /** The mod itself does this only every few ticks. */
    private static void unlockHearts(Player p) { AttachmentUtil.getBodyDamageAttachment(p).updateBrokenHearts(p); }
}
