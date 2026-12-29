package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import net.minecraft.client.Screenshot;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import org.lwjgl.glfw.GLFW;

/** Looks for a line along the edges of the picture that the rows beside it do not have: under many skies, standing and turning, in window
 *  sizes that leave the same remainders as 5120 x 1369 when a shader pack draws at three quarters and its fog at half of that.
 *  screenshots/edge_NAME.png holds the ten top rows of every frame under each other. */
final class EdgeLine {
    private static final int FRAMES = 16, ROWS = 10;
    private static float turn;

    private static int[] mean(NativeImage i, int y) {
        long[] n = new long[3]; int w = i.getWidth();
        for (int x = 0; x < w; x++) { int c = i.getPixelRGBA(x, y); for (int k = 0; k < 3; k++) n[k] += c >> (8 * k) & 255; }
        return new int[] {(int) (n[0] / w), (int) (n[1] / w), (int) (n[2] / w)};
    }
    /** How far a row is from the two rows further in, in the channel where it is furthest; the greener part apart. */
    private static int[] off(NativeImage i, int y, int in) {
        int[] a = mean(i, y), b = mean(i, y + 3 * in), c = mean(i, y + 6 * in);
        int most = 0;
        for (int k = 0; k < 3; k++) { int slope = Math.abs(b[k] - c[k]); most = Math.max(most, Math.abs(a[k] - b[k]) - slope); }
        int green = a[1] - (a[0] + a[2]) / 2 - (b[1] - (b[0] + b[2]) / 2);
        return new int[] {most, green};
    }

    /** Per cent of the pixels in the worst of these rows that change by more than 24 steps from frame to frame; a row's mean hides them. */
    private static double dots(NativeImage film, int from, int to) {
        int w = film.getWidth(); double most = 0;
        for (int y = from; y < to; y++) {
            int n = 0;
            for (int x = 0; x < w; x++) for (int k = 0; k < 3; k++) {
                int low = 255, high = 0;
                for (int f = 0; f < FRAMES; f++) { int v = film.getPixelRGBA(x, f * ROWS + y) >> 8 * k & 255; low = Math.min(low, v); high = Math.max(high, v); }
                if (high - low > 24) { n++; break; }
            }
            most = Math.max(most, 100.0 * n / w);
        }
        return most;
    }

    private static void scene(String name, float yaw, float pitch, float turning) throws Exception {
        srv(p -> p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), yaw, pitch));
        sleep(2500);
        turn = turning;
        NativeImage[] film = {null}, side = {null}; // side: the right edge, turned so that the outermost column is the first row
        int[] top = {0, 0}, bottom = {0, 0};
        for (int f = 0; f < FRAMES; f++) {
            int n = f;
            run(() -> {
                if (turn != 0) { mc.player.setYRot(mc.player.getYRot() + turn); mc.player.yRotO = mc.player.getYRot(); }
                try (NativeImage i = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
                    int w = i.getWidth(), h = i.getHeight();
                    if (film[0] == null) film[0] = new NativeImage(w, FRAMES * ROWS, false);
                    if (film[0].getWidth() == w) for (int y = 0; y < ROWS; y++) for (int x = 0; x < w; x++) film[0].setPixelRGBA(x, n * ROWS + y, i.getPixelRGBA(x, y));
                    if (side[0] == null) side[0] = new NativeImage(h, FRAMES * ROWS, false);
                    if (side[0].getWidth() == h) for (int y = 0; y < ROWS; y++) for (int x = 0; x < h; x++) side[0].setPixelRGBA(x, n * ROWS + y, i.getPixelRGBA(w - 1 - y, x));
                    for (int y = 0; y < 3; y++) { int[] a = off(i, y, 1), b = off(i, h - 1 - y, -1); for (int k = 0; k < 2; k++) { top[k] = Math.max(top[k], a[k]); bottom[k] = Math.max(bottom[k], b[k]); } }
                    if (n == 0) i.writeToFile(new File(mc.gameDirectory, "screenshots/scene_" + name + ".png"));
                } catch (java.io.IOException e) { throw new RuntimeException(e); }
            });
            sleep(40);
        }
        turn = 0;
        double top1 = dots(film[0], 0, 4), right = dots(side[0], 0, 4), topIn = dots(film[0], 6, ROWS), rightIn = dots(side[0], 6, ROWS); // In: a little further inside, where grass may shimmer too
        side[0].close();
        run(() -> { try { film[0].writeToFile(new File(mc.gameDirectory, "screenshots/edge_" + name + ".png")); film[0].close(); } catch (java.io.IOException e) { throw new RuntimeException(e); } });
        log("edge " + name + ": top off " + top[0] + " green " + top[1] + ", bottom off " + bottom[0] + " green " + bottom[1] + ", flickering top %.2f%% (inside %.2f%%) right %.2f%% (inside %.2f%%)".formatted(top1, topIn, right, rightIn));
        // the soft end of the bloom makes the top rows 5 to 8 steps darker, too little to see
        check("no line at the top, " + name, top[0] < 12 && top[1] < 4);
        if (turning == 0) check("nothing flickers along the top and the right, " + name, top1 < topIn + 1 && right < rightIn + 1);
    }

    static void main() throws Exception {
        new File(mc.gameDirectory, "screenshots").mkdirs();
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent();
            p.getAbilities().flying = true; p.onUpdateAbilities();
            var r = p.serverLevel().getGameRules(); r.getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            p.teleportTo(p.serverLevel(), p.getX(), p.getY() + 12, p.getZ(), 0, 0);
        });
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); });
        boolean quick = System.getProperty("nexustest.part", "").equals("quick");
        for (int[] s : quick ? new int[][] {{1281, 721}, {1282, 722}, {1283, 683}, {1280, 720}, {2560, 1369}} : new int[][] {{2560, 1369}, {1281, 721}, {1282, 722}, {1283, 683}, {1280, 720}}) {
            run(() -> GLFW.glfwSetWindowSize(mc.getWindow().getWindow(), s[0], s[1])); sleep(5000);
            String at = client(() -> mc.getMainRenderTarget().width + "x" + mc.getMainRenderTarget().height);
            log("window " + at);
            for (String sky : quick ? new String[] {"day", "night"} : new String[] {"day", "dusk", "night", "rain", "storm"}) {
                srv(p -> { var l = p.serverLevel(); l.setDayTime(sky.equals("dusk") ? 12700 : sky.equals("night") ? 18000 : 5000); l.setWeatherParameters(sky.length() > 3 && !sky.equals("storm") && !sky.equals("rain") || sky.equals("day") ? 24000 : 0, sky.equals("rain") || sky.equals("storm") ? 24000 : 0, sky.equals("rain") || sky.equals("storm"), sky.equals("storm")); });
                sleep(3000);
                scene(at + "_" + sky, 40, 5, 0);
                scene(at + "_" + sky + "_up", 40, -50, 0);
                scene(at + "_" + sky + "_down", 40, 50, 0);
                scene(at + "_" + sky + "_turning", 40, 0, 3);
            }
        }
        run(() -> { GLFW.glfwSetWindowSize(mc.getWindow().getWindow(), 1280, 720); mc.options.hideGui = false; });
    }
}
