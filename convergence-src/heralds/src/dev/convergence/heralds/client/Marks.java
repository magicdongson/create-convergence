package dev.convergence.heralds.client;

import dev.convergence.heralds.Rank;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.entity.Entity;

/** The rank of a creature on this side. */
public final class Marks {
    private static final Int2ObjectOpenHashMap<Rank> TOLD = new Int2ObjectOpenHashMap<>();

    private Marks() {}

    public static void set(int id, Rank rank) { TOLD.put(id, rank); }
    static void forget(int id) { TOLD.remove(id); }
    static void clear() { TOLD.clear(); }

    public static Rank of(Entity e) {
        Rank r = TOLD.isEmpty() ? null : TOLD.get(e.getId());
        return r != null ? r : Rank.byTag(e);
    }
}
