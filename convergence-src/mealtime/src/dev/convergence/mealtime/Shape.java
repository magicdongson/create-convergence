// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import java.util.ArrayList;
import java.util.List;

/** Makes a body out of a flat picture: how far each pixel stands out to the front and to the back, and the faces around that. Knows nothing of the game, so that Preview.java can show it without one.
 *  Lengths are in pixels of the picture; x to the right, y up, z to the viewer, the middle of the body at z 0. Every face takes its colours from the picture itself. */
public final class Shape {
    /** ROUND turns the outline around its upright middle: fruit, buns, jars, cups. DISH as well, with the food in it seen from above in the picture and so flattened. PUFF swells from the edge to the middle: roots, meat, skewers.
     *  SLAB is flat with soft edges: slices, fillets, biscuits.
     *  STEP keeps the outline and has one even thickness, with thin parts and the edge half as thick: meat, roots, skewers, tools.
     *  The rest are made of a few boxes, see {@link Boxes}. */
    public enum Form {
        ROUND, DISH, PUFF, SLAB, STEP, BOWL, PLATE, BOTTLE, CUP, LUMP, LOAF, INGOT, GEM, BUCKET, BOOK;
        public boolean boxes() { return ordinal() >= BOWL.ordinal(); }
        /** Stands on its foot and is turned to be seen, instead of looking at the viewer as the picture did. */
        public boolean stands() { return this == ROUND || this == DISH || boxes(); }
        public boolean dish() { return this == DISH || this == BOWL || this == PLATE; }
    }

    public static final int WEST = 0, EAST = 1, DOWN = 2, UP = 3, BACK = 4, FRONT = 5;
    /** One face: corners in pixels, texture in pixels of the picture's layer. For WEST and EAST a is z and b is y, for UP and DOWN a is x and b is z, else a is x and b is y. u goes with a, v with b. */
    public record Face(int dir, int layer, float at, float a0, float a1, float b0, float b1, float u0, float u1, float v0, float v1) {}

    private final int n;
    /** Which layer is seen at a pixel, -1 for none. Row 0 is the top. */
    private final int[][] on;
    private final float[][] depth;
    private final float[] top;       // upper edge of each row; top[n] is the lower edge of the last
    private final float[] middle;    // of the turned part of a row, or -1
    private final int[] left, right; // of that part
    private final boolean[][] cut;   // bitten off here
    private final List<Face> out = new ArrayList<>();

    private Shape(int[][] on, boolean[][] gone, Form form, float most) {
        n = on.length; this.on = new int[n][n]; cut = gone;
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) this.on[y][x] = gone != null && gone[y][x] ? -1 : on[y][x];
        depth = new float[n][n]; top = new float[n + 1]; middle = new float[n]; left = new int[n]; right = new int[n];
        java.util.Arrays.fill(middle, -1);
        for (int y = 0; y <= n; y++) top[y] = n - y;
        if (form == Form.STEP) step(on, most); else if (form == Form.ROUND || form == Form.DISH) turn(on, form == Form.DISH); else swell(on, form == Form.SLAB, most);
        if (gone != null) for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (gone[y][x]) depth[y][x] = 0;
    }

    /** on: the layer seen at each pixel, or -1. gone: what is bitten off, or null. most: how thick a PUFF or SLAB may get to either side. */
    public static List<Face> of(int[][] on, boolean[][] gone, Form form, float most) {
        Shape s = new Shape(on, gone, form, most);
        s.fronts(); s.sides(); s.tops();
        return s.out;
    }

    private static float half(float v) { return Math.max(0.5F, Math.round(v * 2) / 2F); }

    /** One thickness for all that is broad, half of it for the rim of a broad thing and for what is thin, such as a handle, a bone or a stalk. */
    private void step(int[][] on, float most) {
        float[][] d = distance(on); float unit = n / 16F, thin = Math.max(0.5F * unit, half(most / 2));
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (on[y][x] >= 0) {
            float near = 0;   // the thickest spot next to it: a rim belongs to something broad, a handle does not
            int reach = Math.max(1, Math.round(unit));
            for (int v = Math.max(0, y - reach); v <= Math.min(n - 1, y + reach); v++) for (int u = Math.max(0, x - reach); u <= Math.min(n - 1, x + reach); u++) near = Math.max(near, d[v][u]);
            boolean broad = near >= 1.9F * unit;
            depth[y][x] = broad && d[y][x] > 0.6F * unit ? half(most) : thin;
        }
    }

    private void swell(int[][] on, boolean slab, float most) {
        float[][] d = distance(on); float widest = 0;
        for (float[] r : d) for (float v : r) widest = Math.max(widest, v);
        float cap = Math.min(widest, most);
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (on[y][x] >= 0) {
            float t = slab ? Math.min(1, d[y][x] / 1.4F) : 1 - d[y][x] / widest;
            depth[y][x] = slab ? half(cap * t) : half(cap * (float) Math.sqrt(1 - t * t));
        }
    }
    /** From the middle of each pixel to the nearest one that is empty, less half a pixel. */
    private float[][] distance(int[][] on) {
        float[][] d = new float[n][n];
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (on[y][x] >= 0) {
            float best = 1e9F;
            for (int v = -1; v <= n; v++) for (int u = -1; u <= n; u++) if (u < 0 || v < 0 || u >= n || v >= n || on[v][u] < 0) best = Math.min(best, (u - x) * (u - x) + (v - y) * (v - y));
            d[y][x] = (float) Math.sqrt(best) - 0.5F;
        }
        return d;
    }

    private void turn(int[][] on, boolean dish) {
        // the axis is the middle of the broad rows
        double sum = 0, weight = 0; int broad = 0;
        for (int y = 0; y < n; y++) { int[] r = run(on, y, -1); if (r == null) continue; double w = r[1] - r[0] + 1; broad = Math.max(broad, (int) w); w *= w; sum += (r[0] + r[1] + 1) / 2.0 * w; weight += w; }
        float axis = (float) (Math.round(sum / weight * 2) / 2.0);
        float[][] thin = distance(on);
        int rim = -1;
        for (int y = 0; y < n; y++) {
            int[] r = run(on, y, axis);
            if (r != null) {
                float m = (r[0] + r[1] + 1) / 2F, w = r[1] - r[0] + 1;
                // a stalk, a straw or a spoon beside the middle is no part of what is turned
                if (Math.abs(m - axis) <= 1.5F || w > broad * 0.6F) {
                    middle[y] = m; left[y] = r[0]; right[y] = r[1];
                    for (int x = r[0]; x <= r[1]; x++) { float o = x + 0.5F - m; depth[y][x] = half((float) Math.sqrt(Math.max(0, w * w / 4 - o * o))); }
                    if (w >= broad - 1 && rim < 0) rim = y;
                }
            }
            for (int x = 0; x < n; x++) if (on[y][x] >= 0 && depth[y][x] == 0) depth[y][x] = half(Math.min(1, thin[y][x]));
        }
        if (dish && rim > 0) { // the picture looks down on it: what stands above the rim is half as high as it seems
            for (int y = n - 1; y >= 0; y--) top[y] = top[y + 1] + (y < rim ? 0.5F : 1);
        }
    }
    /** The part of a row that belongs to the body: around the axis, or the broadest. */
    private int[] run(int[][] on, int y, float axis) {
        int[] best = null;
        for (int x = 0; x < n; x++) if (on[y][x] >= 0) {
            int a = x; while (x + 1 < n && on[y][x + 1] >= 0) x++;
            if (axis >= 0 && a <= axis && x + 1 >= axis) return new int[] {a, x};
            if (best == null || x - a > best[1] - best[0]) best = new int[] {a, x};
        }
        return best;
    }

    private float d(int x, int y) { return x < 0 || y < 0 || x >= n || y >= n ? 0 : depth[y][x]; }
    private int at(int x, int y) { return x < 0 || y < 0 || x >= n || y >= n ? -1 : on[y][x]; }
    private boolean bitten(int x, int y) { return cut != null && x >= 0 && y >= 0 && x < n && y < n && cut[y][x]; }
    private boolean turned(int x, int y) { return middle[y] >= 0 && x >= left[y] && x <= right[y]; }

    private void fronts() {
        boolean[][] done = new boolean[n][n];
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            if (done[y][x] || on[y][x] < 0) continue;
            float d = depth[y][x]; int l = on[y][x], w = 1, h = 1, u = seen(x, y);
            while (x + w < n && !done[y][x + w] && on[y][x + w] == l && depth[y][x + w] == d && seen(x + w, y) - u == (u == x ? w : 0)) w++;
            grow: while (y + h < n && top[y + h] - top[y + h + 1] == top[y] - top[y + 1]) {
                for (int i = 0; i < w; i++) if (done[y + h][x + i] || on[y + h][x + i] != l || depth[y + h][x + i] != d || seen(x + i, y + h) != seen(x + i, y)) break grow;
                h++;
            }
            for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) done[y + j][x + i] = true;
            int e = u == x ? x + w : u + 1;
            out.add(new Face(FRONT, l, d, x, x + w, top[y + h], top[y], u, e, y + h, y));
            out.add(new Face(BACK, l, -d, x, x + w, top[y + h], top[y], u, e, y + h, y));
        }
    }
    /** The column whose colour the front shows here. Where a turned body falls away by more than half, the side has begun: it takes its colours by depth, as sides() does, or the two would make stripes. */
    private int seen(int x, int y) {
        if (!turned(x, y)) return x;
        float o = x + 0.5F - middle[y], d = depth[y][x];
        if (Math.abs(o) <= d) return x;
        int u = (int) Math.floor(middle[y] + Math.signum(o) * Math.max(0, d - 0.5F));
        return u < left[y] || u > right[y] || on[y][u] != on[y][x] ? x : u;
    }

    private void sides() {
        for (int x = 0; x < n; x++) for (int way = -1; way <= 1; way += 2) for (int y = 0; y < n; y++) {
            float d = d(x, y), o = d(x + way, y);
            if (on[y][x] < 0 || o >= d) continue;
            boolean flesh = bitten(x + way, y), round = turned(x, y) && !flesh;
            int h = 1; // the same again below
            while (y + h < n && at(x, y + h) == on[y][x] && d(x, y + h) == d && d(x + way, y + h) == o && bitten(x + way, y + h) == flesh && turned(x, y + h) == turned(x, y) && middle[y + h] == middle[y]
                    && top[y + h] - top[y + h + 1] == top[y] - top[y + 1]) h++;
            int dir = way < 0 ? WEST : EAST; float edge = way < 0 ? x : x + 1;
            for (int s = o == 0 ? 0 : -1; s <= 1; s += o == 0 ? 2 : 2) {
                float z0 = o == 0 ? -d : s < 0 ? -d : o, z1 = o == 0 ? d : s < 0 ? -o : d;
                if (round && Math.min(Math.abs(z0), Math.abs(z1)) >= Math.abs(edge - middle[y]) && o > 0) out.add(new Face(dir, on[y][x], edge, z0, z1, top[y + h], top[y], x, x + 1, y + h, y));
                else if (round) { // the side looks like the front
                    float m = middle[y], a = Math.max(left[y], m + z0), b = Math.min(right[y] + 1, m + z1);
                    if (b - a < 0.4F) { a = Math.max(left[y], Math.min(right[y], (a + b) / 2 - 0.25F)); b = a + 0.5F; }
                    for (int from = (int) a, i = from; i < Math.ceil(b); i++) { // where another layer begins, another face
                        if (i + 1 < Math.ceil(b) && at(i + 1, y) == at(from, y)) continue;
                        float u0 = Math.max(a, from), u1 = Math.min(b, i + 1), k = (z1 - z0) / (b - a);
                        if (at(from, y) < 0) out.add(new Face(dir, on[y][x], edge, z0 + (u0 - a) * k, z0 + (u1 - a) * k, top[y + h], top[y], x, x + 1, y + h, y)); // bitten off there
                        else out.add(new Face(dir, at(from, y), edge, z0 + (u0 - a) * k, z0 + (u1 - a) * k, top[y + h], top[y], u0, u1, y + h, y));
                        from = i + 1;
                    }
                } else out.add(new Face(dir, on[y][x], edge, z0, z1, top[y + h], top[y], x, x + 1, y + h, y));
                if (o == 0) break;
            }
            y += h - 1;
        }
    }

    private void tops() {
        for (int y = 0; y < n; y++) for (int way = -1; way <= 1; way += 2) for (int x = 0; x < n; x++) {
            float d = d(x, y), o = d(x, y + way);
            if (on[y][x] < 0 || o >= d) continue;
            boolean flesh = bitten(x, y + way), round = turned(x, y) && !flesh;
            int w = 1;
            while (x + w < n && at(x + w, y) == on[y][x] && d(x + w, y) == d && d(x + w, y + way) == o && bitten(x + w, y + way) == flesh && turned(x + w, y) == turned(x, y)) w++;
            int dir = way < 0 ? UP : DOWN; float edge = way < 0 ? top[y] : top[y + 1];
            for (int s = o == 0 ? 1 : -1; s <= 1; s += 2) {
                float z0 = s < 0 || o == 0 ? -d : o, z1 = s < 0 ? -o : d;
                if (round && way < 0 && d >= 2) { // a lid: the outline at its rim, then what lies further in
                    for (float z = z0; z < z1; ) {
                        float in = Math.min(d - Math.abs(z + 0.5F), 3); float e = Math.min(z1, z + (Math.abs(z) + 1 < d - 3 && z + 1 <= 0 ? 1 : 1));
                        int v = y; while (v < y + (int) in && v + 1 < n && same(x, w, v + 1, on[y][x])) v++;
                        float e2 = e; while (e2 < z1) { float in2 = Math.min(d - Math.abs(e2 + 0.5F), 3); int v2 = y; while (v2 < y + (int) in2 && v2 + 1 < n && same(x, w, v2 + 1, on[y][x])) v2++; if (v2 != v) break; e2 = Math.min(z1, e2 + 1); }
                        out.add(new Face(dir, on[y][x], edge, x, x + w, z, e2, x, x + w, v, v + 1)); z = e2;
                    }
                } else out.add(new Face(dir, on[y][x], edge, x, x + w, z0, z1, x, x + w, y, y + 1));
            }
            x += w - 1;
        }
    }
    private boolean same(int x, int w, int y, int layer) { for (int i = x; i < x + w; i++) if (on[y][i] != layer) return false; return true; }

    /** How far the middle of the rows is from one upright line, in pixels: small for what stands upright. */
    public static float lean(int[][] on) {
        int n = on.length; double sum = 0, weight = 0, off = 0; int[][] r = new int[n][];
        for (int y = 0; y < n; y++) { int a = -1, b = -1; for (int x = 0; x < n; x++) if (on[y][x] >= 0) { if (a < 0) a = x; b = x; } if (a < 0) continue; r[y] = new int[] {a, b}; double w = b - a + 1; sum += (a + b + 1) / 2.0 * w; weight += w; }
        if (weight == 0) return 99;
        for (int[] q : r) if (q != null) off += Math.abs((q[0] + q[1] + 1) / 2.0 - sum / weight) * (q[1] - q[0] + 1);
        return (float) (off / weight);
    }
}
