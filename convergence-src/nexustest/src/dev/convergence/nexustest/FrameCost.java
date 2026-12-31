package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordedFrame;
import jdk.jfr.consumer.RecordingFile;
import net.irisshaders.iris.Iris;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.opengl.GL33;

/**
 * What a frame costs on real terrain: time between frames, and the graphics card's own time for it, at a tiny window (the processor decides) and at a large one (the card decides).
 * -Dnexustest.part=opts,NAME=VALUE+NAME=VALUE,...   shader settings to try one after the other, each compared with the pack's own right before it
 * -Dnexustest.part=cpu                              where the render thread spends its time, by mod and by method
 */
final class FrameCost {
    private static final int RING = 16;
    private static final int[] A = new int[RING], B = new int[RING];
    private static int frame;
    private static long last;
    private static volatile List<double[]> into; // {ms since the last frame, ms of the card}
    private static final double[] cpu = new double[RING];

    static void hooks() {
        run(() -> { GL33.glGenQueries(A); GL33.glGenQueries(B); });
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, e -> {
            int i = frame % RING; if (marking) { collect(); mark("start"); }
            if (frame >= RING) { // asked 16 frames ago: it is there without waiting
                double gpu = (GL33.glGetQueryObjecti64(B[i], GL33.GL_QUERY_RESULT) - GL33.glGetQueryObjecti64(A[i], GL33.GL_QUERY_RESULT)) / 1e6;
                var l = into; if (l != null) l.add(new double[] {cpu[i], gpu});
            }
            long now = System.nanoTime(); var st = starts; if (st != null) st.add(now); cpu[i] = (now - last) / 1e6; last = now;
            GL33.glQueryCounter(A[i], GL33.GL_TIMESTAMP);
        });
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class, e -> { if (marking) mark("end"); GL33.glQueryCounter(B[frame % RING], GL33.GL_TIMESTAMP); frame++; });
    }

    // ---- what happens in the frames that take too long ----
    private static volatile List<Long> starts;
    private static final Pattern LIBRARY = Pattern.compile("^(java|jdk|sun|com\\.mojang|net\\.minecraft|net\\.neoforged|org\\.spongepowered|com\\.llamalad7|it\\.unimi|org\\.lwjgl|com\\.google|cpw|org\\.joml|net\\.fabricmc|dev\\.architectury|dev\\.convergence\\.nexustest)\\..*");
    private static long[] pauses() { long ms = 0, n = 0; for (var b : java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()) if (!b.getName().contains("Cycles") && !b.getName().contains("Concurrent")) { ms += b.getCollectionTime(); n += b.getCollectionCount(); } return new long[] {n, ms}; }
    private static void slowFrames(String name, int seconds) {
        Thread render = client(Thread::currentThread); record Sample(long at, StackTraceElement[] s) {}
        var st = new ArrayList<Long>(1 << 14); var samples = new ArrayList<Sample>(1 << 14); long[] before = pauses();
        run(() -> starts = st); long end = System.nanoTime() + seconds * 1000000000L;
        while (System.nanoTime() < end) { long t = System.nanoTime(); samples.add(new Sample(t, render.getStackTrace())); java.util.concurrent.locks.LockSupport.parkNanos(2000000); }
        run(() -> starts = null); long[] after = pauses();
        int n = st.size() - 1; double[] ms = new double[n]; for (int i = 0; i < n; i++) ms[i] = (st.get(i + 1) - st.get(i)) / 1e6;
        double[] o = ms.clone(); Arrays.sort(o); double limit = Math.max(20, 1.8 * o[n / 2]); double lost = 0; int slow = 0; for (double m : ms) if (m > limit) { slow++; lost += m - o[n / 2]; }
        log("SLOW %-34s %4.0f fps  median %5.2f  p99 %6.2f  worst %6.1f | %d of %d frames over %.0f ms, %.0f ms lost in %d s | %d collections, %d ms".formatted(name, n * 1000 / Arrays.stream(ms).sum(), o[n / 2], o[(int) (n * .99)], o[n - 1], slow, n, limit, lost, seconds, after[0] - before[0], after[1] - before[1]));
        var inner = new HashMap<String, Integer>(); var outer = new HashMap<String, Integer>(); int k = 0, all = 0; long gap = 0, prev = 0;
        for (var x : samples) {
            while (k + 1 < st.size() && st.get(k + 1) <= x.at) k++;
            if (k >= n || x.at < st.get(0) || ms[k] <= limit) { prev = x.at; continue; }
            if (prev >= st.get(k) && x.at - prev > 8000000) gap += x.at - prev; prev = x.at; all++;
            String in = null, out = null;
            for (var e : x.s) { var h = MIXED.matcher(e.getMethodName()); if (LIBRARY.matcher(e.getClassName()).matches() && !h.matches()) continue; String q = h.matches() ? "mixin " + h.group(1) : e.getClassName().replaceAll("^(?:.*\\.)?(?=[^.]+\\.[^.]+$)", "") + "." + e.getMethodName(); if (in == null) in = q; if (!h.matches()) out = q; }
            inner.merge(in == null ? "game: " + (x.s.length == 0 ? "?" : x.s[0].getClassName() + "." + x.s[0].getMethodName()) : in, 1, Integer::sum); outer.merge(out == null ? "the game" : out, 1, Integer::sum);
        }
        log("  in slow frames: " + all + " samples, " + gap / 1000000 + " ms in which not even the sampler ran (a pause of all threads)");
        top("SLOW INSIDE", inner, Math.max(all, 1), 22); top("SLOW FROM", outer, Math.max(all, 1), 22);
    }
    private static void slow() {
        shader(true); window(480, 270); shop(); sleep(20000);
        log("java options " + java.lang.management.ManagementFactory.getRuntimeMXBean().getInputArguments().stream().filter(a -> a.contains("GC") || a.contains("Xm")).toList());
        if (System.getProperty("nexustest.part", "").equals("fly")) slowFrames("workshop", 20);
        else for (int i = 0; i < 4; i++) {
            boolean kept = i % 2 == 1; run(() -> { try { Class.forName("dev.convergence.shaderfixes.PackStacks").getField("on").setBoolean(null, kept); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
            slowFrames("workshop, mob faces " + (kept ? "kept" : "looked up again"), 15);
        }
        srv(p -> p.teleportTo(p.serverLevel(), home.getX() + .5, home.getY() + 22, home.getZ() + 20.5, 90, 12)); sleep(5000);
        run(() -> { mc.player.getAbilities().setFlyingSpeed(.1f); mc.options.keyUp.setDown(true); }); // on through new land
        slowFrames("flying over new land", 25); slowFrames("flying on", 25);
        run(() -> { mc.options.keyUp.setDown(false); mc.player.getAbilities().setFlyingSpeed(.05f); });
        check("measured", true);
    }

    static double measure(String name, int seconds) {
        var l = new ArrayList<double[]>();
        sleep(1500); run(() -> into = l); sleep(seconds * 1000L); run(() -> into = null);
        double[] f = l.stream().mapToDouble(x -> x[0]).sorted().toArray(), g = l.stream().mapToDouble(x -> x[1]).sorted().toArray();
        if (f.length < 20) { log("COST " + name + ": only " + f.length + " frames"); return 0; }
        log("COST %-44s frames %5d  mean %6.2f ms = %4.0f fps  median %6.2f  p99 %6.2f  worst %6.1f  card %6.2f".formatted(name, f.length, Arrays.stream(f).average().orElse(0), 1000 / Arrays.stream(f).average().orElse(1),
                f[f.length / 2], f[(int) (f.length * .99)], f[f.length - 1], g[g.length / 2]));
        median = f[f.length / 2]; return g[g.length / 2];
    }
    /** Milliseconds between frames in the last measurement, the middle value. */
    static double median;

    static void window(int w, int h) { run(() -> mc.getWindow().setWindowed(w, h)); sleep(2500); log("window " + client(() -> mc.getWindow().getWidth() + "x" + mc.getWindow().getHeight())); }
    private static void shader(boolean on) { run(() -> { try { Iris.getIrisConfig().setShadersEnabled(on); Iris.getIrisConfig().save(); Iris.reload(); timers(); } catch (java.io.IOException e) { throw new RuntimeException(e); } }); sleep(5000); }
    private static void command(ServerPlayer p, String c) { p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), c); }

    private static BlockPos home;

    private static void world() {
        run(() -> {
            GameRules r = new GameRules();
            r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null); r.getRule(GameRules.RULE_DAYLIGHT).set(false, null); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            mc.options.framerateLimit().set(260); mc.options.enableVsync().set(false); mc.options.renderDistance().set(Integer.getInteger("nexustest.rd", 12)); mc.options.simulationDistance().set(6);
            mc.createWorldOpenFlows().createFreshLevel(WORLD, new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.HARD, true, r, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(20261227L, true, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen);
        });
        inWorld("world made");
        close();
        srv(p -> { command(p, "time set 3000"); command(p, "weather clear 1000000"); p.setInvulnerable(true); });
        long same = System.currentTimeMillis(), end = same + 240000; int n = -1;
        while (System.currentTimeMillis() - same < 8000 && System.currentTimeMillis() < end) {
            int c = client(() -> mc.level.getChunkSource().getLoadedChunksCount());
            if (c != n) { n = c; same = System.currentTimeMillis(); }
            sleep(500);
        }
        log("chunks " + n + ", sections drawn " + client(() -> mc.levelRenderer.getSectionStatistics()));
        srv(p -> {
            home = p.serverLevel().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, p.blockPosition());
            var b = home.above(12); // a workshop on a platform: machines, chests, animals
            command(p, "fill %d %d %d %d %d %d minecraft:spruce_planks".formatted(b.getX() - 12, b.getY() - 1, b.getZ() - 24, b.getX() + 12, b.getY() - 1, b.getZ() + 2));
            for (int i = 0; i < 100; i++) {
                int x = b.getX() - 10 + i % 10 * 2, y = b.getY(), z = b.getZ() - 22 + i / 10 * 2;
                String[] kinds = {"create:creative_motor[facing=up]", "minecraft:chest", "create:depot", "minecraft:barrel", "create:item_vault", "minecraft:lantern"};
                command(p, "setblock %d %d %d %s".formatted(x, y, z, kinds[i % kinds.length]));
                if (i % kinds.length == 0) command(p, "setblock %d %d %d create:millstone".formatted(x, y + 1, z));
            }
            for (int i = 0; i < 60; i++) command(p, "summon minecraft:%s %d %d %d {NoAI:1b}".formatted(List.of("cow", "sheep", "chicken", "villager").get(i % 4), b.getX() - 11 + i % 12 * 2, b.getY(), b.getZ() - 23 + i / 12 * 4));
        });
        run(() -> { mc.options.hideGui = false; });
    }

    private static void ground() { srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), home.getX() + .5, home.getY() + 22, home.getZ() + 20.5, 35, 12); }); sleep(4000); }
    private static void shop() { srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), home.getX() + .5, home.getY() + 15, home.getZ() + 6.5, 180, 22); }); sleep(4000); }

    static void main() throws Exception {
        world(); hooks();
        String part = System.getProperty("nexustest.part", "");
        if (part.startsWith("opts")) { options(part); return; }
        if (part.equals("fast")) { fast(); return; }
        if (part.equals("slow") || part.equals("fly")) { slow(); return; }
        sleep(15000); // chunks are built and the compiler has seen the code
        for (boolean on : new boolean[] {true, false}) {
            shader(on); String s = on ? "shader" : "no shader";
            window(480, 270); shop(); sleep(6000);
            profile("workshop, " + s, 25);
            measure("workshop, tiny, " + s, 8); shot("workshop_" + on);
            ground(); measure("land, tiny, " + s, 8);
            profile("land, " + s, 20);
            window(2560, 1440); measure("land, 2560x1440, " + s, 8); shot("land_" + on);
            shop(); measure("workshop, 2560x1440, " + s, 8);
        }
        check("measured", true);
    }

    // ---- models written in one piece (shaderfixes, FastModels) against corner by corner ----
    private static void fastModels(boolean on) {
        try {
            Class.forName("dev.convergence.shaderfixes.FastModels").getField("on").setBoolean(null, on);
            Object c = Class.forName("traben.entity_model_features.EMF").getMethod("config").invoke(null); c = c.getClass().getMethod("getConfig").invoke(c);
            c.getClass().getField("sodiumFastVertexWriting").setBoolean(c, on);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    private static void face(com.mojang.blaze3d.vertex.VertexConsumer c, com.mojang.blaze3d.vertex.PoseStack p, float z) {
        float[][] v = {{0, 0, 0, 0}, {1, 0, .5f, 0}, {1, 1, .5f, .25f}, {0, 1, 0, .25f}};
        for (float[] x : v) c.addVertex(p.last(), x[0], x[1], z).setColor(0xff80c0ff).setUv(x[2], x[3]).setOverlay(0xa0000).setLight(0xf000a0).setNormal(p.last(), 0, 0, 1);
    }
    /** One buffer with faces by hand and models in turn, as its corners. */
    private static List<float[]> corners(boolean on) {
        fastModels(on);
        var out = new ArrayList<float[]>();
        try (var bytes = new com.mojang.blaze3d.vertex.ByteBufferBuilder(1 << 20)) {
            var b = new com.mojang.blaze3d.vertex.BufferBuilder(bytes, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
            var p = new com.mojang.blaze3d.vertex.PoseStack(); p.translate(3, -2, 5); p.mulPose(new org.joml.Quaternionf().rotateXYZ(.4f, 1.1f, -.3f));
            var layers = List.of(net.minecraft.client.model.geom.ModelLayers.COW, net.minecraft.client.model.geom.ModelLayers.SHEEP, net.minecraft.client.model.geom.ModelLayers.VILLAGER);
            face(b, p, 9);
            for (var l : layers) { p.translate(4, 0, 0); mc.getEntityModels().bakeLayer(l).render(p, b, 0xf000a0, 0xa0000, 0xff80c0ff); face(b, p, 7); face(b, p, 8); }
            try (var m = b.buildOrThrow()) {
                var f = m.drawState().format(); var d = m.vertexBuffer(); int size = f.getVertexSize();
                log("corner of " + size + " bytes, " + m.drawState().vertexCount() + " corners");
                for (int i = 0; i < m.drawState().vertexCount(); i++) {
                    var k = new ArrayList<Float>();
                    for (var e : f.getElements()) {
                        int at = i * size + f.getOffset(e);
                        for (int n = 0; n < e.byteSize() / (e.type().size()); n++) k.add(switch (e.type()) { case FLOAT -> d.getFloat(at + 4 * n) * 1000; case BYTE -> (float) d.get(at + n); case UBYTE -> (float) (d.get(at + n) & 255); case SHORT, USHORT -> d.getShort(at + 2 * n) * 100f; default -> (float) d.getInt(at + 4 * n); });
                    }
                    float[] a = new float[k.size()]; for (int n = 0; n < a.length; n++) a[n] = k.get(n); out.add(a);
                }
            }
        }
        return out;
    }
    private static void same(String how) {
        List<List<float[]>> two = client(() -> List.of(corners(false), corners(true)));
        var left = new ArrayList<>(two.get(1)); int missing = 0; String first = "";
        for (float[] a : two.get(0)) {
            int hit = -1; double best = 1e9; float[] near = null;
            for (int i = 0; i < left.size() && hit < 0; i++) { double w = 0; float[] b = left.get(i); for (int n = 0; n < a.length; n++) w = Math.max(w, Math.abs(a[n] - b[n])); if (w <= 2) hit = i; if (w < best) { best = w; near = b; } } // two steps of 127 in a direction, 0.002 blocks
            if (hit >= 0) left.remove(hit); else if (missing++ == 0) first = Arrays.toString(a) + " nearest " + Arrays.toString(near);
        }
        check("models in one piece are the same corners, " + how + ": " + two.get(0).size() + " and " + two.get(1).size() + ", " + missing + " without a match " + first, missing == 0 && left.isEmpty() && two.get(0).size() > 300);
    }
    private static void fast() throws Exception {
        for (boolean on : new boolean[] {true, false}) {
            shader(on); String s = on ? "shader" : "no shader"; same(s);
            window(480, 270); shop(); sleep(on ? 15000 : 6000);
            for (int i = 0; i < 6; i++) { boolean f = i % 2 == 1; run(() -> fastModels(f)); measure("workshop, " + s + (f ? ", in one piece" : ", corner by corner"), 5); }
            window(1600, 900); for (boolean f : new boolean[] {false, true}) { run(() -> fastModels(f)); sleep(2500); shot("models_" + (on ? "shader" : "plain") + (f ? "_fast" : "_slow")); }
        }
        window(480, 270); shader(true); shop(); profile("workshop, in one piece", 15);
    }

    // ---- each pass of the shader pack: Iris names them for debuggers ----
    private static final int MARKS = 256, FRAMES = 6;
    private static final int[][] MQ = new int[FRAMES][MARKS];
    private static final String[][] MN = new String[FRAMES][MARKS];
    private static final int[] MC = new int[FRAMES];
    private static boolean marking;
    private static final Map<String, double[]> PASS = new java.util.LinkedHashMap<>();

    /** Iris makes its debug state anew with each pipeline, so this goes in after each reload. */
    private static void timers() {
        try {
            var f = Class.forName("net.irisshaders.iris.gl.GLDebug").getDeclaredField("debugState"); f.setAccessible(true);
            Class<?> i = f.getType();
            f.set(null, java.lang.reflect.Proxy.newProxyInstance(i.getClassLoader(), new Class<?>[] {i}, (p, m, a) -> {
                if (marking) { if (m.getName().equals("pushGroup")) mark("> " + a[1]); else if (m.getName().equals("popGroup")) mark("<"); }
                return null;
            }));
        } catch (ReflectiveOperationException | RuntimeException e) { log("no timers: " + e); }
    }
    private static void mark(String n) {
        int f = frame % FRAMES; if (MC[f] >= MARKS) return;
        if (MQ[f][MC[f]] == 0) MQ[f][MC[f]] = GL33.glGenQueries();
        GL33.glQueryCounter(MQ[f][MC[f]], GL33.GL_TIMESTAMP); MN[f][MC[f]++] = n;
    }
    private static void collect() { // the oldest of the kept frames, just before its queries are used again
        int f = frame % FRAMES; long before = 0; String in = null;
        for (int k = 0; k < MC[f]; k++) {
            long t = GL33.glGetQueryObjecti64(MQ[f][k], GL33.GL_QUERY_RESULT); String n = MN[f][k];
            if (k > 0) { var d = PASS.computeIfAbsent(in != null ? in : "between, up to " + n, x -> new double[2]); d[0] += (t - before) / 1e6; }
            in = n.startsWith("> ") ? n.substring(2) : null; before = t;
        }
        if (MC[f] > 0) PASS.computeIfAbsent("frames", x -> new double[2])[0]++;
        MC[f] = 0;
    }
    private static void passes(String name, int seconds) {
        run(() -> { PASS.clear(); Arrays.fill(MC, 0); marking = true; }); sleep(seconds * 1000L); run(() -> marking = false); sleep(300);
        var n = new HashMap<>(PASS); double frames = n.remove("frames") == null ? 1 : PASS.get("frames")[0];
        var b = new StringBuilder("PASSES " + name + ", " + (int) frames + " frames");
        n.entrySet().stream().sorted((x, y) -> Double.compare(y.getValue()[0], x.getValue()[0])).limit(45).forEach(e -> b.append("\n    %6.3f ms  %s".formatted(e.getValue()[0] / frames, e.getKey())));
        log(b.toString());
    }

    private static void options(String part) throws Exception {
        shader(true); window(2560, 1440); ground(); sleep(10000);
        Path file = mc.gameDirectory.toPath().resolve("shaderpacks/Eclipse Convergence.zip.txt"); String saved = Files.readString(file); // Iris writes each choice into it
        String[] sets = part.split(",");
        measure("warm up", 6); passes("land, 2560x1440", 5);
        srv(p -> command(p, "time set 13500")); sleep(3000); passes("evening", 4); srv(p -> command(p, "time set 3000")); sleep(1500);
        window(480, 270); passes("land, tiny", 4); window(2560, 1440);
        for (int i = 1; i < sets.length; i++) {
            double before = measure("as it is, before " + sets[i], 5);
            var own = new HashMap<String, String>();
            String set = sets[i];
            for (String kv : set.split("\\+")) { String[] k = kv.split("="); own.put(k[0], k[1]); }
            run(() -> { Iris.getShaderPackOptionQueue().putAll(own); try { Iris.reload(); } catch (java.io.IOException e) { throw new RuntimeException(e); } });
            sleep(4000);
            double with = measure(set, 5); shot("opt_" + i);
            log("OPTION %-60s card %.2f -> %.2f ms (%+.2f)".formatted(set, before, with, with - before));
            run(() -> { try { Files.writeString(file, saved); Iris.reload(); } catch (java.io.IOException e) { throw new RuntimeException(e); } });
            sleep(4000);
        }
        check("options tried: " + (sets.length - 1), true);
    }

    private static final Pattern GAME = Pattern.compile("^(net\\.minecraft\\.|com\\.mojang\\.|java\\.|jdk\\.|sun\\.|org\\.lwjgl\\.|it\\.unimi\\.|org\\.joml\\.|net\\.neoforged\\.|com\\.google\\.|dev\\.convergence\\.nexustest\\.|\\$|cpw\\.).*");
    private static final Pattern MIXED = Pattern.compile("^(?:handler|modify\\w*|wrap\\w*|redirect|localvar|constant|args|mixinextras)\\$\\w+?\\$(\\w+?)\\$.*");

    private static void profile(String name, int seconds) throws Exception {
        Path file = Files.createTempFile("frames", ".jfr");
        try (var r = new Recording()) {
            r.enable("jdk.ExecutionSample").withPeriod(Duration.ofMillis(10)); r.enable("jdk.NativeMethodSample").withPeriod(Duration.ofMillis(20));
            r.start(); sleep(seconds * 1000L); r.stop(); r.dump(file);
        }
        var by = new HashMap<String, Integer>(); var self = new HashMap<String, Integer>(); var with = new HashMap<String, Integer>(); int[] n = {0, 0};
        try (var f = new RecordingFile(file)) {
            while (f.hasMoreEvents()) {
                RecordedEvent e = f.readEvent(); if (e.getStackTrace() == null) continue;
                var t = e.getThread("sampledThread"); if (t == null || !"Render thread".equals(t.getJavaName())) continue;
                int w = e.getEventType().getName().equals("jdk.NativeMethodSample") ? 2 : 1; n[w - 1] += w; // the native clock ticks half as often
                List<RecordedFrame> s = e.getStackTrace().getFrames(); String owner = null; var seen = new HashSet<String>();
                for (int i = 0; i < s.size(); i++) {
                    String c = s.get(i).getMethod().getType().getName(), m = s.get(i).getMethod().getName(), full = c.replaceAll("^.*\\.(?=[^.]+\\.[^.]+$)", "") + "." + m;
                    if (i == 0) self.merge(c + "." + m + (w == 2 ? " (native)" : ""), w, Integer::sum);
                    if (seen.add(full)) with.merge(full, w, Integer::sum);
                    if (owner == null) { var x = MIXED.matcher(m); if (x.matches()) owner = "mixin of " + x.group(1); else if (!GAME.matcher(c).matches()) { String[] q = c.split("\\."); owner = String.join(".", Arrays.copyOf(q, Math.min(3, q.length - 1))); } }
                }
                by.merge(owner == null ? "the game itself" : owner, w, Integer::sum);
            }
        }
        Files.deleteIfExists(file);
        double all = n[0] + n[1]; log("PROFILE " + name + ": " + n[0] + " samples in Java, " + n[1] + " in native code");
        top("BYMOD", by, all, 45); top("SELF", self, all, 40); top("WITH", with, all, 170);
    }
    private static void top(String tag, Map<String, Integer> m, double all, int n) {
        var b = new StringBuilder(tag);
        m.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(n).forEach(e -> b.append("\n    %5.1f%% %s".formatted(100 * e.getValue() / all, e.getKey())));
        log(b.toString());
    }
}
