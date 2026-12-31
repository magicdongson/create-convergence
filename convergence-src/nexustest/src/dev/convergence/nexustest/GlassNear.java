package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.duffopuffo.weatherglass.WeatherGlassConfig;
import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.FogBlur;
import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.duffopuffo.weatherglass.client.FogCover;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.util.List;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Weather on glass keeps its look when the player walks up to it, on all of a large window, on framed glass, and after a walk of more than 96 blocks.
 *  The veil is the difference between the picture with the weather on the glass and the same picture without it. */
final class GlassNear {
    private static final int GAP = 24;
    private static final String[] KINDS = {"glass", "pane", "framed", "stained", "framed_pane", "create"};
    private static BlockPos o;
    private static boolean shader;

    private static void biome(int x0, int z0, int x1, int z1, String id) {
        for (int x = x0; x <= x1; x += 32) for (int z = z0; z <= z1; z += 32)
            Looks.cmd("fillbiome %d %d %d %d %d %d %s".formatted(o.getX() + x, o.getY() - 4, o.getZ() + z, o.getX() + Math.min(x + 31, x1), o.getY() + 28, o.getZ() + Math.min(z + 31, z1), id));
    }

    /** A room behind a window that takes up its whole north side, and a grey wall 20 blocks in front of it. */
    private static void room(int cx, int half, int high, String kind) {
        BlockState wood = Blocks.SPRUCE_PLANKS.defaultBlockState(), grey = Blocks.GRAY_CONCRETE.defaultBlockState();
        srv(p -> {
            var l = p.serverLevel();
            for (int x = -half - 1; x <= half + 1; x++) for (int y = 0; y <= high; y++) {
                l.setBlock(o.offset(cx + x, y, -20), grey, 2);
                l.setBlock(o.offset(cx + x, y, 14), grey, 2);
                for (int z = 0; z < 14; z++) if (y == high || Math.abs(x) > half) l.setBlock(o.offset(cx + x, y, z), wood, 2);
            }
            for (int x = -half + 2; x <= half; x += 5) l.setBlock(o.offset(cx + x, high, 9), Blocks.SEA_LANTERN.defaultBlockState(), 2);
        });
        for (int x = -half; x <= half; x++) for (int y = 0; y < high; y++) {
            BlockPos at = o.offset(cx + x, y, 0);
            put(at, kind);
        }
    }

    private static void put(BlockPos at, String kind) {
        switch (kind) {
            case "framed" -> Hidden.framed(at, Hidden.one("framed_cube"), "minecraft:glass");
            case "framed_pane" -> Hidden.framed(at, Hidden.one("framed_cube"), "minecraft:glass_pane");
            case "pane" -> Hidden.real(at, "minecraft:glass_pane");
            case "create" -> Hidden.real(at, "create:framed_glass");
            case "stained" -> Hidden.real(at, "minecraft:light_blue_stained_glass");
            default -> Hidden.real(at, "minecraft:glass");
        }
    }

    private static void stand(double x, double y, double z, float yaw, float pitch) {
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch));
        sleep(shader ? 900 : 350);
    }

    private static NativeImage picture(String name) {
        NativeImage[] shot = {null};
        run(() -> shot[0] = Screenshot.takeScreenshot(mc.getMainRenderTarget()));
        if (name != null) try { new File(mc.gameDirectory, "screenshots").mkdirs(); shot[0].writeToFile(new File(mc.gameDirectory, "screenshots/" + name + ".png")); } catch (java.io.IOException e) { throw new RuntimeException(e); }
        return shot[0];
    }

    /** The middle of the picture as 40 by 22 tiles, three colours each: tile by tile a light veil on dark and a dark one on light do not cancel out. */
    private static float[] middle(String name) {
        try (NativeImage i = picture(name)) {
            int w = i.getWidth(), h = i.getHeight();
            float[] m = new float[40 * 22 * 3]; int[] n = new int[m.length];
            for (int y = h / 4; y < h * 3 / 4; y++) for (int x = w / 4; x < w * 3 / 4; x++) { int c = i.getPixelRGBA(x, y), t = ((y - h / 4) * 44 / h * 40 + (x - w / 4) * 80 / w) * 3; for (int k = 0; k < 3; k++) { m[t + k] += c >> 8 * k & 255; n[t + k]++; } }
            for (int k = 0; k < m.length; k++) m[k] /= Math.max(1, n[k]);
            return m;
        }
    }
    private static float apart(float[] a, float[] b) { float s = 0; for (int i = 0; i < a.length; i++) s += Math.abs(a[i] - b[i]); return s / a.length; }

    private static final double[] IN = {12, 6, 3, 1.5, .8}, OUT = {8, 6, 4, 2, 1};

    private static float[][] walk(int cx, boolean in, String name) {
        double[] far = in ? IN : OUT;
        float[][] all = new float[far.length][];
        for (int i = 0; i < far.length; i++) {
            if (in) stand(cx + .5, 1.8, 1 + far[i], 180, 0); else stand(cx + .5, 1.8, -far[i], 0, 0);
            all[i] = middle(name == null ? null : name + "_" + String.valueOf(far[i]).replace('.', '_'));
        }
        return all;
    }

    private static void films(boolean on) {
        run(() -> { var c = WeatherGlassConfig.get(); c.rainAmount = c.snowAmount = c.dustAmount = on ? 2 : 0; mc.levelRenderer.allChanged(); });
        sleep(1500); until(() -> mc.levelRenderer.hasRenderedAllSections(), 20000); sleep(shader ? 3000 : 1500);
    }

    private static void compare(String what, String[] kinds) {
        String tag = what + (shader ? "_s" : "_p");
        var with = new float[kinds.length * 2][][];
        films(true);
        for (int k = 0; k < kinds.length; k++) for (int s = 0; s < 2; s++) with[k * 2 + s] = walk(List.of(KINDS).indexOf(kinds[k]) * GAP, s == 0, tag + "_" + kinds[k] + (s == 0 ? "_in" : "_out"));
        films(false);
        for (int k = 0; k < kinds.length; k++) for (int s = 0; s < 2; s++) {
            float[][] bare = walk(List.of(KINDS).indexOf(kinds[k]) * GAP, s == 0, null);
            var line = new StringBuilder(); float least = 999, most = 0;
            for (int i = 0; i < bare.length; i++) {
                float v = apart(with[k * 2 + s][i], bare[i]);
                least = Math.min(least, v); most = Math.max(most, v);
                line.append(" %s: %.1f".formatted((s == 0 ? IN : OUT)[i], v));
            }
            check("%s %s %s: the veil by distance%s".formatted(tag, kinds[k], s == 0 ? "inside" : "outside", line), most < 2 || least > most * (what.equals("rain") ? .3F : .5F));
        }
        films(true);
    }

    static void main() throws Exception {
        create(); close();
        String part = System.getProperty("nexustest.part", "");
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent(); p.getAbilities().flying = true; p.onUpdateAbilities();
            var r = p.serverLevel().getGameRules();
            r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_RANDOMTICKING).set(0, p.server);
            r.getRule(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT).set(0, p.server); r.getRule(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT).set(1 << 24, p.server);
            p.serverLevel().setDayTime(5000); p.serverLevel().setWeatherParameters(24000, 0, false, false);
            o = Hidden.o = p.blockPosition();
        });
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); mc.options.renderDistance().set(16); mc.getWindow().setWindowed(1280, 720); });
        stand(40, 6, -10, 0, 0); sleep(6000);
        if (part.equals("away")) { room(-46, 25, 14, "glass"); biome(-90, -30, 0, 30, "minecraft:snowy_plains"); run(() -> { FogCover.set(1); FilmSprites.setFrost(1); }); films(true); large("_a"); return; }
        if (part.equals("mixed")) { mixed(); return; }
        for (int k = 0; k < KINDS.length; k++) room(k * GAP, 7, 7, KINDS[k]);
        room(-46, 25, 14, "glass");
        for (boolean on : Light.SHADERS ? new boolean[] {false, true} : new boolean[] {false}) {
            shader = on; Light.shaders(on);
            run(() -> { mc.options.hideGui = true; mc.getToasts().clear(); });
            biome(-90, -30, 134, 30, "minecraft:snowy_plains");
            run(() -> { FogCover.set(1); FilmSprites.setFrost(1); });
            compare("frost", KINDS);
            large(on ? "_s" : "_p");
            biome(-90, -30, 134, 30, "minecraft:plains");
            srv(p -> p.serverLevel().setWeatherParameters(0, 24000, true, false)); sleep(6000);
            run(() -> { FogCover.devHeld = false; FogCover.set(0); FogCover.devHeld = true; });  // held fog would stay on glass that was still cold when it was drawn
            compare("rain", new String[] {"glass", "framed"});
            srv(p -> p.serverLevel().setWeatherParameters(24000, 0, false, false));
            biome(-90, -30, 134, 30, "minecraft:desert");
            run(() -> FilmSprites.setDust(1)); sleep(2000);
            compare("dust", new String[] {"glass", "framed"});
        }
        run(() -> { FogCover.devHeld = false; mc.options.hideGui = false; });
    }

    /** 51 by 14: fog that is still growing, and the same window after the player was 112 blocks away. */
    private static void large(String tag) {
        for (float c : new float[] {.3F, .5F, .75F, 1}) {
            run(() -> { FogCover.set(c); FilmSprites.setFrost(1); });
            sleep(1500); stand(-45.5, 5.5, 13, 180, 0); sleep(1500); picture("large_in_" + Math.round(c * 100) + tag).close();
            stand(-45.5, 5.5, -19, 0, 0); sleep(500); picture("large_out_" + Math.round(c * 100) + tag).close();
        }
        stand(-45.5, 5.5, 13, 180, 0); sleep(1500);
        int noted = client(FogBlur::noted), drawn = FogBlurRenderer.lastFaces;
        float[] before = middle("away_before" + tag);
        stand(-45.5, 30, 112, 180, 0); sleep(4000);  // over 96 blocks, with the chunks of the window still loaded
        int gone = client(FogBlur::noted);
        stand(-45.5, 5.5, 13, 180, 0); sleep(4000);
        int again = client(FogBlur::noted);
        float[] after = middle("away_after" + tag);
        check("large window after 112 blocks away: faces known %d, away %d, back %d; drawn %d and %d; the pictures differ by %.1f".formatted(noted, gone, again, drawn, FogBlurRenderer.lastFaces, apart(before, after)), FogBlurRenderer.lastFaces >= drawn && again >= noted - 1 && apart(before, after) < 1);
    }

    /** A window with an uneven outline round a corner, of four kinds of glass in turns, seen while walking along it. Every block of it has to carry the frost. */
    /** Or the player drops to the floor and sees the wall under the window. */
    private static void hover() { srv(p -> p.setNoGravity(true)); run(() -> mc.player.setNoGravity(true)); }

    private static void mixed() {
        srv(p -> {
            var l = p.serverLevel();
            for (int x = -13; x <= 13; x++) for (int z = 0; z <= 26; z++) for (int y = -1; y <= 9; y++)
                l.setBlock(o.offset(x, y, z), (x == -13 || x == 13 || z == 0 || z == 26 || y == -1 || y == 9 ? Blocks.SPRUCE_PLANKS : Blocks.AIR).defaultBlockState(), 2);
        });
        String[] g = {"glass", "stained", "framed", "create"};
        for (int a = 1; a < 50; a++) for (int y = 1; y < 9; y++) if (a != 26 && y > a / 5 % 3 && y < 8 - a / 7 % 3) put(o.offset(a < 26 ? a - 13 : 13, y, a < 26 ? 0 : a - 26), g[(a / 3 + y / 2) % 4]);
        sleep(3000);
        for (boolean on : Light.SHADERS ? new boolean[] {false, true} : new boolean[] {false}) {
            shader = on; Light.shaders(on); String t = on ? "_s" : "_p";
            biome(-40, -30, 40, 40, "minecraft:snowy_plains"); run(() -> { mc.options.hideGui = true; FogCover.set(1); FilmSprites.setFrost(1); });
            double[][] from = {{0, 14, 200}, {9, 4, 225}, {-9, 1.8, 250}, {0, 1.8, 250}, {9, 1.8, 250}, {11.4, 8, 290}, {11.4, 16, 290}, {18, -6, 45}};
            float[][] with = new float[from.length][];
            films(true);
            for (int i = 0; i < from.length; i++) { hover(); stand(from[i][0] + .5, 3.5, from[i][1], (float) from[i][2], 0); with[i] = middle("mixed_" + i + t); }
            films(false);
            for (int i = 0; i < from.length; i++) { hover(); stand(from[i][0] + .5, 3.5, from[i][1], (float) from[i][2], 0); float[] bare = middle("mixed_" + i + t + "_bare"); int none = 0;
                for (int k = 0; k < bare.length; k += 3) if (Math.abs(with[i][k] - bare[k]) + Math.abs(with[i][k + 1] - bare[k + 1]) + Math.abs(with[i][k + 2] - bare[k + 2]) < 6) none++;
                check("mixed window%s, place %d: the veil is %.1f, %d of %d tiles show none".formatted(t, i, apart(with[i], bare), none, bare.length / 3), apart(with[i], bare) > 5); }
        }
    }

    private GlassNear() {}
}
