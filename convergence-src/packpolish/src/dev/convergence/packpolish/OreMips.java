package dev.convergence.packpolish;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;

/**
 * The smaller pictures of an ore's glow, which the game shows from some blocks away. The game's own way leaves out every spot that is
 * less than half ore, and thin veins are always less, so the glow went out with distance.
 */
public final class OreMips {
    /** Off only in the test that compares both ways: false draws the glow as it was before. */
    static boolean on = true;

    private OreMips() {}

    private static double lin(int v) { double c = v / 255.0; return c <= .04045 ? c / 12.92 : Math.pow((c + .055) / 1.055, 2.4); }
    private static int srgb(double c) { return (int) Math.round(255 * Math.min(1, c <= .0031308 ? 12.92 * c : 1.055 * Math.pow(c, 1 / 2.4) - .055)); }

    /** A glow picture. As many spots stay as the ore covers, those with the most ore first, each in the mean colour of its ore. */
    static final class Glow extends SpriteContents {
        Glow(ResourceLocation id, FrameSize size, NativeImage picture, ResourceMetadata meta) { super(id, size, picture, meta); }

        @Override public void increaseMipLevel(int levels) {
            if (!on) { super.increaseMipLevel(levels); return; }
            NativeImage full = byMipLevel[0];
            if (byMipLevel.length > levels) return;
            NativeImage[] out = new NativeImage[levels + 1];
            System.arraycopy(byMipLevel, 0, out, 0, byMipLevel.length);
            for (int l = byMipLevel.length; l <= levels; l++) {
                out[l] = new NativeImage(Math.max(1, full.getWidth() >> l), Math.max(1, full.getHeight() >> l), true);
                int w = width() >> l, h = height() >> l;
                if (w == 0 || h == 0) continue;
                for (int fy = 0; fy + height() <= full.getHeight(); fy += height()) for (int fx = 0; fx + width() <= full.getWidth(); fx += width()) frame(full, out[l], fx, fy, l, w, h);
            }
            byMipLevel = out;
        }

        private static void frame(NativeImage full, NativeImage to, int fx, int fy, int l, int w, int h) {
            int n = 1 << l;
            double[][] c = new double[w * h][4];
            double all = 0;
            double[] mean = new double[3];
            for (int i = 0; i < w * h; i++) for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
                int p = full.getPixelRGBA(fx + i % w * n + x, fy + i / w * n + y);
                if (p >>> 24 < 128) continue;
                c[i][3]++; all++;
                for (int k = 0; k < 3; k++) { double v = lin(p >> 8 * k & 255); c[i][k] += v; mean[k] += v; }
            }
            if (all == 0) return;
            double keep = all / (n * n), part = Math.min(1, keep);
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < w * h; i++) order.add(i);
            order.sort((a, b) -> Double.compare(c[b][3], c[a][3]));
            int stay = Math.max(1, (int) Math.round(keep));
            for (int r = 0; r < order.size(); r++) {
                int i = order.get(r);
                boolean on = r < stay && c[i][3] > 0;
                int p = on ? 0xFF000000 : 0;             // an empty spot has the ore's colour too: two sizes are blended into each other
                // less than one spot of ore in all: that spot gets darker instead
                for (int k = 0; k < 3; k++) p |= srgb(on ? c[i][k] / c[i][3] * part : mean[k] / all) << 8 * k;
                to.setPixelRGBA(fx / n + i % w, fy / n + i / w, p);
            }
        }
    }

    /**
     * The same for a mask of ours, which a shader pack reads. Light grows with the square of the alpha, so the plain mean of four made
     * a spot that is half ore four times as dark as the ore instead of twice. Alpha 255 means no light at all.
     */
    public static NativeImage[] mask(NativeImage[] have, int levels) {
        if (have.length > levels) return have;
        NativeImage[] out = new NativeImage[levels + 1];
        System.arraycopy(have, 0, out, 0, have.length);
        NativeImage full = have[0];
        for (int l = have.length; l <= levels; l++) {
            int n = 1 << l, w = Math.max(1, full.getWidth() >> l), h = Math.max(1, full.getHeight() >> l);
            out[l] = new NativeImage(w, h, false);
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                double[] s = new double[4]; int count = 0;
                for (int b = y * n; b < Math.min(full.getHeight(), y * n + n); b++) for (int a = x * n; a < Math.min(full.getWidth(), x * n + n); a++) {
                    int p = full.getPixelRGBA(a, b), e = p >>> 24;
                    for (int k = 0; k < 3; k++) s[k] += p >> 8 * k & 255;
                    if (e < 255) s[3] += e * e;
                    count++;
                }
                int p = Math.min(254, (int) Math.round(Math.sqrt(s[3] / count))) << 24;
                for (int k = 0; k < 3; k++) p |= (int) Math.round(s[k] / count) << 8 * k;
                out[l].setPixelRGBA(x, y, p);
            }
        }
        return out;
    }
}
