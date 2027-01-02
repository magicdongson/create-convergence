// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes;

import com.enzonic.aeronauticswinds.client.ShaderPackClouds;
import com.enzonic.aeronauticswinds.client.ShaderPackSun;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/**
 * How large the sun is that is in the sky, and whether it is round or square, so that the moon of an eclipse can be the same. Create: Atmospherics has one size for all: the sun that it draws itself without a
 * shader pack. With a pack the sun is the pack's own, or the picture from the resource packs, and its moon came out nearly twice as large as some, or round before a square one.
 */
public final class SunPicture {
    private SunPicture() {}

    /** The moon is a little larger than the sun, as it has to be to cover it. */
    public static final double MOON = 1.08;
    /** Half the width of the square in the sky on which the game puts the picture, at a distance of 1. */
    private static final double QUAD = .3;
    private static final ResourceLocation SUN = ResourceLocation.withDefaultNamespace("textures/environment/sun.png");

    private static long read = -1;
    private static double half = .075;
    private static boolean square = true;
    private static int size;
    private static int[] light = {};

    /** Measured from the picture that is in use; looked at again now and then, as resource packs change. */
    private static void look() {
        long now = System.nanoTime();
        if (read != -1 && now - read < 10_000_000_000L) return;
        read = now;
        var r = Minecraft.getInstance().getResourceManager().getResource(SUN);
        if (r.isEmpty()) return;
        try (var in = r.get().open(); NativeImage i = NativeImage.read(in)) {
            int n = Math.min(i.getWidth(), i.getHeight());
            int[] px = new int[n * n]; double[] l = new double[n * n]; double most = 0;
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
                int c = i.getPixelRGBA(x, y); px[y * n + x] = c;
                most = Math.max(most, l[y * n + x] = ((c & 255) + (c >> 8 & 255) + (c >> 16 & 255)) * (c >>> 24));
            }
            int x0 = n, x1 = -1, y0 = n, y1 = -1, in0 = 0;
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (l[y * n + x] > most * .3) { in0++; x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y); }
            if (most == 0 || x1 < x0) return;
            int w = x1 - x0 + 1, h = y1 - y0 + 1;
            half = Math.max(w, h) / (double) n * QUAD;
            square = in0 > .95 * w * h;
            size = n; light = px;
        } catch (java.io.IOException | RuntimeException e) { ShaderFixes.LOG.debug("the sun's picture: {}", e.toString()); }
    }

    /** The picture's sun, half its width at a distance of 1. */
    public static double half() { look(); return half; }
    public static boolean square() { look(); return square; }

    /** The sun that is in the sky now, whoever draws it. */
    public static double inSky() { double d = ShaderPackSun.roundDegrees(); return d > 0 ? Math.tan(Math.toRadians(d)) : half(); }
    public static boolean squareInSky() { return ShaderPackSun.roundDegrees() <= 0 && square(); }

    /** The sun that Eclipse draws itself, in degrees, if it does; 0 otherwise. Create: Atmospherics does not know this pack. */
    public static double eclipsePack() {
        String pack = ShaderPackClouds.loaded();
        if (pack == null || !pack.contains("eclipse")) return 0;
        if (number("RESOURCEPACK_SKY", 0) >= 2) return 0;
        return Math.toDegrees(Math.atan(.0251 * number("SUN_SIZE", 100) * .01));
    }
    private static double number(String option, double other) { try { String s = ShaderPackClouds.own(option); return s == null ? other : Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return other; } }

    /**
     * Where the moon is, in suns. The event's moon is 1.3 suns large; it stays as long before the sun, and it comes and goes at the same moments, with one that is {@link #MOON} large.
     * A square one goes along its diagonal and has farther to go.
     */
    public static double way(double offset) { return way(offset, squareInSky()); }
    public static double way(double offset, boolean square) {
        double o = Math.abs(offset), w = o <= .3 ? o * (MOON - 1) / .3 : o - 1.3 + MOON;
        return Math.signum(offset) * w * (square && o > .3 ? 1 + .25 * Math.min(1, (o - .3) / .5) : 1);
    }

    /** How far a point is from the middle, in the sun's own shape. */
    private static double far(double x, double y) { return square ? Math.max(Math.abs(x), Math.abs(y)) : Math.hypot(x, y); }

    /** The sun of the eclipse for packs that show the picture: the picture itself, with a bite out of it, and the corona around the moon. */
    public static void paint(NativeImage to, double offset, double total, double mapX, double mapY, boolean swap) {
        look();
        int n = to.getWidth();
        double c = (n - 1) / 2.0, r = half / QUAD * n / 2, moonR = MOON * r, w = way(offset, square);
        double mx = .8 * w * r, my = .6 * w * r;
        if (swap) { double t = mx; mx = my; my = t; }
        mx *= mapX; my *= mapY;
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            double dx = x - c - mx, dy = y - c - my, dm = far(dx, dy), moon = clamp(moonR - dm + .5);
            int p = size == 0 ? 0 : light[y * size / n * size + x * size / n];
            double a = (p >>> 24) / 255.0 * (1 - moon) * (1 - total); // nothing of the picture is left in totality, its faint glow would be as bright as the corona
            double out = (dm - moonR) / r, pearl = 0;
            if (total > 0 && out > -.05) {
                double angle = Math.atan2(dy, dx), lobes = .55 + .45 * Math.abs(Math.sin(angle * 2 + .4)) + .18 * Math.sin(angle * 7 + 1.3) + .1 * Math.sin(angle * 23), o = Math.max(0, out);
                pearl = total * (1 - moon) * (.66 * Math.exp(-o / .1) + .45 * Math.exp(-o / (.75 * Math.max(.2, lobes)))) * (1 - step(2.4, 3.2, o));
            }
            int red = (int) Math.min(255, (p & 255) * a + 240 * pearl), green = (int) Math.min(255, (p >> 8 & 255) * a + 247 * pearl), blue = (int) Math.min(255, (p >> 16 & 255) * a + 255 * pearl);
            to.setPixelRGBA(x, y, 0xFF000000 | blue << 16 | green << 8 | red);
        }
    }

    private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    private static double step(double a, double b, double x) { double t = clamp((x - a) / (b - a)); return t * t * (3 - 2 * t); }
}
