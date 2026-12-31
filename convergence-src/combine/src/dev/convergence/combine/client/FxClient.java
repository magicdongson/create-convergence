package dev.convergence.combine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.convergence.combine.Fx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;

/** Draws the short pictures the server asks for. */
final class FxClient {
    private static final class Live { final Fx fx; int age; final long seed; Live(Fx f) { fx = f; seed = System.nanoTime(); } }
    private static final List<Live> LIVE = new ArrayList<>();
    private static final RenderType SPIKE = RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath("combine", "textures/entity/spike.png"));

    static void add(Fx f) {
        if (f.kind() == Fx.KICK) { Recoil.more(f.size()); return; }
        if (LIVE.size() < 160) LIVE.add(new Live(f));
    }
    static void tick(ClientTickEvent.Post e) {
        if (Minecraft.getInstance().level == null) LIVE.clear();
        else if (!Minecraft.getInstance().isPaused()) LIVE.removeIf(l -> ++l.age > l.fx.ticks());
    }

    /** How much the view shakes here: the strongest of the blows around, less with distance and time. */
    static float shake(Vec3 eye, float part) {
        float most = 0;
        for (Live l : LIVE) if (l.fx.kind() == Fx.SHAKE) {
            float far = (float) Math.max(0, 1 - l.fx.points().getFirst().distanceTo(eye) / 18), old = Math.max(0, 1 - (l.age + part) / l.fx.ticks());
            most = Math.max(most, l.fx.size() * far * old * old);
        }
        return most;
    }

    static void draw(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) Mesh.frame();
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || LIVE.isEmpty()) return;
        PoseStack pose = e.getPoseStack();
        Vec3 eye = e.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        float part = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        pose.pushPose();
        for (Live l : LIVE) if (l.fx.kind() == Fx.SPIKES) spikes(l, part, pose, eye, buffers.getBuffer(SPIKE));
        buffers.endBatch(SPIKE);
        VertexConsumer b = buffers.getBuffer(RenderType.lightning());
        var m = pose.last().pose();
        for (Live l : LIVE) {
            Fx f = l.fx;
            float t = Math.min(1, (l.age + part) / f.ticks()), fade = 1 - t, out = 1 - fade * fade * fade;
            // everything relative to the eye: exact also far from the world's center
            Vec3 o = new Vec3(0, 0, 0);
            List<Vec3> p = f.points().stream().map(x -> x.subtract(eye)).toList();
            RandomSource r = RandomSource.create(l.seed + (f.kind() == Fx.ARC ? l.age / 2 : 0));
            switch (f.kind()) {
                case Fx.ARC -> {
                    for (int i = 0; i + 1 < p.size(); i++) {
                        Vec3 a = p.get(i), z = p.get(i + 1);
                        int n = (int) Math.max(4, a.distanceTo(z) * 1.6);
                        Vec3 last = a;
                        for (int k = 1; k <= n; k++) {
                            double jit = k == n ? 0 : Math.min(0.32, a.distanceTo(z) * 0.09);
                            Vec3 q = a.lerp(z, k / (double) n).add(jit(r, jit), jit(r, jit), jit(r, jit));
                            Mesh.ray(b, m, last, q, o, f.size() * 2.2, f.color(), 0.9F * fade);
                            if (k < n && r.nextInt(5) == 0) Mesh.band(b, m, q, q.add(jit(r, 0.7), jit(r, 0.7), jit(r, 0.7)), o, f.size(), 0, f.color(), 0.6F * fade, 0);
                            last = q;
                        }
                    }
                }
                case Fx.RING -> {
                    double rad = f.size() * (0.25 + 0.75 * out);
                    Mesh.ring(b, m, p.getFirst(), new Vec3(1, 0, 0), new Vec3(0, 0, 1), Math.max(0, rad - 0.35 - f.size() * 0.22 * fade), rad, f.color(), 0.75F * fade);
                    wall(b, m, p.getFirst(), rad, 0.25 + 0.16 * f.size() * fade, f.color(), 0.55F * fade * fade);
                }
                case Fx.BEAM -> { if (f.size() > 0.2) beam(b, m, p.getFirst(), p.getLast(), o, f, t, fade); for (int i = 0; i + 1 < p.size(); i++) Mesh.ray(b, m, p.get(i), p.get(i + 1), o, f.size() * (0.35 + 0.65 * fade), f.color(), 0.95F * fade); }
                case Fx.SLASH -> {
                    Vec3 a = p.getFirst(), z = p.getLast(), d = z.subtract(a);
                    double grow = Math.min(1, t * 3), from = Math.max(0, t * 1.5 - 0.6);
                    Vec3 s = Mesh.side(d, a, o);
                    int n = 10;
                    for (int i = 0; i < n; i++) {
                        double u = from + (grow - from) * i / n, v = from + (grow - from) * (i + 1) / n;
                        if (v <= u) break;
                        double wu = Math.sin(u * Math.PI) * 0.17 * f.size(), wv = Math.sin(v * Math.PI) * 0.17 * f.size(), bow = 0.22 * f.size();
                        Vec3 x = a.add(d.scale(u)).add(s.scale(Math.sin(u * Math.PI) * bow)), y = a.add(d.scale(v)).add(s.scale(Math.sin(v * Math.PI) * bow));
                        Mesh.band(b, m, x, y, o, wu, wv, f.color(), 0.9F * fade, 0.9F * fade);
                        Mesh.band(b, m, x, y, o, wu * 0.4, wv * 0.4, Mesh.white(f.color(), 0.45F), fade, fade);
                    }
                }
                case Fx.BURST -> {
                    Vec3 c = p.getFirst(), n = c.normalize(), s = n.cross(new Vec3(0, 1, 0)).normalize(), up = s.cross(n);
                    double rad = f.size() * (0.2 + 0.8 * out);
                    Mesh.ring(b, m, c, s, up, rad * 0.62, rad, f.color(), 0.5F * fade);
                    if (t < 0.45) { // a white core for the first moment
                        float hot = 1 - t / 0.45F;
                        for (int i = 0; i < 5; i++) {
                            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).normalize().scale(rad * 0.55);
                            Mesh.band(b, m, c.add(d), c.subtract(d), o, 0.16 * f.size() * hot, 0.16 * f.size() * hot, Mesh.white(f.color(), 0.65F), hot * 0.7F, hot * 0.7F);
                        }
                    }
                    for (int i = 0; i < 26; i++) {
                        Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).normalize();
                        double far = rad * (0.75 + 0.5 * r.nextDouble());
                        Mesh.band(b, m, c.add(d.scale(far * (0.15 + 0.6 * t))), c.add(d.scale(far)), o, 0.05 * f.size() * fade, 0, Mesh.white(f.color(), 0.1F), 0.9F * fade, 0.1F);
                    }
                }
                case Fx.FLASH -> { // a star at the muzzle, longest forwards
                    Vec3 c = p.getFirst(), ahead = p.getLast().subtract(c).normalize(), s = Mesh.side(ahead, c, o), up = s.cross(ahead);
                    double big = f.size() * (0.7 + 0.5 * r.nextDouble()) * (0.5 + 0.5 * fade);
                    Mesh.band(b, m, c, c.add(ahead.scale(big * 3.2)), o, big * 0.55, 0, f.color(), 0.95F * fade, 0);
                    Mesh.band(b, m, c, c.add(ahead.scale(big * 1.9)), o, big * 0.3, 0, Mesh.white(f.color(), 0.7F), fade, 0);
                    double turn = r.nextDouble() * Math.PI;
                    for (int i = 0; i < 5; i++) {
                        double a = turn + i * Math.PI * 2 / 5;
                        Vec3 d = s.scale(Math.cos(a)).add(up.scale(Math.sin(a))).add(ahead.scale(0.45));
                        Mesh.band(b, m, c, c.add(d.scale(big * (0.9 + 0.5 * r.nextDouble()))), o, big * 0.24, 0, f.color(), 0.8F * fade, 0);
                    }
                }
                case Fx.HIT -> { // a bright cut across the target, and sparks that fly on in the direction of the blow
                    Vec3 c = p.getFirst(), ahead = p.getLast().subtract(c).normalize(), s = Mesh.side(ahead, c, o), up = s.cross(ahead);
                    double a = r.nextDouble() * Math.PI, big = f.size();
                    for (int i = 0; i < 2; i++) {
                        Vec3 d = s.scale(Math.cos(a + i * 1.3)).add(up.scale(Math.sin(a + i * 1.3))).scale(big * (i == 0 ? 1.15 : 0.65) * (0.6 + 0.4 * out));
                        double w = 0.13 * big * fade;
                        Mesh.band(b, m, c.subtract(d), c, o, 0, w, f.color(), 0.2F * fade, fade); Mesh.band(b, m, c, c.add(d), o, w, 0, f.color(), fade, 0.2F * fade);
                        Mesh.band(b, m, c.subtract(d.scale(0.8)), c, o, 0, w * 0.4, 0xFFFFFF, 0, fade); Mesh.band(b, m, c, c.add(d.scale(0.8)), o, w * 0.4, 0, 0xFFFFFF, fade, 0);
                    }
                    for (int i = 0; i < 9; i++) {
                        Vec3 d = ahead.scale(0.55).add(r.nextGaussian() * 0.6, r.nextGaussian() * 0.5, r.nextGaussian() * 0.6).normalize();
                        double far = big * (0.5 + 1.1 * r.nextDouble()) * out;
                        Vec3 q = c.add(d.scale(far)).add(0, -0.35 * t * t, 0);
                        Mesh.band(b, m, q.subtract(d.scale(0.28 * big * fade)), q, o, 0, 0.035 * big, Mesh.white(f.color(), 0.35F), 0, 0.95F * fade);
                    }
                }
                default -> {}
            }
        }
        buffers.endBatch(RenderType.lightning());
        pose.popPose();
    }
    /** The pressure that a blow on the ground pushes outwards: a low wall of light around the ring. */
    private static void wall(VertexConsumer b, org.joml.Matrix4f m, Vec3 c, double rad, double high, int rgb, float a) {
        Vec3 last = null;
        for (int i = 0; i <= 36; i++) {
            Vec3 q = c.add(Math.cos(i * Math.PI / 18) * rad, 0, Math.sin(i * Math.PI / 18) * rad);
            if (last != null) Mesh.quad(b, m, last, q, q.add(0, high, 0), last.add(0, high, 0), rgb, a, a, 0, 0);
            last = q;
        }
    }
    /** A wide glow and two threads that wind around a strong ray. */
    private static void beam(VertexConsumer b, org.joml.Matrix4f m, Vec3 a, Vec3 z, Vec3 o, Fx f, float t, float fade) {
        Vec3 d = z.subtract(a), n = d.normalize(), s = n.cross(Math.abs(n.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), up = s.cross(n);
        Mesh.band(b, m, a, z, o, f.size() * 3.2 * fade, f.size() * 3.2 * fade, f.color(), 0.28F * fade, 0.28F * fade);
        int k = (int) Math.min(110, d.length() * 2.5);
        for (int side = 0; side < 2; side++) {
            Vec3 last = null;
            for (int i = 0; i <= k; i++) {
                double g = i * 0.55 + side * Math.PI - t * 5, w = f.size() * (0.9 + 1.6 * t);
                Vec3 q = a.add(d.scale(i / (double) k)).add(s.scale(Math.cos(g) * w)).add(up.scale(Math.sin(g) * w));
                if (last != null) Mesh.band(b, m, last, q, o, 0.045, 0.045, Mesh.white(f.color(), 0.3F), 0.8F * fade, 0.8F * fade);
                last = q;
            }
        }
    }
    private static double jit(RandomSource r, double by) { return (r.nextDouble() * 2 - 1) * by; }

    /** Tall crystals that shoot up and sink back. */
    private static void spikes(Live l, float part, PoseStack pose, Vec3 eye, VertexConsumer b) {
        Fx f = l.fx;
        float t = (l.age + part) / f.ticks();
        double up = t < 0.18 ? t / 0.18 : t > 0.65 ? Math.max(0, 1 - (t - 0.65) / 0.35) : 1;
        if (up <= 0) return;
        RandomSource r = RandomSource.create(l.seed);
        var level = Minecraft.getInstance().level;
        int c = 0xFF000000 | f.color();
        for (Vec3 at : f.points()) {
            int light = level == null ? 0xF000F0 : LevelRenderer.getLightColor(level, BlockPos.containing(at.x, at.y + 0.4, at.z));
            light = Math.max(light & 0xFFFF, 0xA0) | light & 0xFFFF0000;
            int n = 2 + r.nextInt(2);
            for (int i = 0; i < n; i++) {
                double h = f.size() * (i == 0 ? 1.15 : 0.5 + r.nextDouble() * 0.35) * (0.85 + r.nextDouble() * 0.3), w = 0.13 * f.size() * (i == 0 ? 1.3 : 1);
                Vec3 base = at.subtract(eye).add(i == 0 ? 0 : jit(r, 0.35), 0, i == 0 ? 0 : jit(r, 0.35));
                Vec3 lean = new Vec3(jit(r, 0.35), 1, jit(r, 0.35)).normalize();
                double turn = r.nextDouble() * Math.PI;
                spike(b, pose, base.subtract(lean.scale(h * (1 - up) + 0.1)), lean, h + 0.1, w, turn, c, light);
            }
        }
    }
    private static void spike(VertexConsumer b, PoseStack pose, Vec3 foot, Vec3 up, double h, double w, double turn, int c, int light) {
        Vec3 x = up.cross(new Vec3(Math.cos(turn), 0, Math.sin(turn))).normalize(), z = up.cross(x);
        Vec3 tip = foot.add(up.scale(h)), waist = foot.add(up.scale(h * 0.42));
        Vec3[] d = {x, z, x.scale(-1), z.scale(-1)};
        for (int i = 0; i < 4; i++) {
            Vec3 a = d[i], e = d[(i + 1) & 3], n = a.add(e).normalize();
            float u = i * 0.25F, v = u + 0.25F;
            put(b, pose, foot.add(a.scale(w * 0.7)), u, 1, n, c, light); put(b, pose, foot.add(e.scale(w * 0.7)), v, 1, n, c, light);
            put(b, pose, waist.add(e.scale(w)), v, 0.55F, n, c, light); put(b, pose, waist.add(a.scale(w)), u, 0.55F, n, c, light);
            put(b, pose, waist.add(a.scale(w)), u, 0.55F, n, c, light); put(b, pose, waist.add(e.scale(w)), v, 0.55F, n, c, light);
            put(b, pose, tip, v, 0, n, c, light); put(b, pose, tip, u, 0, n, c, light);
        }
    }
    private static void put(VertexConsumer b, PoseStack pose, Vec3 p, float u, float v, Vec3 n, int c, int light) {
        b.addVertex(pose.last().pose(), (float) p.x, (float) p.y, (float) p.z).setColor(c).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(), (float) n.x, (float) n.y, (float) n.z);
    }
    private FxClient() {}
}
