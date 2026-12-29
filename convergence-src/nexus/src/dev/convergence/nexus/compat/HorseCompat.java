package dev.convergence.nexus.compat;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.network.CartMenuPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

/** What Icy's Better Horses shows on the horse screen besides slots: the bond and the way to the cart behind the horse. */
public final class HorseCompat {
    private static boolean on = ModList.get().isLoaded("icys_better_horses") || ModList.get().isLoaded("icys-better-horses");

    private HorseCompat() {}

    /** 0 to 100, or -1 for an animal without a bond. */
    public static int bond(Entity e) { return on ? Icy.bond(e) : -1; }
    public static boolean cart(Entity e) { return on && Icy.cart(e); }
    /** The slot for a banner, which takes nothing before the animal wears armor. */
    public static boolean banner(Entity e, net.minecraft.world.Container c) { return on && Icy.banner(e, c); }
    public static void openCart(Entity e) { if (on) PacketDistributor.sendToServer(new CartMenuPayload(e.getId())); }

    private static final class Icy {
        static int bond(Entity e) {
            try { return e instanceof IHorseData h ? h.bh_getBond() : -1; } catch (LinkageError x) { on = false; return -1; }
        }
        static boolean banner(Entity e, net.minecraft.world.Container c) {
            try { return e instanceof IHorseData h && h.bh_getBannerContainer() == c; } catch (LinkageError x) { on = false; return false; }
        }
        static boolean cart(Entity e) {
            try { return e instanceof IHorseData h && h.bh_hasCartGear(); } catch (LinkageError x) { on = false; return false; }
        }
    }
}
