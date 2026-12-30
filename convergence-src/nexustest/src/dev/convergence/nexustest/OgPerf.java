package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Frames, ticks, chunk building, new land and memory in one world, for a comparison with and without a mod. og_perf.py starts it, turn and turn about.
 * The world comes from "Perf" with -Dnexustest.part=make. Writes ogperf.tsv: name, value.
 */
final class OgPerf {
    private static volatile List<Long> frames, ticks;
    private static long lastFrame, began;
    private static final List<String> OUT = new ArrayList<>();
    private static void put(String name, double v) { OUT.add(name + "\t" + String.format(Locale.ROOT, "%.3f", v)); log(name + " " + String.format(Locale.ROOT, "%.3f", v)); }
    private static double heap() { double best = 1e9; for (int i = 0; i < 3; i++) { System.gc(); sleep(1200); Runtime r = Runtime.getRuntime(); best = Math.min(best, (r.totalMemory() - r.freeMemory()) / 1048576.0); } return best; }
    private static double at(long[] a, double q) { return a.length == 0 ? -1 : a[(int) Math.min(a.length - 1, a.length * q)] / 1e6; }
    private static long[] sorted(List<Long> l) { synchronized (l) { return l.stream().mapToLong(Long::longValue).sorted().toArray(); } }

    static void main() throws Exception {
        put("start_s", ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0);
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, e -> { long now = System.nanoTime(); var l = frames; if (l != null && lastFrame > 0) l.add(now - lastFrame); lastFrame = now; });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, ServerTickEvent.Pre.class, e -> began = System.nanoTime());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ServerTickEvent.Post.class, e -> { var l = ticks; if (l != null) l.add(System.nanoTime() - began); });
        run(() -> { mc.options.framerateLimit().set(260); mc.options.enableVsync().set(false); mc.options.renderDistance().set(10); mc.options.bobView().set(false); mc.options.hideGui = true; });
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {}));
        inWorld("the world opens");
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.setInvulnerable(true); });
        for (String c : List.of("gamerule sendCommandFeedback false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule randomTickSpeed 3", "weather clear", "time set 4000", "kill @e[type=!player]")) Looks.cmd(c);
        BlockPos home = server(p -> p.serverLevel().getSharedSpawnPos());
        fly(home, 0);
        sleep(25000);   // chunks, light, the just-in-time compiler
        log("alone: " + until(() -> Files.exists(mc.gameDirectory.toPath().resolve("quiet")), 360000));   // og_perf.py says when no other game runs
        put("heap_mb", heap());
        for (boolean on : Files.exists(mc.gameDirectory.toPath().resolve("shaderpacks/Eclipse Convergence.zip")) ? new boolean[]{false, true} : new boolean[]{false}) {
            Light.shaders(on);
            sleep(5000);
            for (int turn = 0; turn < 4; turn++) {
                fly(home, turn * 90);
                until(() -> mc.levelRenderer.hasRenderedAllSections(), 60000);
                sleep(3000);
                frames = java.util.Collections.synchronizedList(new ArrayList<>()); sleep(10000); long[] a = sorted(frames); frames = null;
                put((on ? "shader" : "plain") + "_frame_ms_" + turn, at(a, .5)); put((on ? "shader" : "plain") + "_frame_p99_ms_" + turn, at(a, .99));
                if (turn == 0) shot("ogperf_" + (on ? "shader" : "plain"));
            }
        }
        Light.shaders(false);
        fly(home, 0);
        for (int i = 0; i < 6; i++) {   // every chunk mesh made anew; the first is the warm-up
            until(() -> mc.levelRenderer.hasRenderedAllSections(), 60000); sleep(1000);
            long t = System.nanoTime();
            run(() -> mc.levelRenderer.allChanged());
            // first it has to begin: asked too early the game still calls the old land complete
            boolean began = false;
            for (int k = 0; k < 400 && !began; k++) { began = !client(() -> mc.levelRenderer.hasRenderedAllSections()); if (!began) sleep(1); }
            long end = System.currentTimeMillis() + 120000;
            while (!client(() -> mc.levelRenderer.hasRenderedAllSections()) && System.currentTimeMillis() < end) sleep(2);
            if (!began) { check("chunk building was seen to begin", false); continue; }
            if (i > 0) put("build_ms_" + i, (System.nanoTime() - t) / 1e6);
        }
        System.gc(); sleep(3000);
        ticks = java.util.Collections.synchronizedList(new ArrayList<>()); sleep(40000); long[] a = sorted(ticks); ticks = null;
        put("tick_ms", at(a, .5)); put("tick_p95_ms", at(a, .95));
        // new land: 13 x 13 chunks far away, one place in the plains and one in the snow
        int[][] far = {{6000, 6000}, {-9000, 4000}, {4000, -12000}};
        for (int k = 0; k < far.length; k++) {
            int[] f = far[k];
            long t = System.nanoTime();
            for (int r = 0; r <= 6; r++) for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (Math.max(Math.abs(x), Math.abs(z)) == r) {
                int cx = (f[0] >> 4) + x, cz = (f[1] >> 4) + z;
                srv(p -> p.serverLevel().getChunk(cx, cz, ChunkStatus.FULL, true));
            }
            put("newland_ms_per_chunk_" + k, (System.nanoTime() - t) / 1e6 / 169);
        }
        put("heap_end_mb", heap());
        if (System.getProperty("nexustest.part", "").equals("much")) much(home);
        Files.write(mc.gameDirectory.toPath().resolve("ogperf.tsv"), OUT);
        check("numbers written", true);
    }

    private static void fly(BlockPos home, float yaw) {
        srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); int y = p.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING, home.getX(), home.getZ()); p.teleportTo(p.serverLevel(), home.getX() + .5, y + 12, home.getZ() + .5, yaw, 20); p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); });
        sleep(500);
        run(() -> { mc.player.getAbilities().flying = true; mc.player.setDeltaMovement(0, 0, 0); mc.player.setYRot(yaw); mc.player.setXRot(20); mc.getToasts().clear(); });
    }

    /** A hall with 1600 torches on slabs: on the grid as the game does it, against off the grid as Offgrid does it. */
    private static void much(BlockPos home) {
        BlockPos h = new BlockPos(home.getX() >> 4 << 4, 200, home.getZ() >> 4 << 4);
        for (boolean off : new boolean[]{false, true}) {
            Looks.cmd("gamerule commandModificationBlockLimit 200000");
            Looks.cmd("fill " + (h.getX() - 20) + " 200 " + (h.getZ() - 20) + " " + (h.getX() + 19) + " 202 " + (h.getZ() + 19) + " air");
            Looks.cmd("fill " + (h.getX() - 20) + " 200 " + (h.getZ() - 20) + " " + (h.getX() + 19) + " 200 " + (h.getZ() + 19) + " " + (off ? "minecraft:stone_slab" : "minecraft:stone"));
            sleep(500);
            Looks.cmd("kill @e[type=item]");   // the torches of the first half
            sleep(500);
            long t = System.nanoTime();
            int set = server(p -> {
                int n = 0; var l = p.serverLevel(); var s = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TORCH, 64);
                for (int x = -20; x < 20; x++) for (int z = -20; z < 20; z++) {
                    BlockPos b = h.offset(x, 0, z); s.setCount(64);
                    var hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(b.getX() + .5, b.getY() + (off ? .5 : 1), b.getZ() + .5), net.minecraft.core.Direction.UP, b, false);
                    if (((net.minecraft.world.item.BlockItem) s.getItem()).place(new net.minecraft.world.item.context.BlockPlaceContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, s, hit)).consumesAction()) n++;
                }
                return n;
            });
            put((off ? "off" : "on") + "_place_us", (System.nanoTime() - t) / 1e3 / Math.max(1, set));
            srv(p -> p.teleportTo(p.serverLevel(), h.getX(), 208, h.getZ() - 26, 0, 25)); sleep(1000);
            run(() -> { mc.player.getAbilities().flying = true; mc.player.setDeltaMovement(0, 0, 0); mc.player.setYRot(0); mc.player.setXRot(25); });
            until(() -> mc.levelRenderer.hasRenderedAllSections(), 60000); sleep(5000);
            frames = java.util.Collections.synchronizedList(new ArrayList<>()); ticks = java.util.Collections.synchronizedList(new ArrayList<>()); sleep(15000);
            long[] a = sorted(frames), b = sorted(ticks); frames = null; ticks = null;
            put((off ? "off" : "on") + "_count", set); put((off ? "off" : "on") + "_frame_ms", at(a, .5)); put((off ? "off" : "on") + "_tick_ms", at(b, .5));
            shot("ogperf_much_" + (off ? "off" : "on"));
        }
    }
}
