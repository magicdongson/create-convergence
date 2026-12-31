package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The part "looks" of Vista: the effects that Living Horizons draws itself when no shader pack is on, all off and all on in one game, and
 * that they change nothing while a shader pack is on.
 */
final class VistaLooks {
    static final List<String> OWN = List.of("sunShading", "sunShadows", "cloudShadows", "contactShadows", "lightShafts", "waterCaustics", "sunGlitter", "snowGlitter", "moonGlitter", "aerialPerspective", "colorGrading");

    static void set(boolean on, List<String> names) {
        run(() -> { try {
            Object c = Class.forName("dev.thekryzzz.livinghorizons.config.LivingHorizonsConfig").getMethod("get").invoke(null);
            for (String n : names) c.getClass().getField(n).setBoolean(c, on);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        sleep(1200);
    }

    static void looks() throws Exception {
        Light.shaders(false); VistaScene.packs(""); VistaScene.shine(false);
        BlockPos q = null;
        for (String b : List.of("minecraft:plains", "minecraft:forest", "minecraft:beach")) {
            var f = server(p -> p.server.overworld().findClosestBiome3d(h -> h.is(ResourceLocation.parse(b)), new BlockPos(0, 70, 0), 3200, 32, 64));
            if (f != null) { q = f.getFirst(); log("looks at " + b + " " + q.toShortString()); break; }
        }
        BlockPos at = q; Vista.at(at.getX() + .5, 140, at.getZ() + .5, 30, 20); sleep(6000);
        int top = server(p -> p.server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ()));
        for (String t : List.of("1000", "6000", "12300", "18000")) {
            Looks.cmd("time set " + t); Vista.at(at.getX() + .5, top + 12, at.getZ() + .5, 30, 15);
            for (boolean on : new boolean[] {false, true}) { set(on, OWN); sleep(1500); shot("looks_" + t + (on ? "_on" : "_off")); if (t.equals("6000")) Vista.cost("looks_" + (on ? "on" : "off")); }
        }
        // what each one costs alone
        Looks.cmd("time set 6000"); set(false, OWN); sleep(1000);
        for (String n : OWN) { set(true, List.of(n)); Vista.cost("looks_only_" + n); set(false, List.of(n)); }
        if (Vista.SHADERS) {
            Light.shaders(true); Looks.cmd("time set 6000"); Vista.at(at.getX() + .5, top + 12, at.getZ() + .5, 30, 15); sleep(6000);
            double off = Vista.cost("looks_shader_off"); shot("looks_shader_off"); set(true, OWN); double on = Vista.cost("looks_shader_on"); shot("looks_shader_on");
            check("with a shader pack Living Horizons' own light costs nothing: %.2f and %.2f ms".formatted(off, on), on < off * 1.05 + .1);
            Light.shaders(false); sleep(2000); shot("looks_back"); set(false, OWN);
        }
    }

    private static void voxy(String method) { run(() -> { try { Class.forName("me.cortex.voxy.client.core.IGetVoxyRenderSystem").getMethod(method).invoke(mc.levelRenderer); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
    /** The part "line": the deep sea from above without a shader pack, and the same without Living Horizons and without Voxy: who draws the near water twice? */
    static void line() throws Exception {
        Light.shaders(false); Looks.cmd("time set 5000"); BlockPos q = Vista.sea(); double x = q.getX() + .5, z = q.getZ() + .5;
        run(() -> { mc.options.renderDistance().set(12); mc.options.broadcastOptions(); }); Vista.at(x, 100, z, 45, 25); sleep(25000);
        run(() -> { mc.options.renderDistance().set(6); mc.options.broadcastOptions(); }); sleep(6000);
        for (String s : List.of("all", "no_horizons", "no_voxy", "nothing_below")) {
            if (s.equals("no_horizons")) set(false, List.of("enabled"));
            if (s.equals("no_voxy")) voxy("voxy$shutdownRenderer");
            if (s.equals("nothing_below")) { voxy("voxy$createRenderer"); set(true, List.of("enabled")); Looks.cmd("fill %d 20 %d %d 61 %d air".formatted((int) x - 6, (int) z - 6, (int) x + 6, (int) z + 6)); }
            run(() -> mc.levelRenderer.allChanged()); sleep(8000);
            Vista.at(x, 98, z, 45, 25); sleep(3000); shot("line_" + s);
            Vista.at(x, 75, z, 45, 90); sleep(3000); shot("line_" + s + "_down");
            try (com.mojang.blaze3d.platform.NativeImage i = Vista.picture()) { log("LINE %-14s straight down %s".formatted(s, Vista.hex(Vista.mean(i, 600, 320, 680, 400)))); }
        }
    }

    /** The part "lod": a wall of ores in the open, 72 blocks off, drawn by the game and then, with a short view distance, by Voxy. */
    static void lod() throws Exception {
        String[] ores = {"iron_ore", "gold_ore", "redstone_ore", "lapis_ore", "diamond_ore", "emerald_ore"}; int x = 1208, z = 1208, y = 180;
        run(() -> { mc.options.renderDistance().set(8); mc.options.broadcastOptions(); }); Vista.at(x + .5, y, z + .5, 0, 0); sleep(15000);
        Looks.cmd("fill %d %d %d %d %d %d stone".formatted(x - 6, y - 4, z + 72, x + 6, y + 6, z + 72));
        for (int i = 0; i < 6; i++) { int a = x - 5 + i % 3 * 4, b = y - 2 + i / 3 * 4; Looks.cmd("fill %d %d %d %d %d %d %s".formatted(a, b, z + 72, a + 1, b + 1, z + 72, ores[i])); }
        sleep(4000);
        for (boolean far : new boolean[] {false, true}) {
            if (far) { run(() -> { mc.options.renderDistance().set(8); mc.options.broadcastOptions(); }); Vista.at(x + .5, y, z + 200.5, 0, 0); sleep(8000); run(() -> { mc.options.renderDistance().set(2); mc.options.broadcastOptions(); }); Vista.at(x + .5, y, z + .5, 0, 0); sleep(12000); }
            else Vista.at(x + .5, y, z + .5, 0, 0);
            for (boolean on : Vista.SHADERS ? new boolean[] {false, true} : new boolean[] {false}) {
                Light.shaders(on);
                for (String t : List.of("6000", "18000")) {
                    Looks.cmd("time set " + t); sleep(on ? 6000 : 2500); String n = "lod_" + (far ? "voxy" : "game") + (on ? "_shader_" : "_plain_") + t; shot(n);
                    try (com.mojang.blaze3d.platform.NativeImage i = Vista.picture()) { int w = 47, u = i.getWidth() / 2, v = i.getHeight() / 2; log("LOD %-26s wall %s".formatted(n, Vista.hex(Vista.mean(i, u - w, v - w, u + w, v + w)))); }
                }
            }
        }
        run(() -> { mc.options.renderDistance().set(8); mc.options.broadcastOptions(); });
    }
}
