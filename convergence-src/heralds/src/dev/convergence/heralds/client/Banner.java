package dev.convergence.heralds.client;

import com.mojang.math.Axis;
import dev.convergence.heralds.Net;
import dev.convergence.heralds.Rank;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The message, one at a time: below the boss bars and Jade's box, above the middle of the screen. A boss has a wide plate with its name in large letters, a miniboss a small one. */
public final class Banner {
    /** Below Jade's usual box. */
    private static final int TOP = 48;
    private static final int FADE = 8, MOST = 4;
    private static final int PLATE = 0x17130F, EDGE = 0x3A322A, TEXT = 0xD8CCB8, SOFT = 0x9C8F7E, BOSS = 0xE0603A, MINIBOSS = 0xD9A441;
    private static final String[] POINTS = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};

    private static final List<Net.Notice> WAITING = new ArrayList<>();
    private static Net.Notice now;
    private static ClientLevel level;
    private static int age, bars;
    private static long barsAt;

    private Banner() {}

    public static void add(Net.Notice n) {
        boolean boss = n.rank() == Rank.BOSS;
        say(n);
        if (!(boss ? ClientConfig.BOSSES : ClientConfig.MINIBOSSES).get()) return;
        level = Minecraft.getInstance().level;
        int at = WAITING.size();
        if (boss) for (at = 0; at < WAITING.size() && WAITING.get(at).rank() == Rank.BOSS; at++) ;
        WAITING.add(at, n);
        if (WAITING.size() > MOST) WAITING.removeLast();
    }

    /** The line in the chat. It stays readable when the plate is gone. */
    private static void say(Net.Notice n) {
        Minecraft mc = Minecraft.getInstance();
        if (!ClientConfig.CHAT.get() || mc.player == null) return;
        boolean boss = n.rank() == Rank.BOSS;
        int x = Mth.floor(n.x()), y = Mth.floor(n.y()), z = Mth.floor(n.z());
        mc.gui.getChat().addMessage(Component.translatable("heralds.chat", n.name().copy().withColor(boss ? BOSS : MINIBOSS),
                Component.translatable("heralds." + (boss ? "boss." : "miniboss.") + n.way().name().toLowerCase(java.util.Locale.ROOT)),
                Component.literal(x + ", " + y + ", " + z).withStyle(net.minecraft.ChatFormatting.AQUA)).withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    /** What is on the screen, for the test. */
    public static Net.Notice now() { return now; }

    static void bar(int bottom) {
        long t = net.minecraft.Util.getMillis();
        bars = t - barsAt < 5 ? Math.max(bars, bottom) : bottom;
        barsAt = t;
    }

    static void clear() { WAITING.clear(); now = null; level = null; }

    private static int length(Net.Notice n) { return (n.rank() == Rank.BOSS ? ClientConfig.BOSS_SECONDS : ClientConfig.MINIBOSS_SECONDS).get() * 20; }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level) { clear(); level = mc.level; }
        if (mc.level == null || mc.isPaused()) return;
        if (now != null && ++age >= length(now)) now = null;
        if (now != null || WAITING.isEmpty()) return;
        now = WAITING.removeFirst();
        age = 0;
        if (ClientConfig.SOUND.get()) mc.getSoundManager().play(now.rank() == Rank.BOSS ? SimpleSoundInstance.forUI(SoundEvents.BELL_RESONATE, 0.7F, 0.7F) : SimpleSoundInstance.forUI(SoundEvents.BELL_BLOCK, 0.7F, 0.25F));
    }

    /** The eight directions of the world, from a player to a place. */
    public static String point(double dx, double dz) { return POINTS[Math.floorMod(Math.round((float) Math.toDegrees(Math.atan2(-dx, dz)) / 45), 8)]; }

    static void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Net.Notice n = now;
        if (n == null || mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        float t = age + delta.getGameTimeDeltaPartialTick(true), left = length(n) - t, a = Mth.clamp(Math.min(t, left) / FADE, 0, 1);
        int alpha = (int) (a * 255);
        if (alpha < 8) return;

        Entity e = mc.level.getEntity(n.id());
        Vec3 at = e != null ? e.position() : new Vec3(n.x(), n.y(), n.z()), me = mc.player.position();
        double dx = at.x - me.x, dz = at.z - me.z;
        int far = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
        double dy = at.y - me.y;
        Component where = far < 4 ? Component.translatable(dy > 6 ? "heralds.above" : dy < -6 ? "heralds.below" : "heralds.here")
                : Component.translatable("heralds.where", Component.translatable("heralds.point." + point(dx, dz)), far);
        float turn = (float) Math.toDegrees(Math.atan2(-dx, dz)) - mc.gameRenderer.getMainCamera().getYRot();

        boolean boss = n.rank() == Rank.BOSS;
        int accent = boss ? BOSS : MINIBOSS;
        Component line = Component.translatable("heralds." + (boss ? "boss." : "miniboss.") + n.way().name().toLowerCase(java.util.Locale.ROOT));
        float big = boss ? 1.5F : 1;
        int nameW = Math.round(mc.font.width(n.name()) * big), w = Math.max(Math.max(nameW, mc.font.width(line)), mc.font.width(where) + 12) + (boss ? 36 : 20), h = boss ? 46 : 36;

        float scale = ClientConfig.SCALE.get() / 100F * Math.min(1, (g.guiWidth() - 12F) / w);
        int top = net.minecraft.Util.getMillis() - barsAt < 250 ? Math.max(TOP, bars + 4) : TOP;
        top = Math.max(top, SummonBar.bottom() + 4);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(g.guiWidth() / 2F, top - (1 - a) * 6, 0);
        pose.scale(scale, scale, 1);
        int x = -w / 2, dark = (int) (a * 0xD0) << 24, full = alpha << 24;
        g.fill(x + 1, 0, x + w - 1, h, dark | PLATE);
        g.fill(x, 1, x + 1, h - 1, full | EDGE);
        g.fill(x + w - 1, 1, x + w, h - 1, full | EDGE);
        g.fill(x + 1, h - 1, x + w - 1, h, full | EDGE);
        g.fill(x + 1, 0, x + w - 1, boss ? 2 : 1, full | accent);
        if (boss) for (int side : new int[]{x + 5, x + w - 10}) diamond(g, side + 2, 13, 4, full | accent);

        pose.pushPose();
        pose.translate(-nameW / 2F, boss ? 7 : 5, 0);
        pose.scale(big, big, 1);
        g.drawString(mc.font, n.name(), 0, 0, full | (boss ? 0xF2E3C6 : TEXT));
        pose.popPose();
        g.drawString(mc.font, line, -mc.font.width(line) / 2, boss ? 21 : 15, full | (boss ? accent : SOFT));
        int row = boss ? 33 : 25, start = -(mc.font.width(where) + 12) / 2;
        if (far >= 4) arrow(g, start + 4, row + 4, turn, full | accent); else start -= 6;
        g.drawString(mc.font, where, start + 12, row, full | TEXT);
        pose.popPose();
    }

    private static void diamond(GuiGraphics g, int x, int y, int r, int color) { for (int i = -r; i <= r; i++) { int half = r - Math.abs(i); g.fill(x - half, y + i, x + half + 1, y + i + 1, color); } }

    /** Points up for what lies ahead. */
    private static void arrow(GuiGraphics g, int x, int y, float turn, int color) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(turn));
        for (int i = 0; i < 4; i++) g.fill(-i, i - 4, i + 1, i - 3, color);
        g.fill(-1, 0, 2, 4, color);
        pose.popPose();
    }
}
