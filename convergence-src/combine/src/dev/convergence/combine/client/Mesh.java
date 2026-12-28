package dev.convergence.combine.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Shapes of light: plain colored quads for the vanilla lightning layer, which every shader pack knows. Both sides are drawn. */
final class Mesh {
    /** Shader packs draw this light much denser than the game does, so it gets thinner there. Asked once a frame. */
    private static float density = 1;
    private static java.util.function.BooleanSupplier shaders;
    static void frame() {
        if (shaders == null) {
            shaders = () -> false;
            if (net.neoforged.fml.ModList.get().isLoaded("iris")) try {
                var api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object iris = api.getMethod("getInstance").invoke(null);
                var ask = api.getMethod("isShaderPackInUse");
                shaders = () -> { try { return (Boolean) ask.invoke(iris); } catch (ReflectiveOperationException e) { return false; } };
            } catch (ReflectiveOperationException e) { /* another version of Iris: full light */ }
        }
        density = shaders.getAsBoolean() ? 0.4F : 1;
    }
    static void v(VertexConsumer b, Matrix4f m, Vec3 p, int rgb, float a) { b.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, Mth.clamp((int) (a * density * 255), 0, 255)); }
    static void quad(VertexConsumer b, Matrix4f m, Vec3 p, Vec3 q, Vec3 r, Vec3 s, int rgb, float ap, float aq, float ar, float as) {
        v(b, m, p, rgb, ap); v(b, m, q, rgb, aq); v(b, m, r, rgb, ar); v(b, m, s, rgb, as);
        v(b, m, s, rgb, as); v(b, m, r, rgb, ar); v(b, m, q, rgb, aq); v(b, m, p, rgb, ap);
    }
    static int white(int rgb, float by) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        return (int) (r + (255 - r) * by) << 16 | (int) (g + (255 - g) * by) << 8 | (int) (b + (255 - b) * by);
    }
    static Vec3 camera() { return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(); }
    /** Sideways for someone who looks at p from "eye". */
    static Vec3 side(Vec3 dir, Vec3 p, Vec3 eye) {
        Vec3 s = dir.cross(eye.subtract(p));
        return s.lengthSqr() < 1e-8 ? new Vec3(0, 0, 0) : s.normalize();
    }
    /** A band of light from p to q that faces the viewer: bright in the middle, gone at its edges. */
    static void band(VertexConsumer b, Matrix4f m, Vec3 p, Vec3 q, Vec3 eye, double wp, double wq, int rgb, float ap, float aq) {
        Vec3 d = q.subtract(p);
        if (d.lengthSqr() < 1e-8) return;
        Vec3 s = side(d, p.add(q).scale(0.5), eye);
        quad(b, m, p.add(s.scale(wp)), p, q, q.add(s.scale(wq)), rgb, 0, ap, aq, 0);
        quad(b, m, p, p.subtract(s.scale(wp)), q.subtract(s.scale(wq)), q, rgb, ap, 0, 0, aq);
    }
    /** A colored band with a pale core. */
    static void ray(VertexConsumer b, Matrix4f m, Vec3 p, Vec3 q, Vec3 eye, double w, int rgb, float a) {
        band(b, m, p, q, eye, w, w, rgb, a * 0.75F, a * 0.75F);
        band(b, m, p, q, eye, w * 0.35, w * 0.35, white(rgb, 0.4F), a, a);
    }
    /** A flat ring around c. x and z span its plane. */
    static void ring(VertexConsumer b, Matrix4f m, Vec3 c, Vec3 x, Vec3 z, double in, double out, int rgb, float a) {
        int n = 36;
        double mid = in + (out - in) * 0.75;
        Vec3 last = null;
        for (int i = 0; i <= n; i++) {
            double t = i * Math.PI * 2 / n;
            Vec3 d = x.scale(Math.cos(t)).add(z.scale(Math.sin(t)));
            if (last != null) {
                quad(b, m, c.add(last.scale(in)), c.add(last.scale(mid)), c.add(d.scale(mid)), c.add(d.scale(in)), rgb, 0, a, a, 0);
                quad(b, m, c.add(last.scale(mid)), c.add(last.scale(out)), c.add(d.scale(out)), c.add(d.scale(mid)), white(rgb, 0.12F), a, 0, 0, a);
            }
            last = d;
        }
    }
    /** The sickle of a blade's swing: open towards -forward. */
    static void crescent(VertexConsumer b, Matrix4f m, Vec3 c, Vec3 side, Vec3 forward, double r, double thick, double half, int rgb, float a) {
        int n = 18;
        Vec3 lo = null, hi = null, mi = null;
        float la = 0;
        for (int i = 0; i <= n; i++) {
            double t = (i / (double) n * 2 - 1), w = (1 - t * t), ang = t * half;
            Vec3 d = side.scale(Math.sin(ang)).add(forward.scale(Math.cos(ang)));
            Vec3 o = c.add(d.scale(r)), in = c.add(d.scale(r - thick * w)), md = c.add(d.scale(r - thick * w * 0.28));
            float na = (float) (a * Math.sqrt(w));
            if (lo != null) {
                quad(b, m, lo, mi, md, in, rgb, 0, la * 0.8F, na * 0.8F, 0);
                quad(b, m, mi, hi, o, md, white(rgb, 0.3F), la, la * 0.25F, na * 0.25F, na);
            }
            lo = in; hi = o; mi = md; la = na;
        }
    }
    private Mesh() {}
}
