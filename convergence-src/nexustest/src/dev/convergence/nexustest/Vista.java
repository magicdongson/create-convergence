package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.opengl.GL33;

/**
 * Light and distance: how well an ore stands out from its rock near and far, in the dark, by torchlight and in shade; the sea from above,
 * from below and while the eye goes under; far land on Diorama's map. With the shader pack of the run and without one.
 * -Dnexustest.part is a list of: ores glow lod water pool looks line scene extras map mapdims mapbare mapshader heap (ores, water and map by default; one each run, a run ends after 600 seconds). -Dnexustest.quick=true leaves the shader out.
 */
final class Vista {
    private static final int X = 1200, Z = 1200, LONG = 100;
    /** Deep in the rock, where no light of the sky ever was; the pool is built high in the air instead. */
    private static int Y = -50;
    private static final String[] ORES = {"iron_ore", "gold_ore", "copper_ore", "redstone_ore", "lapis_ore", "diamond_ore", "emerald_ore", "coal_ore", "deepslate_iron_ore", "deepslate_diamond_ore"};
    static final boolean SHADERS = !new java.io.File(mc.gameDirectory, "shaderpacks").exists() ? false : !Boolean.getBoolean("nexustest.quick");

    static void main() throws Exception {
        String part = System.getProperty("nexustest.part", "");
        List<String> parts = part.isEmpty() ? List.of("ores", "water", "map") : List.of(part.split(","));
        world();
        for (String s : parts) try {
            log("part " + s); heap("before " + s);
            switch (s) { case "heap" -> reloads(); case "ores" -> ores(false, true); case "glow" -> ores(true); case "lod" -> VistaLooks.lod(); case "water" -> water(); case "pool" -> pool(); case "looks" -> VistaLooks.looks(); case "scene" -> VistaScene.scene(); case "extras" -> VistaScene.extras(); case "line" -> VistaLooks.line(); case "map" -> VistaMap.map(); case "mapdims" -> VistaMap.dims(); case "mapbare" -> VistaMap.bare(); case "mapshader" -> VistaMap.shader(); default -> check("no part " + s, false); }
        } catch (Throwable t) { check(s + ": " + t, false); t.printStackTrace(); }
        heap("at the end");
    }

    /** What is still held after a full clean-up; a leak grows here with every step, a short rush does not. */
    static double heap(String when) {
        for (int i = 0; i < 2; i++) { System.gc(); sleep(500); }
        var m = java.lang.management.ManagementFactory.getMemoryMXBean();
        double h = m.getHeapMemoryUsage().getUsed() / 1048576.0;
        log("HEAP %-32s %6.0f MB held, others %5.0f MB".formatted(when, h, m.getNonHeapMemoryUsage().getUsed() / 1048576.0));
        return h;
    }
    /** Reloads everything three times and the shader pack four times in one place, and takes twenty pictures. */
    private static void reloads() throws Exception {
        at(X + .5, 120, Z + .5, 0, 20); sleep(5000); double first = 0, last = 0;
        for (int i = 0; i < 4; i++) { if (i > 0) reload(); sleep(5000); last = heap("after full reload " + i); if (i == 1) first = last; }
        check("full reloads leave nothing behind: %.0f MB after the first, %.0f MB after the third".formatted(first, last), last < first + 200);
        first = last; for (int i = 0; i < 4; i++) { Light.shaders(i % 2 == 1); sleep(4000); last = heap("after shader change " + (i + 1)); }
        check("shader changes leave nothing behind: %.0f and %.0f MB".formatted(first, last), last < first + 200);
        first = last; for (int i = 0; i < 20; i++) try (NativeImage p = picture()) { mean(p, 0, 0, 64, 64); }
        last = heap("after 20 pictures"); check("pictures leave nothing behind: %.0f and %.0f MB".formatted(first, last), last < first + 200);
    }
    private static void reload() throws Exception {
        long t = System.currentTimeMillis(); client(() -> mc.reloadResourcePacks()).get(300, java.util.concurrent.TimeUnit.SECONDS);
        log("RELOAD %.1f s, up to %d MB of heap in use now".formatted((System.currentTimeMillis() - t) / 1000.0, (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) >> 20));
    }

    static void world() {
        run(() -> mc.createWorldOpenFlows().createFreshLevel(WORLD, new net.minecraft.world.level.LevelSettings(WORLD, GameType.CREATIVE, false, net.minecraft.world.Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(), net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
            new net.minecraft.world.level.levelgen.WorldOptions(1, false, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen));
        inWorld("world created");
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); p.getAbilities().flying = true; p.onUpdateAbilities(); });
        for (String c : List.of("gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "weather clear 1000000", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "gamerule randomTickSpeed 0", "gamerule commandModificationBlockLimit 2000000", "time set 5000")) Looks.cmd(c);
        run(() -> { mc.options.hideGui = true; mc.options.fov().set(70); mc.options.fovEffectScale().set(0.0); mc.options.bobView().set(false); mc.options.renderDistance().set(8); mc.options.broadcastOptions(); mc.options.framerateLimit().set(260); mc.options.enableVsync().set(false); mc.getToasts().clear(); });
        run(() -> { GL33.glGenQueries(A); GL33.glGenQueries(B); });
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, e -> {
            int i = frame % 16;
            var l = into;
            if (frame >= 16 && l != null) l.add((GL33.glGetQueryObjecti64(B[i], GL33.GL_QUERY_RESULT) - GL33.glGetQueryObjecti64(A[i], GL33.GL_QUERY_RESULT)) / 1e6);
            GL33.glQueryCounter(A[i], GL33.GL_TIMESTAMP);
        });
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class, e -> GL33.glQueryCounter(B[frame++ % 16], GL33.GL_TIMESTAMP));
    }

    // ---- what a frame costs the card ----
    private static final int[] A = new int[16], B = new int[16];
    private static int frame;
    private static volatile List<Double> into;
    static double cost(String name) {
        var l = java.util.Collections.synchronizedList(new ArrayList<Double>());
        run(() -> into = l); sleep(3000); run(() -> into = null);
        double[] g = l.stream().mapToDouble(x -> x).sorted().toArray();
        double m = g.length == 0 ? 0 : g[g.length / 2];
        log("CARD %-40s %6.2f ms, %d frames".formatted(name, m, g.length));
        return m;
    }

    static void at(double x, double y, double z, float yaw, float pitch) {
        srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.server.overworld(), x, y, z, yaw, pitch); });
        sleep(500);
        run(() -> { mc.player.getAbilities().flying = true; mc.player.setDeltaMovement(0, 0, 0); mc.player.setYRot(yaw); mc.player.setXRot(pitch); mc.options.hideGui = true; mc.getToasts().clear(); });
        until(() -> mc.levelRenderer.hasRenderedAllSections(), 30000);
        sleep(700);
    }
    private static void fill(int x0, int y0, int z0, int x1, int y1, int z1, String s) {
        BlockState b = Light.state(s);
        srv(p -> { for (BlockPos q : BlockPos.betweenClosed(X + x0, Y + y0, Z + z0, X + x1, Y + y1, Z + z1)) p.server.overworld().setBlock(q, b, 2 | 16); });
    }
    static NativeImage picture() { return client(() -> Screenshot.takeScreenshot(mc.getMainRenderTarget())); }

    // ---- colours ----
    private static double lin(int v) { double c = v / 255.0; return c <= .04045 ? c / 12.92 : Math.pow((c + .055) / 1.055, 2.4); }
    /** Oklab: distances in it are about what an eye tells apart; 0.02 is just seen, 0.05 is plain. */
    static double[] lab(double r, double g, double b) {
        double l = Math.cbrt(.4122 * r + .5363 * g + .0515 * b), m = Math.cbrt(.2119 * r + .6807 * g + .1074 * b), s = Math.cbrt(.0883 * r + .2817 * g + .63 * b);
        return new double[] {.2105 * l + .7936 * m - .0041 * s, 1.978 * l - 2.4286 * m + .4506 * s, .0259 * l + .7828 * m - .8087 * s};
    }
    static double[] mean(NativeImage i, int x0, int y0, int x1, int y1) {
        double[] s = new double[3]; int n = 0;
        for (int x = Math.max(0, x0); x < Math.min(i.getWidth(), x1); x++) for (int y = Math.max(0, y0); y < Math.min(i.getHeight(), y1); y++) { int c = i.getPixelRGBA(x, y); for (int k = 0; k < 3; k++) s[k] += lin(c >> 8 * k & 255); n++; }
        for (int k = 0; k < 3; k++) s[k] /= Math.max(1, n);
        return s;
    }
    static double apart(double[] a, double[] b) { double[] x = lab(a[0], a[1], a[2]), y = lab(b[0], b[1], b[2]); return Math.sqrt((x[0] - y[0]) * (x[0] - y[0]) + (x[1] - y[1]) * (x[1] - y[1]) + (x[2] - y[2]) * (x[2] - y[2])); }
    static String hex(double[] c) { int v = 0; for (int k = 0; k < 3; k++) { double s = c[k] <= .0031308 ? 12.92 * c[k] : 1.055 * Math.pow(c[k], 1 / 2.4) - .055; v = v << 8 | (int) Math.round(255 * Math.min(1, s)); } return "%06x".formatted(v); }

    // ---- ores ----
    /** The square on the screen of the block at this place of the wall, half its size. */
    private static double[] face(NativeImage i, int bx, int by) {
        var c = mc.gameRenderer.getMainCamera();
        var v = new org.joml.Vector3f((float) (X + bx + .5 - c.getPosition().x), (float) (Y + by + .5 - c.getPosition().y), (float) (Z + LONG - c.getPosition().z)).rotate(c.rotation().conjugate(new org.joml.Quaternionf()));
        double f = i.getHeight() / 2.0 / Math.tan(Math.toRadians(70) / 2);
        double px = i.getWidth() / 2.0 + v.x / -v.z * f, py = i.getHeight() / 2.0 - v.y / -v.z * f, r = Math.max(1, f / -v.z * .42);
        return new double[] {px - r, py - r, px + r, py + r};
    }
    private static double[] colour(NativeImage i, int bx, int by) { double[] q = face(i, bx, by); return mean(i, (int) Math.round(q[0]), (int) Math.round(q[1]), (int) Math.round(q[2]), (int) Math.round(q[3])); }
    private static void tunnel(String light) {
        fill(-8, -1, 0, 8, 9, LONG, "minecraft:stone"); fill(-7, 0, 0, 7, 8, LONG - 1, "minecraft:air"); fill(-7, 0, 0, 7, 8, 0, "minecraft:stone");
        for (int k = 0; k < ORES.length; k++) {
            int x = -4 + k % 5 * 2, y = 2 + k / 5 * 3;
            if (k >= 5) fill(x, y - 1, LONG, x + 1, y + 1, LONG, k >= 8 ? "minecraft:deepslate" : "minecraft:stone");
            fill(x, y, LONG, x, y, LONG, "minecraft:" + ORES[k]);
        }
        if (light.equals("torch")) for (int x : new int[] {-7, 7}) fill(x, 4, LONG - 9, x, 4, LONG - 9, "minecraft:wall_torch[facing=" + (x < 0 ? "east" : "west") + "]");
        if (light.equals("dim")) for (int z = 4; z < LONG; z += 6) for (int x : new int[] {-6, 0, 6}) fill(x, 8, z, x, 8, z, "minecraft:light[level=12]");
    }
    /** The old way and the new one in the same game, from the same places. */
    private static void ores(boolean... ways) throws Exception {
        Looks.cmd("time set 6000");
        var on = Class.forName("dev.convergence.packpolish.OreMips").getDeclaredField("on"); on.setAccessible(true);
        for (boolean now : ways) {
            on.setBoolean(null, now);
            reload(); sleep(2000); heap("after the ore pictures were made new");
            for (String light : List.of("dark", "dim")) {
                at(X + .5, Y + 3, Z + LONG - 6, 0, 0); tunnel(light); sleep(2000);
                boolean dark = light.equals("dark");
                until(() -> { int l = mc.level.getMaxLocalRawBrightness(new BlockPos(X, Y + 3, Z + LONG - 1)); return dark ? l == 0 : l > 0 && l < 6; }, 20000);
                int l = client(() -> mc.level.getMaxLocalRawBrightness(new BlockPos(X, Y + 3, Z + LONG - 1)));
                check("the light at the wall is right for " + light + ": " + l, dark ? l == 0 : l > 0 && l < 6);
                for (boolean shader : SHADERS ? new boolean[] {false, true} : new boolean[] {false}) { Light.shaders(shader); wall(light, shader, now); }
            }
        }
    }
    private static void wall(String light, boolean shader, boolean now) throws Exception {
        double near = 0;
        for (int far : new int[] {5, 24, 48, 90}) {
            at(X + .5, Y + 2.78, Z + LONG - far, 0, 0); sleep(shader ? 3000 : 600);
            String n = "ores_" + light + (shader ? "_shader" : "_plain") + (now ? "_new_" : "_old_") + far;
            shot(n);
            StringBuilder s = new StringBuilder(); double sum = 0; int holes = 0;
            try (NativeImage i = picture()) {
                for (int k = 0; k < ORES.length; k++) {
                    int x = -4 + k % 5 * 2, y = 2 + k / 5 * 3;
                    double[] ore = colour(i, x, y), rock = colour(i, x + 1, y); double d = apart(ore, rock); sum += d; if (k != 7 && lab(ore[0], ore[1], ore[2])[0] < lab(rock[0], rock[1], rock[2])[0] - .01) holes++;   // coal is darker than rock
                    s.append(" %s %.3f %s/%s".formatted(ORES[k].replace("deepslate", "d").replace("_ore", ""), d, hex(ore), hex(rock)));
                }
            }
            if (shader) check("%s: no ore is a dark hole in the haze".formatted(n), holes == 0);
            log("ORES %-26s mean %.3f |%s".formatted(n, sum / ORES.length, s));
            if (far == 5) near = sum;
            if (now && far <= 48 && far > 5) check("%s: the ores stand out at least 0.55 times as much as from 5 blocks: %.3f of %.3f".formatted(n, sum / ORES.length, near / ORES.length), sum > near * .55);
        }
    }

    // ---- water ----
    private static String rows(NativeImage i) { StringBuilder s = new StringBuilder(); int h = i.getHeight(), w = i.getWidth(); for (int k = 0; k < 8; k++) s.append(' ').append(hex(mean(i, w / 4, h * k / 8, w * 3 / 4, h * (k + 1) / 8))); return s.toString(); }
    static BlockPos sea() {
        for (String b : List.of("minecraft:deep_ocean", "minecraft:deep_lukewarm_ocean", "minecraft:ocean", "minecraft:lukewarm_ocean")) {
            var f = server(p -> p.server.overworld().findClosestBiome3d(h -> h.is(ResourceLocation.parse(b)), new BlockPos(0, 60, 0), 6400, 64, 64));
            if (f != null) return f.getFirst();
        }
        return new BlockPos(0, 60, 0);
    }
    /** Water over a white floor, from above: is it drawn once or twice? Ashen's water covers three quarters, two layers cover 94 of 100. */
    private static void pool() throws Exception {
        Y = 200; Light.shaders(false); Looks.cmd("time set 6000");
        at(X + .5, Y + 8, Z + .5, 0, 90);
        fill(-12, -1, -12, 12, -1, 12, "minecraft:white_concrete"); fill(-12, 0, -12, 12, 0, 12, "minecraft:white_concrete"); fill(-11, 0, -11, 11, 0, 11, "minecraft:water");
        sleep(2500); shot("pool_water"); double[] wet, dry;
        try (NativeImage i = picture()) { wet = mean(i, 540, 260, 740, 460); }
        fill(-11, 0, -11, 11, 0, 11, "minecraft:air"); sleep(2500); shot("pool_floor");
        try (NativeImage i = picture()) { dry = mean(i, 540, 260, 740, 460); }
        Y = -50; int tint = client(() -> net.minecraft.client.renderer.BiomeColors.getAverageWaterColor(mc.level, mc.player.blockPosition()));
        log("POOL water %s floor %s tint %06x".formatted(hex(wet), hex(dry), tint));
    }
    private static void water() throws Exception {
        Looks.cmd("time set 5000");
        BlockPos q = sea(); double x = q.getX() + .5, z = q.getZ() + .5;
        log("sea at " + q.toShortString());
        // Voxy keeps the land that was near once: a wide view first, then a short one
        run(() -> { mc.options.renderDistance().set(14); mc.options.broadcastOptions(); });
        at(x, 100, z, 45, 25); sleep(25000);
        run(() -> { mc.options.renderDistance().set(6); mc.options.broadcastOptions(); }); sleep(5000);
        double eye = 1.62;
        for (boolean on : SHADERS ? new boolean[] {false, true} : new boolean[] {false}) {
            Light.shaders(on); String k = on ? "_shader" : "_plain";
            Object[][] looks = {{"high", 100.0, 25f}, {"low", 65.5, 15f}, {"skim", 63.6, 4f}, {"under", 62.0, 0f}, {"deep", 52.0, 0f}, {"up", 55.0, -60f}, {"down", 58.0, 60f}};
            for (Object[] l : looks) {
                at(x, (double) l[1] - eye, z, 45, (float) l[2]); sleep(on ? 3500 : 2000);
                shot("water_" + l[0] + k);
                try (NativeImage i = picture()) { log("WATER %-20s rows%s".formatted(l[0] + k, rows(i))); }
                if (l[0].equals("low") || l[0].equals("deep")) cost("water_" + l[0] + k);
            }
            // the eye goes under: the picture may change once, at the surface, and not flash
            double[] was = null; double most = 0; StringBuilder s = new StringBuilder();
            for (double h = 63.3; h > 62.2; h -= .1) {
                at(x, h - eye, z, 45, 10); sleep(900);
                try (NativeImage i = picture()) { double[] c = mean(i, 0, i.getHeight() / 2, i.getWidth(), i.getHeight()); s.append(" %.1f:%s/%.3f".formatted(h, hex(c), was == null ? 0 : apart(c, was))); if (was != null) most = Math.max(most, apart(c, was)); was = c; }
            }
            log("DIVE" + k + s);
            check("going under changes the picture without a jump%s: largest step %.3f".formatted(k, most), most < .2);
            for (String t : List.of("13000", "18000")) { Looks.cmd("time set " + t); at(x, 65.5 - eye, z, 45, 15); sleep(on ? 6000 : 1500); shot("water_low_" + t + k); at(x, 55 - eye, z, 45, 0); sleep(on ? 5000 : 1500); shot("water_deep_" + t + k); }
            Looks.cmd("time set 5000");
        }
        run(() -> { mc.options.renderDistance().set(8); mc.options.broadcastOptions(); });
    }
}
