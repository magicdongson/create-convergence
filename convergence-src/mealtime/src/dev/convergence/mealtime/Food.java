// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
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
import net.minecraft.world.item.ItemStack;

/** The picture of a food as little blocks, one for each pixel, so that bites can be taken out of it. A food with a model of its own is drawn whole. */
public final class Food {
    private record Layer(TextureAtlasSprite sprite, int tint, boolean[][] on) {}
    private static final int MOST = 32;
    private static final Map<BakedModel, Food> KNOWN = new WeakHashMap<>();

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
        BakedModel m = mc.getItemRenderer().getModel(s, mc.level, mc.player, 0);
        return KNOWN.computeIfAbsent(m, k -> new Food(k.applyTransform(ItemDisplayContext.GUI, new PoseStack(), false), s));
    }

    private Food(BakedModel m, ItemStack s) {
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
            layers.add(new Layer(e.getKey(), tint, on));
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

    /** Draws it around the origin, one block wide, facing +z, with the handle to the lower right. */
    void draw(PoseStack ps, MultiBufferSource buf, ItemStack s, int light, float eaten, boolean straight) {
        if (solid) {
            var mc = Minecraft.getInstance();
            ps.pushPose();
            float k = 1 - 0.45F * eaten;
            ps.scale(k, k, k);
            mc.getItemRenderer().renderStatic(mc.player, s, ItemDisplayContext.GUI, false, ps, buf, mc.level, light, OverlayTexture.NO_OVERLAY, 0);
            ps.popPose();
            return;
        }
        VertexConsumer v = buf.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        var pose = ps.last();
        float t = 0.5F / 16, u = 1F / n;
        int step = 0;
        for (Layer l : layers) {
            float z = t + step++ * 0.0008F;
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
                if (!there(l.on, x, y, eaten, straight)) continue;
                float x0 = x * u - 0.5F, x1 = x0 + u, y1 = 0.5F - y * u, y0 = y1 - u;
                if (flip) { float h = -x0; x0 = -x1; x1 = h; }
                float a = (x + 0.02F) * u, b = (x + 0.98F) * u, c = (y + 0.02F) * u, d = (y + 0.98F) * u;
                if (flip) { float h = a; a = b; b = h; }
                float u0 = l.sprite.getU(a), u1 = l.sprite.getU(b), v0 = l.sprite.getV(c), v1 = l.sprite.getV(d);
                quad(v, pose, l.tint, light, 0, 0, 1, x0, y0, z, u0, v1, x1, y0, z, u1, v1, x1, y1, z, u1, v0, x0, y1, z, u0, v0);
                quad(v, pose, l.tint, light, 0, 0, -1, x1, y0, -z, u1, v1, x0, y0, -z, u0, v1, x0, y1, -z, u0, v0, x1, y1, -z, u1, v0);
                int left = flip ? x + 1 : x - 1, right = flip ? x - 1 : x + 1;
                if (!there(l.on, left, y, eaten, straight)) quad(v, pose, l.tint, light, -1, 0, 0, x0, y0, -z, u0, v1, x0, y0, z, u1, v1, x0, y1, z, u1, v0, x0, y1, -z, u0, v0);
                if (!there(l.on, right, y, eaten, straight)) quad(v, pose, l.tint, light, 1, 0, 0, x1, y0, z, u0, v1, x1, y0, -z, u1, v1, x1, y1, -z, u1, v0, x1, y1, z, u0, v0);
                if (!there(l.on, x, y - 1, eaten, straight)) quad(v, pose, l.tint, light, 0, 1, 0, x0, y1, z, u0, v1, x1, y1, z, u1, v1, x1, y1, -z, u1, v0, x0, y1, -z, u0, v0);
                if (!there(l.on, x, y + 1, eaten, straight)) quad(v, pose, l.tint, light, 0, -1, 0, x0, y0, -z, u0, v1, x1, y0, -z, u1, v1, x1, y0, z, u1, v0, x0, y0, z, u0, v0);
            }
        }
    }

    static void quad(VertexConsumer v, PoseStack.Pose p, int color, int light, float nx, float ny, float nz, float... c) {
        for (int i = 0; i < 20; i += 5) v.addVertex(p, c[i], c[i + 1], c[i + 2]).setColor(color).setUv(c[i + 3], c[i + 4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, ny, nz);
    }
}
