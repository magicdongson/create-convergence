// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** The picture of a food, or of another item: its pixels, how it is held, and what is left of it after a bite. A food with a model of its own is drawn whole. */
public final class Food {
    private record Layer(TextureAtlasSprite sprite, int index, boolean[][] on) {}
    private static final int MOST = 32;
    private static final Map<BakedModel, Food> KNOWN = new IdentityHashMap<>();

    private final List<Layer> layers = new ArrayList<>();
    private final int n;             // little blocks along each side
    private final boolean solid;
    private final boolean[][] any;
    private int cells;
    final boolean flip;              // the handle is at the lower left: turn it to the hand
    final float holdX, holdY;        // where a hand holds it, from the middle, with the handle to the right
    final int color;

    /** Has a model of its own, not a flat picture. */
    public boolean solid() { return solid; }
    public int cells() { return cells; }
    /** The part of the square the picture fills. */
    public float share() { return cells / (float) (n * n); }

    public static Food of(ItemStack s) {
        var mc = Minecraft.getInstance();
        BakedModel m = mc.getItemRenderer().getItemModelShaper().getItemModel(s);
        return of(s, m.getOverrides().resolve(m, s, mc.level, mc.player, 0));
    }
    static Food of(ItemStack s, BakedModel m) {
        Food f = KNOWN.get(m);
        if (f == null) KNOWN.put(m, f = new Food(m, s));
        return f;
    }
    static void forget() { KNOWN.clear(); }

    final BakedModel model;          // the game's own
    private final ItemStack box;     // what is left over
    private Food boxed;              // its picture, if it is the same vessel
    private boolean asked;

    private Food(BakedModel own, ItemStack s) {
        model = own; box = new ItemStack(Kind.left(s));
        BakedModel m = own.applyTransform(ItemDisplayContext.GUI, new PoseStack(), false);
        Map<TextureAtlasSprite, Integer> seen = new LinkedHashMap<>();
        if (!m.isCustomRenderer() && !m.isGui3d()) {
            var r = RandomSource.create(42);
            for (BakedModel pass : m.getRenderPasses(s, true)) for (int d = -1; d < 6; d++) for (BakedQuad q : pass.getQuads(null, d < 0 ? null : Direction.from3DDataValue(d), r)) seen.putIfAbsent(q.getSprite(), q.getTintIndex());
        }
        solid = seen.isEmpty();
        int side = 1;
        for (var t : seen.keySet()) side = Math.max(side, Math.min(MOST, t.contents().width()));
        n = side;
        any = new boolean[n][n];
        long[] sum = new long[4];
        for (var e : seen.entrySet()) {
            var c = e.getKey().contents();
            int tint = e.getValue() < 0 ? -1 : Minecraft.getInstance().getItemColors().getColor(s, e.getValue()) | 0xFF000000;
            boolean[][] on = new boolean[n][n];
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
                int px = (int) ((x + 0.5F) * c.width() / n), py = (int) ((y + 0.5F) * c.height() / n);
                if (c.isTransparent(0, px, py)) continue;
                on[y][x] = true;
                if (!any[y][x]) { any[y][x] = true; cells++; }
                int abgr = e.getKey().getPixelRGBA(0, px, py), R = abgr & 255, G = abgr >> 8 & 255, B = abgr >> 16 & 255;
                int w = 1 + Math.max(R, Math.max(G, B)) - Math.min(R, Math.min(G, B)) + (y < n / 2 ? 60 : 0);  // strong colours and the upper half: the food, not its bowl
                sum[0] += (long) w * R * FastColor.ARGB32.red(tint) / 255; sum[1] += (long) w * G * FastColor.ARGB32.green(tint) / 255; sum[2] += (long) w * B * FastColor.ARGB32.blue(tint) / 255; sum[3] += w;
            }
            layers.add(new Layer(e.getKey(), e.getValue(), on));
        }
        color = sum[3] == 0 ? 0xFFC08850 : FastColor.ARGB32.color(255, (int) (sum[0] / sum[3]), (int) (sum[1] / sum[3]), (int) (sum[2] / sum[3]));
        int l = 0, r = 0;
        for (int y = n / 2; y < n; y++) for (int x = 0; x < n; x++) if (any[y][x]) { if (x < n / 2) l++; else r++; }
        // a bone or a stalk is thinner than the food, so the lighter lower corner is the handle; it has to reach into the corner
        boolean up = l > 0 && l < r * 0.85F;
        // a skewer runs slantwise, and is held at the lower end of the slant
        if (Kind.stick(s)) {
            int rise = 0, fall = 0;
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (any[y][x]) { if ((x < n / 2) == (y >= n / 2)) rise++; else fall++; }
            up = rise > fall;
        }
        flip = up;
        float best = -9, hx = 0.2F, hy = -0.2F;
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (any[y][x]) {
            float cx = (x + 0.5F) / n - 0.5F, cy = 0.5F - (y + 0.5F) / n;
            if (flip) cx = -cx;
            if (cx - cy > best) { best = cx - cy; hx = cx; hy = cy; }
        }
        holdX = hx; holdY = hy;
    }

    /** Is this pixel still there after so much of it is eaten? Counted from the corner away from the hand, with the marks of teeth. */
    private boolean there(boolean[][] on, int x, int y, float eaten, boolean straight) {
        if (x < 0 || y < 0 || x >= n || y >= n || !on[y][x]) return false;
        if (eaten <= 0) return true;
        float cx = (x + 0.5F) / n, cy = (y + 0.5F) / n;
        if (flip) cx = 1 - cx;
        float along = (cx + cy) / 2, across = cx - cy;
        if (!straight) along += 0.05F * (float) Math.cos(across * 17) - 0.18F * across * across;
        return along > 0.1F + eaten * 0.75F;
    }
    /** How many little blocks are left, for the test. */
    public int left(float eaten) { int c = 0; for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (there(any, x, y, eaten, false)) c++; return c; }

    /** Which layer is seen at each pixel, the last one on top. */
    private int[][] seen() {
        int[][] on = new int[n][n];
        for (int[] r : on) java.util.Arrays.fill(r, -1);
        for (int l = 0; l < layers.size(); l++) for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (layers.get(l).on[y][x]) on[y][x] = l;
        return on;
    }
    float lean() { return Shape.lean(seen()); }

    /** The picture of what is left over, a bowl or a bottle, or null. */
    private Food vessel() {
        if (asked) return boxed;
        asked = true;
        if (box.isEmpty() || solid) return null;
        Food e = of(box);
        return boxed = e.solid || e.cells() == 0 || e == this ? null : e;
    }
    /** Is something of it seen to go while it is eaten? For the test as well. */
    public boolean empties() { return !solid && (box.isEmpty() || vessel() != null); }

    /** Where the parts of the vessel's picture belong on this one. A bowl keeps its proportions and stands on the same ground; a bottle fills the outline. */
    private record Onto(float kx, float ky, int ax, int ay, int bx, int by, int n) {
        float u(float x) { return bx + (x - ax) * kx; }
        float v(float y) { return by - (ay - y) * ky; }
    }
    /** left, top, right and bottom of what is drawn */
    private static int[] edges(int[][] on) {
        int[] r = {on.length, on.length, 0, 0};
        for (int y = 0; y < on.length; y++) for (int x = 0; x < on.length; x++) if (on[y][x] >= 0) { r[0] = Math.min(r[0], x); r[1] = Math.min(r[1], y); r[2] = Math.max(r[2], x + 1); r[3] = Math.max(r[3], y + 1); }
        return r;
    }

    /** The faces of its body with so much eaten. Where a bowl or bottle is left over, its content sinks and the empty one shows; else bites are taken off. */
    void body(Forms.Look look, float eaten, boolean straight, java.util.function.ObjIntConsumer<BakedQuad> to) {
        int[][] on = seen(); boolean[][] gone = null; Food v = eaten > 0 ? vessel() : null; Onto onto = null; int[] a = edges(on);
        if (v != null && (!look.form().boxes() || look.form() == Shape.Form.BOTTLE)) {
            int[][] under = v.seen(); int[] b = edges(under); boolean dish = look.form().dish();
            float kx = (b[2] - b[0]) / (float) (a[2] - a[0]), ky = dish ? kx : (b[3] - b[1]) / (float) (a[3] - a[1]);
            onto = new Onto(kx, ky, a[0], a[3], b[0], b[3], v.n);
            float level = a[1] + eaten * (a[3] - a[1]);
            for (int y = 0; y < n && y < level; y++) for (int x = 0; x < n; x++) if (on[y][x] >= 0) {
                int ux = (int) onto.u(x + 0.5F), uy = (int) Math.floor(onto.v(y + 0.5F));
                if (dish && uy < b[1]) on[y][x] = -1;
                else if (ux >= 0 && uy >= 0 && ux < v.n && uy < v.n && under[uy][ux] >= 0) on[y][x] = layers.size() + under[uy][ux];
            }
        } else if (eaten > 0 && box.isEmpty() && !look.form().boxes()) {
            for (float e = eaten; ; e -= 0.04F) { // the last bite stays until the game says it is eaten
                gone = new boolean[n][n]; int still = 0;
                for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (any[y][x] && !(gone[y][x] = !there(any, x, y, e, straight))) still++;
                if (e <= 0.04F || still >= Math.max(3, cells / 10)) break;
            }
        } else if (eaten > 0 && look.form() == Shape.Form.DISH) { // the plate has a model of its own: the food on it goes down
            for (int y = 0; y < a[1] + eaten * (a[3] - a[1]) * 0.5F; y++) java.util.Arrays.fill(on[y], -1);
        }
        if (look.form().boxes()) {
            int[][] rgb = colours(on, v);
            // what is not in a vessel gets smaller by its plan, not by the marks of teeth
            for (Shape.Face f : Boxes.of(on, rgb, look.form(), look.form() == Shape.Form.BOTTLE ? 0 : eaten)) {
                boolean mine = f.layer() < layers.size(); Layer l = mine ? layers.get(f.layer()) : v.layers.get(f.layer() - layers.size());
                to.accept(bake(f, l, mine ? null : onto), f.dir());
            }
            return;
        }
        for (Shape.Face f : Shape.of(on, gone, look.form(), look.most() * n / 16)) {
            boolean mine = f.layer() < layers.size(); Layer l = mine ? layers.get(f.layer()) : v.layers.get(f.layer() - layers.size());
            to.accept(bake(f, l, mine ? null : onto), f.dir());
        }
    }
    /** The colour of each pixel, for choosing pieces of the picture. */
    private int[][] colours(int[][] on, Food v) {
        int[][] c = new int[n][n];
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) if (on[y][x] >= 0 && on[y][x] < layers.size()) {
            var t = layers.get(on[y][x]).sprite; int w = t.contents().width(), h = t.contents().height(), p = t.getPixelRGBA(0, (int) ((x + 0.5F) * w / n), (int) ((y + 0.5F) * h / n));
            c[y][x] = (p & 255) << 16 | p & 0xFF00 | p >> 16 & 255;
        }
        return c;
    }
    private static final Direction[] SIDES = {Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH};
    private BakedQuad bake(Shape.Face f, Layer l, Onto onto) {
        // corners around the face, against the clock seen from outside
        boolean forward = f.dir() == Shape.WEST || f.dir() == Shape.DOWN || f.dir() == Shape.FRONT;
        int[] v = new int[32]; Direction d = SIDES[f.dir()]; float in = 0.02F;
        int normal = (d.getStepX() * 127 & 255) | (d.getStepY() * 127 & 255) << 8 | (d.getStepZ() * 127 & 255) << 16;
        for (int i = 0; i < 4; i++) {
            int c = forward ? i : 3 - i;
            boolean ha = c == 1 || c == 2, hb = c >= 2;
            float a = ha ? f.a1() : f.a0(), b = hb ? f.b1() : f.b0(), u = ha ? f.u1() : f.u0(), w = hb ? f.v1() : f.v0(), x, y, z;
            u += u == Math.min(f.u0(), f.u1()) ? in : -in; w += w == Math.min(f.v0(), f.v1()) ? in : -in;
            if (f.dir() < 2) { x = f.at(); y = b; z = a + n / 2F; } else if (f.dir() < 4) { x = a; y = f.at(); z = b + n / 2F; } else { x = a; y = b; z = f.at() + n / 2F; }
            int o = i * 8;
            v[o] = Float.floatToRawIntBits(x / n); v[o + 1] = Float.floatToRawIntBits(y / n); v[o + 2] = Float.floatToRawIntBits(z / n); v[o + 3] = -1;
            if (onto != null) { u = Mth.clamp(onto.u(u), in, onto.n - in); w = Mth.clamp(onto.v(w), in, onto.n - in); }
            int m = onto == null ? n : onto.n;
            v[o + 4] = Float.floatToRawIntBits(l.sprite.getU(u / m)); v[o + 5] = Float.floatToRawIntBits(l.sprite.getV(w / m)); v[o + 7] = normal;
        }
        return new BakedQuad(v, l.index, d, l.sprite, true, false);
    }
    /** The same face for a slot. The light there falls from the front, so the many small sides of a round thing would be dark stripes: they are lit as if they were half turned to the viewer. */
    static BakedQuad slot(BakedQuad q) {
        Direction d = q.getDirection(); if (d == Direction.SOUTH) return q;
        int[] v = q.getVertices().clone(); int normal = d.getStepX() * 70 & 255 | (d.getStepY() * 70 & 255) << 8 | 105 << 16;
        for (int i = 0; i < 4; i++) v[i * 8 + 7] = normal;
        return new BakedQuad(v, q.getTintIndex(), d, q.getSprite(), q.isShade(), q.hasAmbientOcclusion());
    }

    /** Draws it around the origin, one block wide, facing +z, with the handle to the lower right. */
    void draw(PoseStack ps, MultiBufferSource buf, ItemStack s, int light, float eaten, boolean straight) {
        ps.pushPose();
        if (solid) {
            var mc = Minecraft.getInstance();
            float k = 1 - 0.45F * eaten;
            ps.scale(k, k, k);
            mc.getItemRenderer().renderStatic(mc.player, s, ItemDisplayContext.GUI, false, ps, buf, mc.level, light, OverlayTexture.NO_OVERLAY, 0);
        } else {
            Body b = Body.of(s, this).after(Mealtime.bites() ? eaten : 0, straight);
            if (flip) ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
            ps.translate(-0.5F, -0.5F, -0.5F);
            VertexConsumer v = buf.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
            for (BakedQuad q : b.quads()) {
                int c = q.isTinted() ? Minecraft.getInstance().getItemColors().getColor(s, q.getTintIndex()) : -1;
                v.putBulkData(ps.last(), q, (c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F, 1, light, OverlayTexture.NO_OVERLAY, true);
            }
        }
        ps.popPose();
    }

    static void quad(VertexConsumer v, PoseStack.Pose p, int color, int light, float nx, float ny, float nz, float... c) {
        for (int i = 0; i < 20; i += 5) v.addVertex(p, c[i], c[i + 1], c[i + 2]).setColor(color).setUv(c[i + 3], c[i + 4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, ny, nz);
    }
}
