package dev.convergence.title;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.BufferedReader;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws the scene that tools/title_art.py paints. One art pixel is always a whole number of screen pixels, so it stays sharp. */
public final class TitleArt {
    private TitleArt() {}
    static final int W = 920, H = 240, PX = 516, PY = 112, LOGO_W = 129, LOGO_H = 34;   // as in title_art.py
    private static final int[][] SMOKE = {{257, 104}, {268, 113}, {368, 121}};
    private static float lookX, lookY; private static long last; private static String splash;

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath(ConvergenceTitle.ID, "textures/gui/" + n + ".png"); }
    private static int pixel(Window w) { return Math.max(1, Math.max(Mth.positiveCeilDiv(w.getHeight(), H), Mth.positiveCeilDiv(w.getWidth(), W - 60))); }
    private static void whole(GuiGraphics g, String n, int w, int h) { g.blit(tex(n), 0, 0, w, h, 0, 0, w, h, w, h); }
    private static void frame(GuiGraphics g, String n, int i, int s, int rows, int x, int y) { g.blit(tex(n), x, y, s, s, i % 4 * s, i / 4 * s, s, s, s * 4, s * rows); }
    private static float hash(int n) { n = (n ^ 61 ^ n >>> 16) * 9; n = (n ^ n >>> 4) * 0x27d4eb2d; return ((n ^ n >>> 15) & 0xFFFF) / 65536f; }
    private static void blend() { RenderSystem.enableBlend(); RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE); }   // alpha stays: the blur behind other screens reads it

    public static void scene(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance(); Window win = mc.getWindow();
        int p = pixel(win); float gui = (float) win.getGuiScale(); long now = Util.getMillis(); double t = now / 1000.0;
        float mx = Mth.clamp((float) (mc.mouseHandler.xpos() / Math.max(1, win.getScreenWidth())) * 2 - 1, -1, 1), my = Mth.clamp((float) (mc.mouseHandler.ypos() / Math.max(1, win.getScreenHeight())) * 2 - 1, -1, 1);
        float k = 1 - (float) Math.exp(-Math.min(200, now - last) / 260.0); last = now; lookX += (mx - lookX) * k; lookY += (my - lookY) * k;
        float ox = win.getWidth() / 2f - W / 2f * p, oy = Math.min(0, (win.getHeight() - H * p) / 2f);
        var pose = g.pose();
        g.flush(); RenderSystem.disableDepthTest(); blend(); g.setColor(1, 1, 1, 1);
        pose.pushPose(); pose.scale(1 / gui, 1 / gui, 1);

        layer(g, ox, oy, p, 1.5f, () -> { whole(g, "sky", W, H); g.drawManaged(() -> stars(g, t)); });
        layer(g, ox, oy, p, 4, () -> whole(g, "far", W, H));
        double fly = 512 + 62 * Math.sin(t * .045); boolean back = Math.cos(t * .045) < 0;     // the airship goes to and fro above the gear, away from the logo
        layer(g, ox + Math.round(fly * p), oy + Math.round((13 + Math.sin(t * .5) * 1.5) * p), p, 6, () -> g.blit(tex("airship"), 0, 0, 74, 46, back ? 74 : 0, 0, back ? -74 : 74, 46, 74, 46));
        layer(g, ox, oy, p, 8, () -> { g.drawManaged(() -> smoke(g, t)); blend(); whole(g, "mid", W, H); frame(g, "sails", (int) (t * 5) % 12, 64, 3, 322 - 32, 104 - 32); });
        layer(g, ox, oy, p, 14, () -> {
            float a = .5f + .06f * (float) Math.sin(t * 1.7);
            g.setColor(1f, .62f, .5f, a); g.blit(tex("glow"), PX - 150, PY - 150, 300, 300, 0, 0, 128, 128, 128, 128); g.setColor(1, 1, 1, 1);
            frame(g, "vortex", (int) (t * 9) % 16, 84, 4, PX - 42, PY - 42);
            whole(g, "hill", W, H);
            frame(g, "gear", (int) (t * 6) % 12, 128, 3, PX - 64, PY - 64);
            g.drawManaged(() -> streams(g, t)); blend();
        });
        layer(g, ox, oy, p, 24, () -> { whole(g, "front", W, H); g.drawManaged(() -> flies(g, t)); });
        pose.popPose(); g.flush(); g.setColor(1, 1, 1, 1);
        if (mc.screen instanceof TitleScreen) shade(g);
        g.flush(); RenderSystem.defaultBlendFunc(); RenderSystem.enableDepthTest();
    }

    /** Darker behind the logo and the buttons. */
    private static void shade(GuiGraphics g) {
        int l = ConvergenceTitle.left(g.guiWidth()), w = ConvergenceTitle.width(g.guiWidth(), g.guiHeight()), step = 4, from = Math.max(0, l - 120), to = l + w + 90;
        g.drawManaged(() -> { for (int x = from; x < to; x += step) {
            double a = x < l ? (from == 0 ? 1 : (x - from) / (double) (l - from)) : x < l + w / 2 ? 1 : 1 - (x - l - w / 2.) / (to - l - w / 2.); a = a * a * (3 - 2 * a);
            g.fill(x, 0, x + step, g.guiHeight(), (int) (a * 120) << 24 | 0x0D0B1E);
        } });
    }

    /** depth: how many art pixels the layer moves from the middle to the edge. */
    private static void layer(GuiGraphics g, float ox, float oy, int p, float depth, Runnable draw) {
        var pose = g.pose(); pose.pushPose();
        pose.translate(Math.round(ox - lookX * depth * p), Math.round(oy), 0); pose.scale(p, p, 1); draw.run(); pose.popPose();
    }

    private static void dot(GuiGraphics g, double x, double y, int s, int rgb, double a) {
        int al = (int) (Mth.clamp(a, 0, 1) * 255); if (al < 6) return;
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y); g.fill(ix, iy, ix + s, iy + s, al << 24 | rgb);
    }
    private static void stars(GuiGraphics g, double t) {
        for (int i = 0; i < 46; i++) {
            double x = hash(i) * W, y = Math.pow(hash(i + 99), 1.5) * 92, a = Math.pow(Math.max(0, Math.sin(t * (.4 + hash(i + 7)) + i * 2.4)), 4);
            dot(g, x, y, 1, 0xFFFFFF, a); dot(g, x - 1, y, 1, 0xC9C3E6, a * .4); dot(g, x + 1, y, 1, 0xC9C3E6, a * .4); dot(g, x, y - 1, 1, 0xC9C3E6, a * .4); dot(g, x, y + 1, 1, 0xC9C3E6, a * .4);
        }
        double s = t % 23; if (s < .7) for (int i = 0; i < 16; i++) dot(g, 300 + hash((int) (t / 23)) * 360 + s * 130 - i, 18 + s * 46 - i * .35, 1, 0xFFF6DC, (1 - i / 16.) * (1 - s / .7));
    }
    private static void smoke(GuiGraphics g, double t) {
        for (int c = 0; c < SMOKE.length; c++) for (int i = 0; i < 9; i++) {
            double f = (t * .13 + i / 9.0 + c * .37) % 1; int s = 3 + (int) (f * 7);
            dot(g, SMOKE[c][0] + f * f * 26 + Math.sin(t + i * 2) * 1.5 - s / 2., SMOKE[c][1] - f * 34 - s / 2., s, f < .3 ? 0xC9A59C : 0x8E6C80, .55 * (1 - f) * Math.min(1, f * 8));
        }
    }
    /** What the pack is about: machines, kitchen, magic and wilds all run into one gear. Start, two bends, colours. */
    private static final double[][] PATHS = {{40, 196, 210, 120, 400, 210}, {120, 40, 260, 150, 390, 20}, {880, 60, 740, 170, 640, 10}, {900, 190, 760, 110, 650, 215}};
    private static final int[][] TINT = {{0xFFE08A, 0xDD9A3E}, {0xFFD0A0, 0xF07A4E}, {0xE6C6FF, 0xA86CF0}, {0xC8FFC8, 0x5FC88A}};
    private static void streams(GuiGraphics g, double t) {
        for (int s = 0; s < 4; s++) for (int i = 0; i < 44; i++) {
            double f0 = (t * (.05 + .02 * hash(i * 5 + s)) + hash(i * 31 + s * 7)) % 1;
            for (int q = 0; q < 6; q++) {
                double f = f0 - q * .0045; if (f <= 0) break;
                double e = f * f * (1.6 - .6 * f), u = 1 - e; double[] c = PATHS[s];
                double x = u * u * u * c[0] + 3 * u * u * e * c[2] + 3 * u * e * e * c[4] + e * e * e * PX, y = u * u * u * c[1] + 3 * u * u * e * c[3] + 3 * u * e * e * c[5] + e * e * e * PY;
                double w = (hash(i * 17 + s) - .5) * 26 * u + Math.sin(f * 9 + i + t * .6) * 3 * u;
                dot(g, x + w * .3, y + w, q == 0 && i % 3 == 0 ? 2 : 1, q == 0 ? TINT[s][0] : TINT[s][1], Math.min(1, f * 6) * (1 - q / 6.) * (q == 0 ? .95 : .6) * Math.min(1, u * 14));
            }
        }
    }
    private static void flies(GuiGraphics g, double t) {
        for (int i = 0; i < 40; i++) {
            double x = hash(i + 400) * W + Math.sin(t * .31 + i) * 14 + Math.sin(t * .83 + i * 3) * 4, y = 176 + hash(i + 500) * 50 + Math.sin(t * .47 + i * 1.7) * 8, a = Math.max(0, Math.sin(t * .9 + i * 2.1));
            int c = i % 4 == 0 ? 0xC59AF8 : 0xFFE79A; dot(g, x - 1, y - 1, 3, c, a * .22); dot(g, x, y, 1, c, a);
        }
    }

    // ---- logo and buttons, in gui pixels ----
    /** The logo keeps the size of the art, but never outgrows a small window. */
    private static float logoScale(int width, int height) {
        Window w = Minecraft.getInstance().getWindow(); float a = pixel(w) / (float) w.getGuiScale();
        return Math.min(Math.max(a * 1.25f, 150f / LOGO_W), Math.min((width - 16f) / LOGO_W, height * .24f / LOGO_H));
    }
    private static int logoTop(int height) { return Math.max(6, height / 9); }
    static int logoWidth(int width, int height) { return Math.round((LOGO_W - 8) * logoScale(width, height)); }
    static int logoBottom(int width, int height) { return logoTop(height) + Math.round(LOGO_H * logoScale(width, height)); }
    public static void logo(GuiGraphics g, int width, float alpha) {
        int height = g.guiHeight(); float s = logoScale(width, height); var pose = g.pose();
        blend(); g.setColor(1, 1, 1, alpha); pose.pushPose(); pose.translate(ConvergenceTitle.left(width) - 3 * s, logoTop(height), 0); pose.scale(s, s, 1); whole(g, "logo", LOGO_W, LOGO_H); pose.popPose(); g.setColor(1, 1, 1, 1);
    }
    public static void splash(GuiGraphics g, int width, int color) {
        if (splash == null) {
            splash = "";
            try (BufferedReader r = Minecraft.getInstance().getResourceManager().openAsReader(ResourceLocation.fromNamespaceAndPath(ConvergenceTitle.ID, "texts/splashes.txt"))) {
                List<String> l = r.lines().map(String::strip).filter(x -> !x.isEmpty()).toList(); splash = l.get((int) (Math.random() * l.size()));
            } catch (Exception x) { org.slf4j.LoggerFactory.getLogger(ConvergenceTitle.ID).warn("No splash texts", x); }
        }
        g.drawString(Minecraft.getInstance().font, splash, ConvergenceTitle.left(width), logoBottom(width, g.guiHeight()) + 1, color & 0xFF000000 | 0xF6D780);
    }
    /** A small cog that turns while its button is pointed at. */
    static void cog(GuiGraphics g, float x, float y, float on, float a) {
        blend(); g.setColor(1, 1, 1, a); frame(g, "cog", on > 0 ? (int) (Util.getMillis() / 70 % 8) : 0, 16, 2, (int) x - 8, (int) y - 8); g.setColor(1, 1, 1, 1); RenderSystem.defaultBlendFunc();
    }
}
