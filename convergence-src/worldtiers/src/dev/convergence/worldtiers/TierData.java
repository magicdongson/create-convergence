package dev.convergence.worldtiers;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** The tier and the deeds of this world, in data/worldtiers.dat of the Overworld. */
final class TierData extends SavedData {
    /** The tier for code that may run on a worldgen thread, where saved data must not be read. */
    static volatile int current;

    private int tier;
    /** deed -> who did it first, and on which day of the world */
    private final Map<String, String> deeds = new TreeMap<>();
    /** the tier each player was last told about */
    private final Map<UUID, Integer> told = new TreeMap<>();

    static TierData of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new Factory<>(TierData::new, TierData::load, null), "worldtiers");
    }

    int tier() { return tier; }
    Map<String, String> deeds() { return deeds; }
    Set<String> done() { return new TreeSet<>(deeds.keySet()); }

    void tier(int n) { tier = n; current = n; setDirty(); }

    void add(String deed, String who) { if (deeds.putIfAbsent(deed, who) == null) setDirty(); }

    boolean forget(String deed) {
        if (deeds.remove(deed) == null) return false;
        setDirty();
        return true;
    }

    /** What this player was told before, -1 for somebody new. */
    int told(UUID player) {
        Integer before = told.put(player, tier);
        if (before == null || before != tier) setDirty();
        return before == null ? -1 : before;
    }

    private static TierData load(CompoundTag t, HolderLookup.Provider registries) {
        var d = new TierData();
        d.tier = t.getInt("tier");
        var deeds = t.getCompound("deeds");
        for (String k : deeds.getAllKeys()) d.deeds.put(k, deeds.getString(k));
        var told = t.getCompound("told");
        for (String k : told.getAllKeys()) {
            try { d.told.put(UUID.fromString(k), told.getInt(k)); } catch (IllegalArgumentException ignored) { /* edited by hand */ }
        }
        return d;
    }

    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider registries) {
        t.putInt("tier", tier);
        var d = new CompoundTag();
        deeds.forEach(d::putString);
        t.put("deeds", d);
        var s = new CompoundTag();
        told.forEach((k, v) -> s.putInt(k.toString(), v));
        t.put("told", s);
        return t;
    }
}
