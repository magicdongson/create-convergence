// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import dev.convergence.mealtime.Shape.Face;
import java.util.ArrayList;
import java.util.List;

/**
 * Bodies out of a few plain boxes, the way foods look that stand in the world as blocks: a bowl is a bowl with something in it, a plate has pieces on it, a bottle has a neck and a cork, an apple is a
 * small block with a stalk. Each box is covered with a whole piece of the item's own picture, so the colours are those of the installed resource pack. Everything that has no such plan keeps its outline and
 * gets one even thickness with a single step. Lengths are pixels of the picture, as in {@link Shape}. Knows nothing of the game.
 */
public final class Boxes {
    /** A piece of the picture: all of it is there. */
    private record Cut(int x, int y, int w, int h) {}

    private final int n;
    private final float k;          // one sixteenth
    private final int[][] on, colour;
    private final int l, t, r, b;   // what the picture fills
    private final float eaten;
    private final List<Face> out = new ArrayList<>();

    private Boxes(int[][] on, int[][] colour, float eaten) {
        n = on.length; k = n / 16F; this.on = on; this.colour = colour; this.eaten = eaten;
        int a = n, c = n, d = 0, e = 0;
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (on[y][x] >= 0) { a = Math.min(a, x); c = Math.min(c, y); d = Math.max(d, x + 1); e = Math.max(e, y + 1); }
        l = a; t = c; r = d; b = e;
    }

    /** colour: 0xRRGGBB of each pixel. eaten: 0 to 1. */
    public static List<Face> of(int[][] on, int[][] colour, Shape.Form form, float eaten) {
        Boxes s = new Boxes(on, colour, eaten);
        if (s.r <= s.l) return s.out;
        switch (form) {
            case BOWL -> s.bowl();
            case PLATE -> s.plate();
            case BOTTLE -> s.bottle();
            case CUP -> s.cup();
            case LUMP -> s.lump();
            case LOAF -> s.loaf();
            case INGOT -> s.ingot();
            case GEM -> s.gem();
            case BUCKET -> s.bucket();
            case BOOK -> s.book();
            default -> throw new IllegalArgumentException("not made of boxes: " + form);
        }
        return s.out;
    }

    // ---- pieces of the picture ----

    /** The largest piece without a hole between these rows; the dark outline counts for little. */
    private Cut piece(int top, int bottom) { return piece(l, r, top, bottom, 1, 99); }
    private Cut piece(int left, int right, int top, int bottom, int least, int most) {
        top = Math.max(t, top); bottom = Math.min(b, bottom); left = Math.max(l, left); right = Math.min(r, right);
        Cut best = null; float worth = -1;
        for (int y = top; y < bottom; y++) for (int x = left; x < right; x++) {
            int wide = right - x;
            for (int h = 1; y + h <= bottom && h <= most; h++) {
                int w = 0;
                while (w < wide && on[y + h - 1][x + w] == on[y][x] && on[y][x] >= 0) w++;
                wide = Math.min(wide, w);
                if (wide == 0) break;
                int use = Math.min(wide, most);
                if (use < least || h < least) continue;
                float v = Math.min(use, h * 1.6F) * Math.min(h, use * 1.6F);
                for (int j = 0; j < h; j++) for (int i = 0; i < use; i++) if (edge(x + i, y + j)) v -= 0.75F;
                if (v > worth) { worth = v; best = new Cut(x, y, use, h); }
            }
        }
        if (best != null) return best;
        // nothing of that size: the fullest single pixel there is
        for (int y = Math.max(0, top); y < Math.min(n, Math.max(bottom, top + 1)); y++) for (int x = l; x < r; x++) if (on[y][x] >= 0) return new Cut(x, y, 1, 1);
        return least > 1 ? piece(left, right, top, bottom, 1, most) : any();
    }
    private Cut any() { for (int y = (t + b) / 2; y < b; y++) for (int x = l; x < r; x++) if (on[y][x] >= 0) return new Cut(x, y, 1, 1); for (int y = t; y < b; y++) for (int x = l; x < r; x++) if (on[y][x] >= 0) return new Cut(x, y, 1, 1); throw new IllegalStateException(); }
    private boolean edge(int x, int y) {
        for (int d = 0; d < 4; d++) { int u = x + (d == 0 ? 1 : d == 1 ? -1 : 0), v = y + (d == 2 ? 1 : d == 3 ? -1 : 0); if (u < 0 || v < 0 || u >= n || v >= n || on[v][u] < 0) return true; }
        return false;
    }
    private int[] mean(Cut c) {
        int[] s = new int[3];
        for (int y = c.y; y < c.y + c.h; y++) for (int x = c.x; x < c.x + c.w; x++) { int p = colour[y][x]; s[0] += p >> 16 & 255; s[1] += p >> 8 & 255; s[2] += p & 255; }
        for (int i = 0; i < 3; i++) s[i] /= c.w * c.h;
        return s;
    }
    private static int far(int[] a, int[] b) { return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]); }

    /** Small pieces whose colours differ most from this one and from each other: what lies on top. */
    private List<Cut> bits(Cut base, int top, int bottom, int count) {
        List<Cut> all = new ArrayList<>(), chosen = new ArrayList<>();
        int s = Math.max(2, Math.round(2 * k));
        for (int y = Math.max(t, top); y + s <= Math.min(b, bottom); y++) for (int x = l; x + s <= r; x++) {
            boolean whole = true;
            for (int j = 0; j < s; j++) for (int i = 0; i < s; i++) whole &= on[y + j][x + i] == on[y][x] && on[y][x] >= 0 && (j > 0 || t == y || true);
            if (whole && !(edge(x, y) && edge(x + s - 1, y + s - 1))) all.add(new Cut(x, y, s, s));
        }
        List<int[]> seen = new ArrayList<>(List.of(mean(base)));
        while (chosen.size() < count && !all.isEmpty()) {
            Cut best = null; int d = -1;
            for (Cut c : all) { int m = 9999; int[] a = mean(c); for (int[] o : seen) m = Math.min(m, far(a, o)); if (m > d) { d = m; best = c; } }
            chosen.add(best); seen.add(mean(best)); all.remove(best);
        }
        while (chosen.size() < count) chosen.add(base);
        return chosen;
    }

    // ---- boxes ----

    /** One box, every side covered with the same piece. Sides longer than the piece show it stretched, shorter ones a part of it, so that its pixels stay about as large as the item's. */
    private void box(float x0, float y0, float z0, float x1, float y1, float z1, Cut side, Cut top) {
        if (x1 - x0 < 0.05F || y1 - y0 < 0.05F || z1 - z0 < 0.05F) return;
        face(Shape.WEST, x0, z0, z1, y0, y1, side); face(Shape.EAST, x1, z0, z1, y0, y1, side);
        face(Shape.BACK, z0, x0, x1, y0, y1, side); face(Shape.FRONT, z1, x0, x1, y0, y1, side);
        face(Shape.UP, y1, x0, x1, z0, z1, top); face(Shape.DOWN, y0, x0, x1, z0, z1, side);
    }
    private void face(int dir, float at, float a0, float a1, float b0, float b1, Cut c) {
        float w = Math.min(c.w, Math.max(1, a1 - a0)), h = Math.min(c.h, Math.max(1, b1 - b0)), u = c.x + (c.w - w) / 2;
        out.add(new Face(dir, on[c.y][c.x], at, a0, a1, b0, b1, u, u + w, dir == Shape.UP || dir == Shape.DOWN ? c.y : c.y + h, dir == Shape.UP || dir == Shape.DOWN ? c.y + h : c.y));
    }
    private void box(float x0, float y0, float z0, float x1, float y1, float z1, Cut c) { box(x0, y0, z0, x1, y1, z1, c, c); }
    /** Around the middle, sizes in sixteenths. */
    private void put(float x, float y, float z, float w, float h, float d, Cut side, Cut top) { float m = n / 2F; box(m + (x - w / 2) * k, y * k, (z - d / 2) * k, m + (x + w / 2) * k, (y + h) * k, (z + d / 2) * k, side, top); }
    private void put(float x, float y, float z, float w, float h, float d, Cut c) { put(x, y, z, w, h, d, c, c); }

    // ---- plans ----

    /** The row where the vessel begins: the broadest, and the lowest of those. */
    private int rim() {
        int best = t, wide = 0;
        for (int y = t; y < b; y++) { int c = 0; for (int x = 0; x < n; x++) if (on[y][x] >= 0) c++; if (c >= wide) { wide = c; best = y; } }
        // a bowl's widest rows are its rim: go up again while they stay as wide
        while (best > t + 1 && width(best - 1) >= wide - 1 && best > (t + b) / 2) best--;
        return Math.clamp(best, t + (b - t) / 4, b - Math.max(2, (b - t) / 4));
    }
    private int width(int y) { int c = 0; for (int x = 0; x < n; x++) if (on[y][x] >= 0) c++; return c; }

    private void bowl() {
        int rim = rim();
        Cut wood = piece(Math.max(rim + 1, b - Math.max(2, (b - t) / 3)), b), food = piece(l + 1, r - 1, t, rim + 1, 2, 7);
        put(0, 1, 0, 6, 1, 6, wood);
        put(0, 2, 0, 9, 1, 9, wood);
        for (int s = -1; s <= 1; s += 2) { put(5 * s, 3, 0, 1, 3, 11, wood); put(0, 3, 5 * s, 9, 3, 1, wood); }
        float level = 2.2F * (1 - eaten);
        if (eaten < 1) put(0, 3, 0, 9, 0.3F + level, 9, food);
        List<Cut> top = bits(food, t, rim + 1, 3);
        float y = 3.3F + level;
        if (eaten < 0.25F) put(-1.8F, y, -1.2F, 3.5F, 1.5F, 3.5F, top.get(0));
        if (eaten < 0.5F) put(2, y, 1.4F, 3, 1.2F, 3, top.get(1));
        if (eaten < 0.75F) put(-1.4F, y, 2.6F, 2, 0.8F, 2, top.get(2));
    }

    private void plate() {
        int low = b - Math.max(1, Math.round((b - t) / 5F));
        Cut dish = piece(low, b), food = piece(l + 1, r - 1, t, low, 2, 8);
        put(0, 1, 0, 8, 0.7F, 8, dish);
        put(0, 1.7F, 0, 12, 0.8F, 12, dish);
        List<Cut> top = bits(food, t, low, 3);
        float full = 1 - eaten;
        if (eaten < 1) { float w = 7 * Math.max(0.3F, full); put(-3.5F + w / 2, 2.5F, -1, w, 2.5F, 5.5F, food); }
        if (eaten < 0.7F) put(2.2F, 2.5F, 3.2F, 3, 2, 2.5F, top.get(0));
        if (eaten < 0.45F) put(-2.4F, 2.5F, 3.4F, 3, 1.4F, 2.2F, top.get(1));
        if (eaten < 0.25F) put(-1, 5, -1, 2.5F, 1, 2.5F, top.get(2));
    }

    private void bottle() {
        // the neck: the rows at the top that are clearly narrower than the belly
        int wide = 0; for (int y = t; y < b; y++) wide = Math.max(wide, width(y));
        int belly = t; while (belly < b - 2 && width(belly) < wide * 0.72F) belly++;
        float w = Math.clamp(wide / k * 0.85F, 4, 9), high = Math.max(8, (b - t) / k), foot = 1;
        float neck = belly > t ? Math.clamp((belly - t) / k, 2, 5) : 1.5F, body = Math.clamp(high - neck, 4, 9);
        Cut glass = piece(belly, b), cork = belly > t ? piece(l, r, t, Math.max(t + 1, (t + belly + 1) / 2), 1, 5) : piece(t, t + Math.max(1, (b - t) / 5)), throat = belly > t + 1 ? piece((t + belly) / 2, belly) : glass;
        rows(w, foot, body, belly, glass);
        put(0, foot + body, 0, w * 0.75F, 0.8F, w * 0.75F, throat);
        float narrow = Math.max(2, w * 0.45F);
        put(0, foot + body + 0.8F, 0, narrow, neck - 1.4F, narrow, throat);
        put(0, foot + body + neck - 0.6F, 0, narrow + 0.6F, 1.2F, narrow + 0.6F, cork);
    }
    /** The belly. While it is drunk the upper rows are the empty bottle's, which is another picture: each part gets a piece of its own. */
    private void rows(float w, float foot, float body, int belly, Cut glass) {
        int kind = on[Math.min(b - 1, belly + (b - belly) / 2)][(l + r) / 2], change = -1;
        for (int y = belly + 1; y < b; y++) { int x = (l + r) / 2; if (on[y][x] >= 0 && on[y - 1][x] >= 0 && on[y][x] != on[y - 1][x]) change = y; }
        if (change < 0) { put(0, foot, 0, w, body, w, glass); return; }
        float part = body * (b - change) / (b - belly);
        put(0, foot, 0, w, part, w, piece(change, b));
        put(0, foot + part, 0, w, body - part, w, piece(belly, change));
    }

    private void cup() {
        int top = t + Math.max(1, (b - t) / 3);
        Cut clay = piece(l, r, top, b, 2, 7), drink = piece(l + 1, r - 1, t, top + 1, 1, 6);
        put(0, 1, 0, 6, 1, 6, clay);
        for (int s = -1; s <= 1; s += 2) { put(3 * s, 1.5F, 0, 1, 6.5F, 7, clay); put(0, 1.5F, 3 * s, 5, 6.5F, 1, clay); }
        if (eaten < 1) put(0, 2, 0, 5, 0.4F + 4.8F * (1 - eaten), 5, drink);
        put(4.4F, 5.5F, 0, 1.8F, 1, 1.4F, clay); put(5.2F, 3.5F, 0, 1, 2, 1.4F, clay); put(4.4F, 2.5F, 0, 1.8F, 1, 1.4F, clay);
    }

    /** Fruit, dumplings, buns: a block with its edges taken off, and a stalk if the picture has one. */
    private void lump() {
        int wide = 0; for (int y = t; y < b; y++) wide = Math.max(wide, width(y));
        int from = t; while (from < b - 3 && width(from) < wide * 0.6F) from++;
        Cut skin = piece(l, r, from, b, 2, 10);
        float w = Math.clamp(wide / k * 0.78F, 3.5F, 10), h = Math.clamp((b - from) / k * 0.82F, 3, 10), in = Math.max(0.8F, w * 0.13F);
        float keep = 1 - eaten * 0.8F, x1 = w * keep;                     // bitten off from the right, the upper half deeper
        slab(w, 1, in, w - 2 * in, x1 - 2 * in, skin); slab(w, 1 + in, h - 2 * in, w, x1, skin); slab(w, 1 + h - in, in, w - 2 * in, (eaten > 0 ? x1 * 0.7F : x1) - 2 * in, skin);
        if (from > t && eaten < 0.35F) {
            Cut stalk = piece(l, r, t, from, 1, 3);
            float up = Math.clamp((from - t) / k, 1, 3.5F), thick = Math.clamp(width(t + (from - t) / 2) / k * 0.4F, 1, 3);
            put(0, 1 + h, 0, thick, up, thick, stalk);
        }
    }
    private void slab(float w, float y, float h, float deep, float left, Cut c) { if (left > 0.3F) put(-w / 2 + (w - deep) / 2 + left / 2, y, 0, left, h, deep, c); }

    private void ingot() {
        Cut metal = piece(l, r, t, b, 2, 9);
        put(0, 1, 0, 12, 1.2F, 6, metal); put(0, 2.2F, 0, 11, 1.4F, 5, metal); put(0, 3.6F, 0, 9.5F, 0.6F, 3.6F, metal);
    }

    private void gem() {
        int mid = (t + b) / 2;
        Cut low = piece(l, r, mid, b, 1, 7), high = piece(l, r, t, mid + 1, 1, 7);
        put(0, 1, 0, 2, 1.5F, 2, low); put(0, 2.5F, 0, 5, 1.5F, 5, low); put(0, 4, 0, 8, 2.5F, 8, high, high); put(0, 6.5F, 0, 6, 1.5F, 6, high);
    }

    private void bucket() {
        int half = t + (b - t) / 2;
        Cut metal = piece(l, r, half, b, 2, 8), in = piece(l + 1, r - 1, t, half, 2, 6);
        for (Cut c : bits(metal, t, half, 1)) if (far(mean(c), mean(metal)) > far(mean(in), mean(metal)) + 60) in = c;
        put(0, 1, 0, 7, 1, 7, metal);
        for (int s = -1; s <= 1; s += 2) { put(4 * s, 1.5F, 0, 1, 7.5F, 9, metal); put(0, 1.5F, 4 * s, 7, 7.5F, 1, metal); }
        put(0, 2, 0, 7, 5.8F, 7, in);
        for (int s = -1; s <= 1; s += 2) put(4.4F * s, 8, 0, 0.8F, 4, 1, metal);
        put(0, 12, 0, 8, 0.8F, 1, metal);
    }

    private void book() {
        Cut cover = piece(l, r, t, b, 2, 9), pages = cover; int light = -1;
        for (int y = t; y < b; y++) for (int x = l; x < r; x++) if (on[y][x] >= 0) { int[] m = mean(new Cut(x, y, 1, 1)); int v = Math.min(m[0], Math.min(m[1], m[2])); if (v > light) { light = v; pages = new Cut(x, y, 1, 1); } }
        put(0, 1, 0, 9, 0.7F, 11, cover); put(0.2F, 1.7F, 0, 8, 1.8F, 10.2F, pages); put(0, 3.5F, 0, 9, 0.7F, 11, cover); put(-4.2F, 1.7F, 0, 0.6F, 1.8F, 11, cover);
    }

    /** Bread: long, with a lighter cut end when it is eaten. */
    private void loaf() {
        Cut crust = piece(l, r, t, b, 2, 10);
        float len = 13 * (1 - eaten * 0.8F), x = -6.5F + len / 2;
        put(x, 1, 0, len, 1, 5, crust); put(x, 2, 0, Math.max(0.5F, len + (eaten > 0 ? -0.8F : 1)), 2.5F, 6, crust); put(x, 4.5F, 0, len, 1.2F, 5, crust);
        for (int i = -1; i <= 1; i++) if (i * 3.6F + 0.6F < -6.5F + len) put(i * 3.6F, 5.7F, 0, 1.2F, 0.4F, 4, piece(l, r, t, (t + b) / 2, 1, 4));
    }
}
