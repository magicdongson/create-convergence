package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.duffopuffo.weatherglass.client.FogCover;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.lwjgl.glfw.GLFW;

import java.io.File;

/** With a shader pack that draws smaller and enlarges: pixels that change from frame to frame while nothing moves, at the edges of the
 *  picture and on fogged windows. The window sizes include ones that three quarters does not divide. */
final class Flicker {
    private static final int FRAMES = 24;
    private static BlockPos o;

    private static void look(double x, double y, double z, float yaw, float pitch) {
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch));
        sleep(2500);
    }

    /** How far each pixel's brightest channel swings over the frames, 0 to 255. */
    private static int[][] swing(String name) throws Exception {
        int[][][] low = {null}, high = {null};
        int[] first = null; int most = 0;
        for (int f = 0; f < FRAMES; f++) {
            NativeImage[] shot = {null};
            run(() -> shot[0] = Screenshot.takeScreenshot(mc.getMainRenderTarget()));
            NativeImage i = shot[0];
            int w = i.getWidth(), h = i.getHeight();
            if (low[0] == null) { low[0] = new int[h][w * 3]; high[0] = new int[h][w * 3]; for (int[] r : low[0]) java.util.Arrays.fill(r, 255); i.writeToFile(new File(mc.gameDirectory, "screenshots/" + name + ".png")); }
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int c = i.getPixelRGBA(x, y);
                for (int k = 0; k < 3; k++) { int v = c >> (8 * k) & 255; low[0][y][x * 3 + k] = Math.min(low[0][y][x * 3 + k], v); high[0][y][x * 3 + k] = Math.max(high[0][y][x * 3 + k], v); }
            }
            // the frame furthest from the first one, to see what came into the picture
            int[] now = i.getPixelsRGBA();
            if (first == null) first = now;
            int far = 0;
            for (int k = 0; k < now.length; k++) if (Math.abs((now[k] >> 8 & 255) - (first[k] >> 8 & 255)) > 40) far++;
            if (far > most) { most = far; i.writeToFile(new File(mc.gameDirectory, "screenshots/" + name + "_far.png")); log(name + " frame " + f + ": " + far + " pixels away from the first"); }
            i.close();
            sleep(45);
        }
        int h = low[0].length, w = low[0][0].length / 3;
        int[][] out = new int[h][w];
        NativeImage map = new NativeImage(w, h, false);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int m = 0, c = 0xFF000000;
            for (int k = 0; k < 3; k++) { int d = high[0][y][x * 3 + k] - low[0][y][x * 3 + k]; m = Math.max(m, d); c |= Math.min(255, d * 4) << (8 * k); }
            out[y][x] = m; map.setPixelRGBA(x, y, c);
        }
        map.writeToFile(new File(mc.gameDirectory, "screenshots/" + name + "_swing.png"));
        map.close();
        return out;
    }

    /** Per cent of the picture that swings with the second and stands still with the first. */
    private static double newly(int[][] still, int[][] now) { long n = 0; for (int y = 0; y < now.length; y++) for (int x = 0; x < now[0].length; x++) if (now[y][x] > 24 && still[y][x] <= 12) n++; return 100.0 * n / (now.length * now[0].length); }
    /** No breath, snow or leaves: they come and go by themselves. */
    private static void hush(net.neoforged.neoforge.client.event.RenderLevelStageEvent e) {
        if (e.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_SKY) mc.particleEngine.setLevel(mc.level);
    }

    private static double mean(int[][] s, int y0, int y1) { long n = 0; for (int y = y0; y < y1; y++) for (int v : s[y]) n += v; return n / (double) ((y1 - y0) * s[0].length); }
    private static double loud(int[][] s) { long n = 0; for (int[] r : s) for (int v : r) if (v > 24) n++; return 100.0 * n / (s.length * s[0].length); }

    private static void size(int w, int h) { run(() -> GLFW.glfwSetWindowSize(mc.getWindow().getWindow(), w, h)); sleep(4000); }

    /** -Dnexustest.part=depth: distances in one column of the depth that late drawings see, frame by frame. */
    private static int probe;
    private static void depth(net.neoforged.neoforge.client.event.RenderLevelStageEvent e) {
        if (probe <= 0 || e.getStage() != net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        probe--;
        try { Class.forName("dev.convergence.shaderfixes.LateDepth").getMethod("ready").invoke(null); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
        var t = mc.getMainRenderTarget();
        t.bindWrite(false);
        float[] d = new float[24];
        org.lwjgl.opengl.GL11.glReadPixels(t.width / 2 + 20, t.height * 2 / 3, 1, 24, org.lwjgl.opengl.GL11.GL_DEPTH_COMPONENT, org.lwjgl.opengl.GL11.GL_FLOAT, d);
        var m = e.getProjectionMatrix();
        StringBuilder s = new StringBuilder();
        for (float v : d) s.append(" %.4f".formatted(m.m32() / (2 * v - 1 + m.m22())));
        log("depth" + s);
    }

    /** What stands or flies near the player, for the log. */
    private static void near(String n) {
        log("near " + n + ": " + client(() -> { var l = new java.util.ArrayList<String>(); for (var e : mc.level.entitiesForRendering()) if (e != mc.player && e.distanceTo(mc.player) < 12) l.add(e.getType().toShortString() + " at %.1f".formatted(e.distanceTo(mc.player))); return l + ", particles " + mc.particleEngine.countParticles(); }));
    }

    static void main() throws Exception {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, net.neoforged.neoforge.client.event.RenderLevelStageEvent.class, Flicker::depth);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderLevelStageEvent.class, Flicker::hush);
        new File(mc.gameDirectory, "screenshots").mkdirs();
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent();
            p.getAbilities().flying = true; p.onUpdateAbilities();
            var l = p.serverLevel(); l.setDayTime(5000); l.setWeatherParameters(24000, 0, false, false);
            var r = l.getGameRules(); r.getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            r.getRule(GameRules.RULE_RANDOMTICKING).set(0, p.server); r.getRule(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT).set(0, p.server); // no snow layer settles outside while it measures
            o = p.blockPosition();
            p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withSuppressedOutput(), "fillbiome %d %d %d %d %d %d minecraft:snowy_plains".formatted(o.getX() - 14, o.getY() - 4, o.getZ() - 14, o.getX() + 14, o.getY() + 14, o.getZ() + 14));
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 14, 14))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-45, -6, -45), o.offset(45, 8, 45))) { var t = l.getBlockState(b); if (!t.isAir() && t.getFluidState().isEmpty() && t.getCollisionShape(l, b).isEmpty()) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2); } // grass waves
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                l.setBlock(o.offset(x, 4, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
                if (Math.max(Math.abs(x), Math.abs(z)) != 5) continue;
                for (int y = 0; y < 4; y++) l.setBlock(o.offset(x, y, z), (y == 1 || y == 2) && Math.min(Math.abs(x), Math.abs(z)) < 4 ? Blocks.GLASS_PANE.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
            }
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = 1; y < 3; y++) { BlockPos b = o.offset(x, y, z); l.setBlock(b, Block.updateFromNeighbourShapes(l.getBlockState(b), l, b), 3); }
            l.setBlock(o, Blocks.SEA_LANTERN.defaultBlockState(), 3);
        });
        sleep(4000);
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); });
        for (int[] s : new int[][] {{1280, 720}, {1280, 685}, {1282, 683}}) {
            size(s[0], s[1]);
            String at = s[0] + "x" + s[1];
            log("window " + client(() -> mc.getMainRenderTarget().width + "x" + mc.getMainRenderTarget().height));
            look(0, 6, -9, 160, 35);
            int[][] g = swing("edge_" + at);
            int h = g.length;
            log("swing by row from the top at " + at + ": " + java.util.stream.IntStream.range(0, 6).mapToObj(y -> "%.1f".formatted(mean(g, y, y + 1))).toList() + ", bottom " + "%.1f".formatted(mean(g, h - 1, h)) + ", middle " + "%.2f".formatted(mean(g, 20, h - 20)));
            check("the top row is as still as the picture at " + at, mean(g, 0, 3) < 2 + 2 * mean(g, 20, h - 20));
            for (float[] v : new float[][] {{0, 1, -2, 0, 5}, {3, 1, 2, 60, 5}, {-3.5F, 1, 4, -90, 8}}) {
                String n = at + "_" + (int) v[3];
                run(() -> { FogCover.devHeld = true; FogCover.set(0); FilmSprites.setFrost(0); });
                look(v[0], v[1], v[2], v[3], v[4]);
                int[][] clear = swing("clear_" + n);
                run(() -> { FogCover.set(1); FilmSprites.setFrost(1); });
                sleep(2000);
                if (System.getProperty("nexustest.part", "").equals("depth")) { run(() -> probe = 8); sleep(1500); run(() -> { FogCover.set(0); FilmSprites.setFrost(0); }); sleep(1000); log("no frost"); run(() -> probe = 8); sleep(1500); if (v[3] == 60) return; continue; }
                near(n);
                int[][] fog = swing("fog_" + n);
                near(n);
                log("windows " + n + ": faces " + FogBlurRenderer.lastFaces + ", loud pixels clear %.3f%%, fogged %.3f%%, mean clear %.2f, fogged %.2f, only fogged %.3f%%".formatted(loud(clear), loud(fog), mean(clear, 0, h), mean(fog, 0, h), newly(clear, fog)));
                check("fogged windows are as still as clear ones " + n, FogBlurRenderer.lastFaces > 0 && loud(fog) < loud(clear) + 0.02);
                check("no stripes that fog alone brings " + n, newly(clear, fog) < 0.06);
            }
        }
        run(() -> { FogCover.devHeld = false; mc.options.hideGui = false; });
        size(1280, 720);
    }
}
