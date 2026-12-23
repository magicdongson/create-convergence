package dev.convergence.wildorchard;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Places where wild fruit was picked, each with the time of its next try. A try that comes due blossoms half of the time, if
 * the leaf still belongs to a tree and no fruit of that kind hangs nearby; otherwise it waits for another random while.
 * Ordinary leaves get no ticks for this: once every ten seconds the short list is compared with the clock.
 */
final class Regrowth extends SavedData {
    private static final int MOST = 2048;
    private static final Factory<Regrowth> FACTORY = new Factory<>(Regrowth::new, Regrowth::load, null);
    /** Place to game time, oldest first. */
    private final Map<Long, Long> due = new LinkedHashMap<>();

    static Regrowth of(ServerLevel level) { return level.getDataStorage().computeIfAbsent(FACTORY, "wildorchard_regrowth"); }

    /** Between half and one and a half times the configured days. */
    private static long next(ServerLevel level) {
        int days = Config.REGROW_DAYS.get();
        return level.getGameTime() + 12000L * days + level.random.nextInt(24000 * days);
    }

    static void picked(ServerLevel level, BlockPos pos) {
        if (Config.REGROW_DAYS.get() == 0) return;
        Regrowth r = of(level);
        r.due.remove(pos.asLong());
        if (r.due.size() >= MOST) r.due.remove(r.due.keySet().iterator().next());
        r.due.put(pos.asLong(), next(level));
        r.setDirty();
    }

    static void tick(ServerLevel level) {
        if (Config.REGROW_DAYS.get() == 0) return;
        Regrowth r = of(level);
        if (!r.due.isEmpty()) r.run(level, level.random, level.getGameTime());
    }

    void run(ServerLevel level, RandomSource random, long now) {
        Map<Long, Long> again = new HashMap<>();
        for (Iterator<Map.Entry<Long, Long>> i = due.entrySet().iterator(); i.hasNext(); ) {
            var e = i.next();
            if (e.getValue() > now) continue;
            BlockPos pos = BlockPos.of(e.getKey());
            if (!level.isLoaded(pos)) continue;  // its turn comes when somebody is there
            i.remove();
            setDirty();
            if (Wild.bearing(level.getBlockState(pos.above())) == null) continue;  // the tree is gone
            if (random.nextBoolean() || !Wild.grow(level, pos, 0)) again.put(e.getKey(), next(level));
        }
        due.putAll(again);
    }

    private static Regrowth load(CompoundTag tag, HolderLookup.Provider registries) {
        Regrowth r = new Regrowth();
        long[] at = tag.getLongArray("at"), when = tag.getLongArray("due");
        for (int i = 0; i < Math.min(at.length, when.length); i++) r.due.put(at[i], when[i]);
        return r;
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("at", due.keySet().stream().mapToLong(Long::longValue).toArray());
        tag.putLongArray("due", due.values().stream().mapToLong(Long::longValue).toArray());
        return tag;
    }
}
