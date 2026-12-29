package dev.convergence.combine.client;

import dev.convergence.combine.FusedBow;
import dev.convergence.combine.FusedGun;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.item.ItemStack;

/** How far a gun kicks and a bow is drawn at this moment, for any player in sight. */
final class Feel {
    /** 1 right after a shot, then down to 0. */
    static float kick(AbstractClientPlayer p, float part) {
        ItemStack s = p.getUseItem();
        if (p.isUsingItem() && s.getItem() instanceof FusedGun g) {
            int every = g.spec().shooting().count("every", 5);
            float t = ((s.getUseDuration(p) - p.getUseItemRemainingTicks()) % every + part) / every;
            float k = Math.max(0, 1 - t * 1.5F);
            return k * k * (g.spec().step() == 1 ? 1 : 0.8F);
        }
        return 0;
    }
    /** How far a combined bow is drawn, from 0 to 1. */
    static float drawn(AbstractClientPlayer p, float part) {
        ItemStack s = p.getUseItem();
        return p.isUsingItem() && s.getItem() instanceof FusedBow ? Math.min(1, (s.getUseDuration(p) - p.getUseItemRemainingTicks() + part) / 20) : 0;
    }

    private Feel() {}
}
