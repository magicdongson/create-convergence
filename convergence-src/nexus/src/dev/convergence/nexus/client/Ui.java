package dev.convergence.nexus.client;

import dev.convergence.nexus.Nexus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** Theme colours and drawing helpers. Every shape is a sprite in assets/nexus/textures/gui/sprites, so resource packs can restyle it. */
public final class Ui {
    private Ui() {}

    public static ClientConfig.Theme theme() { return ClientConfig.get(ClientConfig.THEME); }
    /** Light text on a dark or see-through background; only the vanilla style has dark text. */
    public static boolean dark() { return theme() != ClientConfig.Theme.VANILLA; }
    /** See-through themes need text shadows to stay readable over the world. */
    public static boolean glass() { return theme() == ClientConfig.Theme.TRANSPARENT || theme() == ClientConfig.Theme.DARK_TRANSPARENT; }
    public static int text() { return dark() ? (glass() ? 0xFFFFFFFF : 0xFFE6DFD2) : 0xFF303030; }
    public static int dim() { return dark() ? (glass() ? 0xFFD6DADF : 0xFF99928A) : 0xFF5A5A5A; }
    public static int accent() { return dark() ? 0xFFD9B56A : 0xFF7A4A00; }
    public static int icon() { return dark() ? (glass() ? 0xFFFFFFFF : 0xFFB9B2A6) : 0xFF4A4A4A; }
    public static int good() { return dark() ? 0xFF8FCB84 : 0xFF2C6B22; }
    public static int bad() { return dark() ? 0xFFE08372 : 0xFF9C2A18; }

    public static void sprite(GuiGraphics g, String name, int x, int y, int w, int h) {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        g.blitSprite(Nexus.rl(theme().name().toLowerCase(java.util.Locale.ROOT) + "/" + name), x, y, w, h);
    }

    public static void icon(GuiGraphics g, String name, int x, int y, int argb) {
        g.setColor((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, 1f);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blitSprite(Nexus.rl("icon/" + name), x, y, 16, 16);
        g.setColor(1f, 1f, 1f, 1f);
    }

    public static void button(GuiGraphics g, int x, int y, int w, int h, boolean on, boolean hover) {
        sprite(g, on ? "button_on" : hover ? "button_hover" : "button", x, y, w, h);
    }

    public static void slot(GuiGraphics g, int x, int y) { sprite(g, "slot", x, y, 18, 18); }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, float f, int argb) {
        g.fill(x, y, x + w, y + h, glass() ? 0x90000000 : 0xFF050506);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, glass() ? 0x40FFFFFF : 0xFF2A2A2D);
        int fw = Math.round((w - 2) * Math.clamp(f, 0f, 1f));
        if (fw > 0) {
            g.fill(x + 1, y + 1, x + 1 + fw, y + h - 1, argb);
            g.fill(x + 1, y + 1, x + 1 + fw, y + 2, 0x40FFFFFF);
        }
    }

    private static final int[] HEAT = {0xFF4C8FD6, 0xFF7FC0DD, 0xFF7FA36A, 0xFFDDA24A, 0xFFC7472F};

    /** Cold to hot scale, 6 high. */
    public static void gauge(GuiGraphics g, int x, int y, int w, float at, float target) {
        g.fill(x, y, x + w, y + 6, glass() ? 0x90000000 : 0xFF050506);
        int in = w - 2;
        for (int i = 0; i < in; i++) {
            float f = (float) i / (in - 1) * (HEAT.length - 1);
            int k = Math.min((int) f, HEAT.length - 2);
            g.fill(x + 1 + i, y + 1, x + 2 + i, y + 5, net.minecraft.util.FastColor.ARGB32.lerp(f - k, HEAT[k], HEAT[k + 1]));
        }
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x40FFFFFF);
        if (target >= 0) {
            int t = x + 1 + Math.round((in - 1) * Math.clamp(target, 0f, 1f));
            g.fill(t, y + 1, t + 1, y + 5, 0xA0000000);
        }
        int m = x + 1 + Math.round((in - 1) * Math.clamp(at, 0f, 1f));
        g.fill(m - 2, y - 1, m + 3, y + 7, 0xFF050506);
        g.fill(m - 1, y, m + 2, y + 6, 0xFFFFFFFF);
    }

    /** Draws a text that always stays whole: too long ones get smaller, and very long ones slide back and forth. Never cut with dots. */
    public static void label(GuiGraphics g, Component c, int x, int y, int maxWidth, int color) {
        Font f = Minecraft.getInstance().font;
        int w = f.width(c);
        if (w <= maxWidth || maxWidth <= 0) { g.drawString(f, c, x, y, color, glass()); return; }
        float scale = Math.max(0.7f, (float) maxWidth / w);
        double over = w * scale - maxWidth;
        double slide = 0;
        if (over > 0.5) {
            double period = Math.max(over * 0.12, 3.0), t = net.minecraft.Util.getMillis() / 1000.0;
            slide = (Math.sin(Math.PI / 2 * Math.cos(Math.PI * 2 * t / period)) / 2 + 0.5) * over;
            var at = g.pose().last().pose().transformPosition(new org.joml.Vector3f(x, y, 0));
            g.enableScissor((int) at.x, (int) at.y - 1, (int) at.x + maxWidth, (int) at.y + 10);
        }
        g.pose().pushPose();
        g.pose().translate(x - slide, y + (1 - scale) * 4, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(f, c, 0, 0, color, glass());
        g.pose().popPose();
        if (over > 0.5) g.disableScissor();
    }

    /** Small number in the lower right corner of a cell, like a stack count. */
    public static void corner(GuiGraphics g, String s, int right, int bottom, int color) {
        Font f = Minecraft.getInstance().font;
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        if (s.length() > 2) {
            g.pose().translate(right, bottom, 0);
            g.pose().scale(0.65f, 0.65f, 1f);
            g.drawString(f, s, -f.width(s), -8, color, true);
        } else {
            g.drawString(f, s, right - f.width(s), bottom - 8, color, true);
        }
        g.pose().popPose();
    }

    public static String shortCount(long n) {
        if (n < 1000) return Long.toString(n);
        if (n < 10_000) return n / 1000 + "." + n % 1000 / 100 + "k";
        return n < 1_000_000 ? n / 1000 + "k" : n / 1_000_000 + "M";
    }

    public static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }

    public static void click() { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f)); }

    public static ResourceLocation id(String s) { return ResourceLocation.parse(s); }
}
