package dev.convergence.nexus.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.convergence.nexus.Nexus;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Furnaces, anvils and other workstations in the look of Nexus. Each keeps its own screen with all it does: its slots, buttons, lists, progress, recipe book and what other
 * mods add to it. Only its background picture is not drawn. In its place come the panels and slots of the chosen theme, and what is painted on that picture between the
 * slots (arrows, signs, tanks, fields) is read from it once and drawn in the theme's colours. So nothing is placed by hand, and a resource pack's own picture works as well.
 */
public final class Stations {
    private record Field(int x, int y, int w, int h) {}
    private record Art(ResourceLocation id, int w, int h, List<Field> fields) {}
    private record Key(ResourceLocation from, ClientConfig.Theme theme, Class<?> screen) {}
    private static final Map<Key, Art> KNOWN = new HashMap<>();
    private static final Art NONE = new Art(null, 0, 0, List.of());
    private static int made;

    /** The screen whose background is being drawn, and the one whose texts are. */
    private static AbstractContainerScreen<?> back, words;
    /** The screen whose background really was exchanged: a screen that paints its own light ground keeps its dark letters. */
    private static AbstractContainerScreen<?> ours;

    private Stations() {}

    /** After a change of resource packs the pictures are other ones. */
    public static void forget() {
        for (Art a : KNOWN.values()) if (a.id != null) Minecraft.getInstance().getTextureManager().release(a.id);
        KNOWN.clear();
    }

    public static boolean takes(AbstractContainerScreen<?> s) {
        if (s instanceof NexusScreen || !Ui.dark() || !ClientConfig.get(ClientConfig.STATIONS)) return false;
        for (Class<?> c = s.getClass(); c != AbstractContainerScreen.class && c != null; c = c.getSuperclass())
            if (ClientConfig.get(ClientConfig.STATION_SCREENS).contains(name(c))) return true;
        return false;
    }

    public static String name(Class<?> c) { return c.getName().startsWith("net.minecraft.") ? c.getSimpleName() : c.getName(); }

    public static void beginBack(AbstractContainerScreen<?> s) { ours = null; back = takes(s) ? s : null; }
    public static void endBack() { back = null; }
    public static void beginWords(AbstractContainerScreen<?> s) { words = ours == s ? s : null; }
    public static void endWords() { words = null; }

    /** Called for every picture that is drawn. True: this was the background, and ours is there now. */
    public static boolean background(GuiGraphics g, ResourceLocation from, int x, int y, float u, float v, int w, int h, int tw, int th) {
        AbstractContainerScreen<?> s = back;
        if (s == null || u != 0 || v != 0 || w < s.getXSize() - 8 || h < Math.min(60, s.getYSize() - 8)) return false;
        back = null; // what we draw ourselves passes here too
        try {
            Art a = KNOWN.get(new Key(from, Ui.theme(), s.getClass()));
            if (a == null) KNOWN.put(new Key(from, Ui.theme(), s.getClass()), a = read(from, s, w, Math.min(h, s.getYSize()), tw));
            if (a == NONE) return false;
            draw(g, s, a, x, y);
            ours = s;
            return true;
        } finally { back = s; }
    }

    /** Dark grey letters were made for a light background. */
    public static int ink(int argb) {
        if (words == null && (back == null || back != ours)) return argb;
        int r = argb >> 16 & 255, gr = argb >> 8 & 255, b = argb & 255;
        return Math.max(r, Math.max(gr, b)) <= 0x60 && Math.max(r, Math.max(gr, b)) - Math.min(r, Math.min(gr, b)) < 16 ? Ui.text() : argb;
    }

    /** "Inventory" has no place between the two panels, and Nexus does not write it either. */
    public static boolean unsaid(net.minecraft.network.chat.Component c) { return words != null && Minecraft.getInstance().player != null && c.equals(Minecraft.getInstance().player.getInventory().getDisplayName()); }

    /** The box around the player's own slots, without a frame, or null if they do not lie at the bottom. */
    private static int[] bag(AbstractContainerScreen<?> s) {
        int x0 = 9999, y0 = 9999, x1 = -9999, y1 = -9999, n = 0;
        for (Slot l : s.getMenu().slots) if (l.container instanceof Inventory && l.getContainerSlot() < 36 && l.x > -1000) { x0 = Math.min(x0, l.x); y0 = Math.min(y0, l.y); x1 = Math.max(x1, l.x + 16); y1 = Math.max(y1, l.y + 16); n++; }
        if (n < 36) return null;
        for (Slot l : s.getMenu().slots) if (!(l.container instanceof Inventory && l.getContainerSlot() < 36) && l.x > -1000 && l.y + 16 > y0 - 4) return null;
        return new int[]{x0, y0, x1, y1};
    }

    private static void draw(GuiGraphics g, AbstractContainerScreen<?> s, Art a, int x, int y) {
        int[] bag = bag(s);
        int all = s.getYSize(), top = bag == null ? all : bag[1] - 8;
        Ui.sprite(g, "panel", x, y, s.getXSize(), top);
        if (bag != null) Ui.sprite(g, "panel", x + bag[0] - 8, y + bag[1] - 7, bag[2] - bag[0] + 16, Math.max(all, bag[3] + 7) - bag[1] + 7);
        for (Field f : a.fields) field(g, x + f.x, y + f.y, f.w, f.h);
        for (Slot l : s.getMenu().slots) {
            if (l.x < -1000 || !l.isActive()) continue;
            boolean has = false;
            for (Field f : a.fields) has |= f.w <= 30 && f.h <= 30 && l.x >= f.x && l.y >= f.y && l.x + 16 <= f.x + f.w && l.y + 16 <= f.y + f.h;
            if (!has) Ui.slot(g, x + l.x - 1, y + l.y - 1);
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(a.id, x, y, 0, 0, a.w, a.h, a.w, a.h);
    }

    /** A sunken field of any size, as a slot is. */
    private static void field(GuiGraphics g, int x, int y, int w, int h) {
        switch (Ui.theme()) {
            case VANILLA -> { g.fill(x, y, x + w, y + h, 0xFFFFFFFF); g.fill(x, y, x + w - 1, y + h - 1, 0xFF373737); g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8B8B8B); }
            case DARK -> { g.fill(x, y, x + w, y + h, 0xFF040405); g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF1C1C1F); }
            case TRANSPARENT -> { g.fill(x, y, x + w, y + h, 0x22FFFFFF); g.renderOutline(x, y, w, h, 0x42FFFFFF); }
            case DARK_TRANSPARENT -> { g.fill(x, y, x + w, y + h, 0x60000000); g.renderOutline(x, y, w, h, 0x50000000); }
        }
    }

    private static int light(int c) { return ((c & 255) * 30 + (c >> 8 & 255) * 59 + (c >> 16 & 255) * 11) / 100; }
    private static int colourful(int c) { int r = c & 255, g = c >> 8 & 255, b = c >> 16 & 255; return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)); }

    /** Colours in a NativeImage are ABGR. */
    private static Art read(ResourceLocation from, AbstractContainerScreen<?> s, int w, int h, int tw) {
        var res = Minecraft.getInstance().getResourceManager().getResource(from);
        if (res.isEmpty()) return NONE;
        try (var in = res.get().open(); NativeImage im = NativeImage.read(in)) {
            int k = Math.max(1, im.getWidth() / Math.max(1, tw));
            int[] px = new int[w * h];
            Map<Integer, Integer> count = new HashMap<>();
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int ix = x * k + k / 2, iy = y * k + k / 2;
                int c = ix < im.getWidth() && iy < im.getHeight() ? im.getPixelRGBA(ix, iy) : 0;
                if ((c >>> 24) < 128) continue;
                px[y * w + x] = c;
                if (colourful(c) < 24) count.merge(c, 1, Integer::sum);
            }
            var most = count.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
            // a painted picture has no plain ground to read from: such a screen keeps its own
            if (most == null || most.getValue() < w * h / 12) return NONE;
            int ground = light(most.getKey());
            boolean[] off = new boolean[w * h];
            clear(off, w, h, 0, 0, w, 5); clear(off, w, h, 0, h - 5, w, 5); clear(off, w, h, 0, 0, 5, h); clear(off, w, h, w - 5, 0, 5, h);
            int[] bag = bag(s);
            if (bag != null) clear(off, w, h, 0, bag[1] - 13, w, h);
            // how much darker than the ground: 0 to 1
            float[] deep = new float[w * h];
            for (int i = 0; i < px.length; i++) if (!off[i] && px[i] != 0 && colourful(px[i]) < 40) { float d = (ground - light(px[i])) / (float) Math.max(1, ground); if (d > 0.13f) deep[i] = Math.min(1, d); }
            List<Field> fields = new ArrayList<>();
            boolean[] seen = new boolean[w * h];
            for (int i = 0; i < px.length; i++) {
                if (seen[i] || deep[i] == 0) continue;
                int x0 = w, y0 = h, x1 = 0, y1 = 0, n = 0;
                List<Integer> part = new ArrayList<>();
                ArrayDeque<Integer> q = new ArrayDeque<>(List.of(i));
                seen[i] = true;
                while (!q.isEmpty()) {
                    int j = q.poll(), x = j % w, y = j / w;
                    part.add(j); n++;
                    x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y);
                    for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        int nx = x + d[0], ny = y + d[1], m = ny * w + nx;
                        if (nx < 0 || ny < 0 || nx >= w || ny >= h || seen[m] || deep[m] == 0) continue;
                        seen[m] = true; q.add(m);
                    }
                }
                int fw = x1 - x0 + 1, fh = y1 - y0 + 1, edge = 0;
                for (int j : part) if (j % w == x0 || j / w == y0) edge++;
                boolean full = n > fw * fh * 0.8, framed = edge > (fw + fh - 1) * 0.85;
                if (fw < 11 || fh < 9 || !full && !framed) continue;
                fields.add(new Field(x0, y0, fw, fh));
                for (int j : part) deep[j] = 0;
            }
            // a slot's own edge is drawn by the slot
            fields.removeIf(f -> f.w <= 20 && f.h <= 20 && s.getMenu().slots.stream().anyMatch(l -> Math.abs(l.x - 1 - f.x) <= 2 && Math.abs(l.y - 1 - f.y) <= 2));
            for (Slot l : s.getMenu().slots) if (l.x > -1000) clear(off, w, h, l.x - 2, l.y - 2, 20, 20);
            boolean[] sign = signs(px, off, w, h, ground), rest = leftovers(px, off, w, h, s);
            NativeImage out = new NativeImage(w, h, true);
            int ink = Ui.dark() ? 0xB9B2A6 : 0x4A4A4A, abgr = (ink & 255) << 16 | ink & 0xFF00 | ink >> 16;
            for (int i = 0; i < px.length; i++) {
                if (off[i] || px[i] == 0 || rest[i]) continue;
                if (colourful(px[i]) >= 40) out.setPixelRGBA(i % w, i / w, px[i]);
                else if (deep[i] > 0) out.setPixelRGBA(i % w, i / w, (int) (255 * Math.clamp(deep[i] * 1.5f, 0.35f, 0.9f)) << 24 | abgr);
                else if (sign[i]) out.setPixelRGBA(i % w, i / w, (int) (255 * Math.clamp(0.25f + Math.abs(ground - light(px[i])) / 90f, 0.3f, 0.75f)) << 24 | abgr);
            }
            bare(out, w, h);
            ResourceLocation id = Nexus.rl("station/" + made++);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(out));
            return new Art(id, w, h, fields);
        } catch (java.io.IOException | RuntimeException e) {
            Nexus.LOG.warn("Nexus: the background {} cannot be read, the screen keeps it: {}", from, e.toString());
            return NONE;
        }
    }

    /** Signs that are raised or pressed into the ground are light on one side and hardly darker on their face: everything that is not quite the ground, if it hangs together. */
    private static boolean[] signs(int[] px, boolean[] off, int w, int h, int ground) {
        boolean[] in = new boolean[w * h], out = new boolean[w * h];
        for (int i = 0; i < px.length; i++) in[i] = !off[i] && px[i] != 0 && colourful(px[i]) < 40 && Math.abs(light(px[i]) - ground) > 5;
        for (List<Integer> part : parts(in, w, h)) if (part.size() >= 12 && part.size() < w * h / 6) for (int i : part) out[i] = true;
        return out;
    }

    /** A coloured thing behind the slots, of which only its rim would be left. */
    private static boolean[] leftovers(int[] px, boolean[] off, int w, int h, AbstractContainerScreen<?> s) {
        boolean[] in = new boolean[w * h], out = new boolean[w * h];
        for (int i = 0; i < px.length; i++) in[i] = !off[i] && px[i] != 0 && colourful(px[i]) >= 20;
        for (List<Integer> part : parts(in, w, h)) {
            int x0 = w, y0 = h, x1 = 0, y1 = 0;
            for (int i : part) { x0 = Math.min(x0, i % w); x1 = Math.max(x1, i % w); y0 = Math.min(y0, i / w); y1 = Math.max(y1, i / w); }
            int slots = 0;
            for (Slot l : s.getMenu().slots) if (l.x + 8 > x0 && l.x + 8 < x1 && l.y + 8 > y0 && l.y + 8 < y1) slots++;
            if (slots > 1 && part.size() < (x1 - x0 + 1) * (y1 - y0 + 1) * 0.45) for (int i : part) out[i] = true;
        }
        return out;
    }

    /** Takes out lines that belong to nothing any more: the shade beside a slot, the rim of a thing that was painted behind the slots. */
    private static void bare(NativeImage out, int w, int h) {
        boolean[] in = new boolean[w * h];
        for (int i = 0; i < in.length; i++) in[i] = out.getPixelRGBA(i % w, i / w) != 0;
        for (List<Integer> part : parts(in, w, h)) {
            int x0 = w, y0 = h, x1 = 0, y1 = 0;
            for (int i : part) { x0 = Math.min(x0, i % w); x1 = Math.max(x1, i % w); y0 = Math.min(y0, i / w); y1 = Math.max(y1, i / w); }
            int wide = x1 - x0 + 1, high = y1 - y0 + 1, thin = Math.min(wide, high), far = Math.max(wide, high);
            if (thin <= 2 && far >= 9 || far >= 14 && part.size() < wide * high * 0.2) for (int i : part) out.setPixelRGBA(i % w, i / w, 0);
        }
    }

    private static List<List<Integer>> parts(boolean[] in, int w, int h) {
        List<List<Integer>> all = new ArrayList<>();
        boolean[] seen = new boolean[in.length];
        for (int i = 0; i < in.length; i++) {
            if (!in[i] || seen[i]) continue;
            List<Integer> part = new ArrayList<>(List.of(i));
            seen[i] = true;
            for (int k = 0; k < part.size(); k++) {
                int x = part.get(k) % w, y = part.get(k) / w;
                for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                    int nx = x + dx, ny = y + dy, m = ny * w + nx;
                    if (nx >= 0 && ny >= 0 && nx < w && ny < h && in[m] && !seen[m]) { seen[m] = true; part.add(m); }
                }
            }
            all.add(part);
        }
        return all;
    }

    private static void clear(boolean[] off, int w, int h, int x, int y, int cw, int ch) {
        for (int j = Math.max(0, y); j < Math.min(h, y + ch); j++) for (int i = Math.max(0, x); i < Math.min(w, x + cw); i++) off[j * w + i] = true;
    }
}
