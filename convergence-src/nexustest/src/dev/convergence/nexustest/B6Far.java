package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.cortex.voxy.common.voxelization.VoxelizedSection;
import me.cortex.voxy.common.world.WorldEngine;
import me.cortex.voxy.common.world.WorldSection;
import me.cortex.voxy.common.world.WorldUpdater;
import me.cortex.voxy.common.world.other.Mapper;
import me.cortex.voxy.commonImpl.WorldIdentifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Brief 6: nothing of the guessed far land may hang over the real one. In a real world with Voxy, Voxy SeedGen and Voxy World Gen: every chunk that is made is compared with what Voxy has of it, in every level of detail. */
final class B6Far {
    static WorldEngine engine() throws Exception { return ((WorldIdentifier) WorldIdentifier.class.getMethod("of", Level.class).invoke(null, mc.level)).getOrCreateEngine(); }

    /** Blocks that are not air over the highest real block of a chunk, by level of detail. */
    static int over(WorldEngine e, int cx, int cz, int top, int level) {
        int n = 16 >> level, count = 0, m = 32 / n, bx = Math.floorMod(cx, m) * n, bz = Math.floorMod(cz, m) * n;
        for (int sy = Math.floorDiv(top, 32 << level); sy <= 320 / (32 << level); sy++) {
            WorldSection w = e.acquireIfExists(level, Math.floorDiv(cx, m), sy, Math.floorDiv(cz, m)); if (w == null) continue;
            try { long[] d = w._unsafeGetRawDataArray(); for (int y = 0; y < 32; y++) if (((sy * 32 + y) << level) > top + (1 << level)) for (int z = 0; z < n; z++) for (int x = 0; x < n; x++) if (!Mapper.isAir(d[y << 10 | bz + z << 5 | bx + x])) count++; }
            finally { w.release(); }
        }
        return count;
    }

    static int[] scan(String name, int near, int far) throws Exception {
        List<int[]> chunks = server(p -> { var l = new ArrayList<int[]>(); var c = p.chunkPosition(); for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) { if (Math.max(Math.abs(x), Math.abs(z)) < near) continue;
            int top = -65; var k = p.serverLevel().getChunk(c.x + x, c.z + z, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false);
            if (k != null) for (int i = 0; i < 256; i++) top = Math.max(top, k.getHeight(Heightmap.Types.WORLD_SURFACE, i & 15, i >> 4));
            else { // made and put away again: what the file says
                var t = p.serverLevel().getChunkSource().chunkMap.read(new net.minecraft.world.level.ChunkPos(c.x + x, c.z + z)).join().orElse(null); if (t == null || !t.getString("Status").endsWith("full")) continue;
                long[] h = t.getCompound("Heightmaps").getLongArray("WORLD_SURFACE"); if (h.length == 0) continue; var m = new net.minecraft.util.SimpleBitStorage(9, 256, h); for (int i = 0; i < 256; i++) top = Math.max(top, m.get(i) - 65);
            }
            l.add(new int[]{c.x + x, c.z + z, top}); } return l; });
        WorldEngine e = engine(); int[] bad = new int[6]; int shown = 0; bad[5] = chunks.size();
        for (int[] c : chunks) for (int l = 0; l <= 4; l++) { int o = over(e, c[0], c[1], c[2], l); if (o > 0) { bad[l]++; if (shown++ < 6) log("OVER " + name + " chunk " + c[0] + "," + c[1] + " top " + c[2] + " level " + l + ": " + o); } }
        log("FLOATING " + name + ": chunks with something over the real land, by level of detail " + Arrays.toString(bad) + " (last: chunks looked at)");
        return bad;
    }

    static void main() throws Exception {
        run(() -> mc.createWorldOpenFlows().createFreshLevel(WORLD, new net.minecraft.world.level.LevelSettings(WORLD, net.minecraft.world.level.GameType.CREATIVE, false, net.minecraft.world.Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(), net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
            new net.minecraft.world.level.levelgen.WorldOptions(20261227L, true, false), a -> a.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen));
        inWorld("world created"); close(); Light.shaders(false); Looks.cmd("time set 5000"); Looks.cmd("weather clear");
        run(() -> { mc.options.renderDistance().set(8); mc.options.broadcastOptions(); mc.options.hideGui = true; });
        if ("rush".equals(System.getProperty("nexustest.part"))) { sleep(5000); rush(); return; }
        made();
        int k = 0;
        for (int[] at : new int[][]{{8, 8}, {3000, 8}, {-2500, 2500}}) {
            Vista.at(at[0] + .5, 190, at[1] + .5, 45, 12); sleep(75000); shot("b6_far_" + k); Vista.at(at[0] + .5, 130, at[1] + .5, 200, -12); sleep(3000); shot("b6_far_up_" + k);
            srv(p -> p.serverLevel().save(null, true, false)); int[] b = scan("place " + k++, 9, 26); check("nothing hangs over " + b[5] + " real chunks: " + Arrays.toString(b), b[5] > 40 && Arrays.stream(b, 0, 5).sum() == 0);
        }
        rush();
        try { var f = Class.forName("dev.convergence.shaderfixes.FarAir"); log("CLEARED " + f.getField("cleared").get(null) + " sections, coarse pieces " + f.getField("lifted").get(null)); } catch (ReflectiveOperationException e) { log("without the fix"); }
    }

    /** Many hands at the same few pieces of land, changed and let go again and again while one thread saves them as Voxy does. Nobody may get stuck. The land is a store of the test's own, in memory. */
    static void rush() throws Exception {
        var store = new me.cortex.voxy.common.config.section.SectionStorage() {
            @Override public int loadSection(me.cortex.voxy.common.world.WorldSection s) { return 1; }
            @Override public void saveSection(me.cortex.voxy.common.world.WorldSection s) {}
            @Override public void putIdMapping(int id, java.nio.ByteBuffer data) {}
            @Override public it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap getIdMappingsData() { return new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap(); }
            @Override public void iteratePositions(int level, java.util.function.LongConsumer to) {}
            @Override public void flush() {}
            @Override public void close() {}
        };
        WorldEngine e = new WorldEngine(store); long end = System.nanoTime() + 40_000_000_000L;
        var queue = new java.util.concurrent.ConcurrentLinkedQueue<me.cortex.voxy.common.world.WorldSection>(); var open = new java.util.concurrent.atomic.AtomicBoolean(true);
        var done = new java.util.concurrent.atomic.AtomicLong(); var saved = new java.util.concurrent.atomic.AtomicLong(); var bad = new java.util.concurrent.ConcurrentHashMap<String, Integer>(); var hands = new ArrayList<Thread>();
        e.setSaveCallback((in, s, nonBlocking, held) -> { if (!s.exchangeIsInSaveQueue(true)) return false; if (!held) s.acquire(); queue.add(s); return true; });
        for (int i = 0; i < 7; i++) { int k = i; var t = new Thread(() -> {
            var r = new java.util.SplittableRandom(k);
            while (k == 0 ? open.get() || !queue.isEmpty() : System.nanoTime() < end && bad.isEmpty()) try {
                if (k == 0) { var s = queue.poll(); if (s == null) { Thread.onSpinWait(); continue; } s.setNotDirty(); if (s.exchangeIsInSaveQueue(false)) saved.incrementAndGet(); s.release(); continue; }
                var s = e.acquire(4, r.nextInt(2), 0, 0); if (r.nextInt(3) > 0) s.markDirty(); s.release(); done.incrementAndGet();
            } catch (RuntimeException x) { bad.merge(String.valueOf(x.getMessage()), 1, Integer::sum); }
        }, "rush " + i); t.setDaemon(true); t.start(); hands.add(t); }
        int stuck = 0;
        for (int i = 1; i <= hands.size(); i++) { var t = hands.get(i % hands.size()); if (i == hands.size()) open.set(false); t.join(Math.max(1, (end - System.nanoTime()) / 1_000_000 + 3000)); if (t.isAlive() && stuck++ == 0) { String at = Arrays.toString(t.getStackTrace()); log("STUCK " + at.substring(0, Math.min(600, at.length()))); } }
        Object again = "none"; try { again = Class.forName("dev.convergence.shaderfixes.FarAir").getField("again").get(null); } catch (ReflectiveOperationException x) { /* the version before */ }
        log("RUSH " + done + " times taken, " + saved + " saved, asked a second time: " + again);
        check("no thread is stuck in Voxy's land: " + stuck + ", errors " + bad, stuck == 0 && bad.isEmpty());
    }

    /** Two guessed treetops, one in the finest level and one only in the coarse ones, and then the real chunk as Voxy World Gen sends it. */
    static void made() throws Exception {
        WorldEngine e = engine(); int cx = 4000, cz = 4000; var v = VoxelizedSection.createEmpty(); long block = Mapper.composeMappingId((byte) 15, 1, 0);
        Arrays.fill(v.section, block); v.lvl0NonAirCount = 4096; WorldUpdater.insertUpdate(e, v.setPosition(cx, 12, cz));
        for (int l = 2; l <= 4; l++) { var w = e.acquire(l, cx >> l + 1, 9 >> l + 1, cz >> l + 1); int n = 16 >> l, m = (2 << l) - 1; for (int y = 0; y < n; y++) for (int z = 0; z < n; z++) for (int x = 0; x < n; x++) w._unsafeGetRawDataArray()[(9 & m) * n + y << 10 | (cz & m) * n + z << 5 | (cx & m) * n + x] = block; e.markDirty(w, 1, 0); w.release(); }
        log("MADE before: " + over(e, cx, cz, 70, 0) + " " + over(e, cx, cz, 70, 2) + " " + over(e, cx, cz, 70, 4));
        var raw = Class.forName("com.ethan.voxyworldgenv2.integration.VoxyIntegration").getMethod("rawIngest", Level.class, net.minecraft.world.level.chunk.LevelChunkSection.class, int.class, int.class, int.class, net.minecraft.world.level.chunk.DataLayer.class, net.minecraft.world.level.chunk.DataLayer.class);
        run(() -> { try { for (int y = -4; y < 4; y++) raw.invoke(null, mc.level, mc.level.getChunkAt(mc.player.blockPosition()).getSection(0), cx, y, cz, null, null); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        sleep(6000);
        int[] o = new int[5]; for (int l = 0; l < 5; l++) o[l] = over(e, cx, cz, 70, l);
        check("guessed treetops go when the real chunk comes: " + Arrays.toString(o), Arrays.stream(o).sum() == 0);
    }
}
