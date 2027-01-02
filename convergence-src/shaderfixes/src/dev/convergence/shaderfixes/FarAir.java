// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import me.cortex.voxy.common.voxelization.VoxelizedSection;
import me.cortex.voxy.common.world.WorldEngine;
import me.cortex.voxy.common.world.WorldSection;
import me.cortex.voxy.common.world.WorldUpdater;
import me.cortex.voxy.common.world.other.Mapper;
import me.cortex.voxy.commonImpl.WorldIdentifier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * Air for the far land. Voxy SeedGen draws land and trees from the seed before the real chunk is known, and not every tree stands where it guessed. When the real chunk comes, what was guessed has to go.
 * Two things left parts of it hanging in the sky:
 * Voxy World Gen hands over only the sections that have blocks in them, so a guessed treetop in a section that is really empty stayed ({@link #arrived});
 * and Voxy stops at the first level of detail at which nothing changed, so air that came where only the coarse levels had been drawn never reached those ({@link #up}).
 */
public final class FarAir {
    private FarAir() {}

    /** Sections from the bottom of the world on that have to come for it to be a whole chunk, and not the one or two that somebody has just changed. In the Overworld the lowest four are never empty. */
    private static final int WHOLE = 4;
    private static final int QUIET = 40;

    private static final class Chunk {
        final WorldIdentifier world; final int x, z; final LongOpenHashSet sections = new LongOpenHashSet(); int last;
        Chunk(WorldIdentifier world, int x, int z) { this.world = world; this.x = x; this.z = z; }
    }
    private record Key(WorldIdentifier world, long chunk) {}
    private static final Map<Key, Chunk> COMING = new HashMap<>();
    /** Chunks of which the real blocks are in Voxy, in this session. */
    private static final Map<WorldEngine, LongOpenHashSet> REAL = new WeakHashMap<>();
    private static int ticks;
    private static Method of;
    private static ExecutorService worker;
    /** For the test. */
    public static volatile int cleared, lifted;
    public static final java.util.concurrent.atomic.AtomicInteger again = new java.util.concurrent.atomic.AtomicInteger();

    /** A real section from Voxy World Gen, on whatever thread. */
    public static void arrived(WorldIdentifier world, int x, int y, int z) {
        if (world == null) return;
        WorldEngine e = world.getOrCreateEngine();
        long at = ChunkPos.asLong(x, z);
        if (e != null) synchronized (REAL) { REAL.computeIfAbsent(e, k -> new LongOpenHashSet()).add(at); }
        synchronized (COMING) { Chunk c = COMING.computeIfAbsent(new Key(world, at), k -> new Chunk(world, x, z)); c.sections.add(y); c.last = ticks; }
    }

    /** Whether the real blocks are there, so that nothing guessed may be written over them. */
    public static boolean real(WorldEngine e, int x, int z) { synchronized (REAL) { var l = REAL.get(e); return l != null && l.contains(ChunkPos.asLong(x, z)); } }

    public static void tick() {
        ticks++;
        if (ticks % 10 != 0) return;
        List<Chunk> done = new ArrayList<>();
        synchronized (COMING) {
            if (COMING.isEmpty()) return;
            COMING.values().removeIf(c -> { if (ticks - c.last < QUIET) return false; done.add(c); return true; });
        }
        Level level = Minecraft.getInstance().level;
        if (done.isEmpty() || level == null) return;
        WorldIdentifier here = of(level);
        int from = level.getMinSection(), to = level.getMaxSection();
        done.removeIf(c -> !c.world.equals(here) || !whole(c, from));
        if (done.isEmpty()) return;
        if (worker == null) worker = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "Shaderfixes far air"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); return t; });
        worker.execute(() -> { for (Chunk c : done) try { clear(c, from, to); } catch (RuntimeException e) { ShaderFixes.LOG.debug("far air: {}", e.toString()); } }); // the world may be closing
    }

    private static boolean whole(Chunk c, int from) { for (int i = 0; i < WHOLE; i++) if (!c.sections.contains(from + i)) return false; return true; }

    private static void clear(Chunk c, int from, int to) {
        WorldEngine e = c.world.getOrCreateEngine();
        if (e == null || !e.isLive()) return;
        long top = from; for (long y : c.sections) top = Math.max(top, y);
        VoxelizedSection air = VoxelizedSection.createEmpty();
        for (int y = from; y < to; y++) {
            if (c.sections.contains(y)) continue;
            Arrays.fill(air.section, Mapper.airWithLight(y > top ? 15 : 0)); // light as well: the land below takes its own from the air above it
            air.lvl0NonAirCount = 0;
            WorldUpdater.insertUpdate(e, air.setPosition(c.x, y, c.z));
            cleared++;
        }
    }

    private static WorldIdentifier of(Level l) {
        try { if (of == null) of = WorldIdentifier.class.getMethod("of", Level.class); return (WorldIdentifier) of.invoke(null, l); }
        catch (ReflectiveOperationException e) { return null; }
    }

    /** An empty section clears what it covers in the coarser levels too, whether or not anything changed in the finer ones. */
    public static void up(WorldEngine e, VoxelizedSection s) {
        if (s.lvl0NonAirCount != 0) return;
        for (int l = 1; l <= 4; l++) {
            WorldSection w = e.acquireIfExists(l, s.x >> l + 1, s.y >> l + 1, s.z >> l + 1);
            if (w == null) continue;
            try {
                int m = (1 << l + 1) - 1, n = 16 >> l, bx = (s.x & m) * n, by = (s.y & m) * n, bz = (s.z & m) * n;
                long[] d = w._unsafeGetRawDataArray();
                boolean changed = false;
                for (int y = 0; y < n; y++) for (int z = 0; z < n; z++) for (int x = 0; x < n; x++) {
                    int i = by + y << 10 | bz + z << 5 | bx + x;
                    if (!Mapper.isAir(d[i])) { d[i] = s.get(l, x, y, z); changed = true; }
                }
                if (changed) {
                    int f = (by == 0 ? 1 : 0) | (by + n == 32 ? 2 : 0) | (bx == 0 ? 4 : 0) | (bx + n == 32 ? 8 : 0) | (bz == 0 ? 16 : 0) | (bz + n == 32 ? 32 : 0);
                    e.markDirty(w, 1, f);
                    lifted++;
                }
            } finally { w.release(); }
        }
    }
}
