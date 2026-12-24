package dev.convergence.supergear;

import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** Legendary Survival Overhaul, if it is there: whoever wears the set does not get thirsty. */
final class Thirst {
    private static final boolean LOADED = ModList.get().isLoaded("legendarysurvivaloverhaul");

    static void stop(Player p) { if (LOADED) AttachmentUtil.getThirstAttachment(p).setExhaustion(0); }
}
