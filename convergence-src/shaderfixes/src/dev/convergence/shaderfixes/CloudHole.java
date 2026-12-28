package dev.convergence.shaderfixes;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Create: Atmospherics' fallstreak hole for shader packs. The mod builds the sheet of cloud from single cubes ten blocks apart, which
 *  hang in a pack's soft sky like confetti. Here the sheet is a few thin smooth layers with fine ripples, and the hole is an opening in
 *  them with a brighter rim. Place, size and growth are the mod's. */
public final class CloudHole extends RenderStateShard {
    private static final RenderType TYPE = RenderType.create("convergence_cloud_hole", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
        RenderType.CompositeState.builder().setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setDepthTestState(LEQUAL_DEPTH_TEST).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private static final ByteBufferBuilder MEMORY = new ByteBufferBuilder(1 << 20);
    private static final int CELLS = 64, LAYERS = 4;
    private static final double GAP = 1.6, LONG = 1.35; // the hole is that much longer than wide, as in the mod
    private static final float THICK = 0.3F;

    static { LateDraws.flat(TYPE); }

    private CloudHole() { super("", () -> {}, () -> {}); }

    private static double smooth(double from, double to, double at) { double k = Math.clamp((at - from) / (to - from), 0, 1); return k * k * (3 - 2 * k); }

    /** @param x middle, @param hx heading, @param hole half width of the hole, @param strength 0 to 1, @param day 0 to 1 */
    public static void draw(double x, double y, double z, double hx, double hz, double radius, double hole, double strength, float day, Vector3f sun) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (Math.hypot(x - cam.x, z - cam.z) > radius + 700 || strength < 0.01) return;
        double cell = 2 * radius / CELLS, low = sun.y > -0.1F ? smooth(0.45, 0.05, sun.y) : 0;
        int n = CELLS + 1;
        double[] height = new double[n * n], body = new double[n * n];
        int[] colour = new int[n * n];
        for (int i = 0; i < n; i++) for (int k = 0; k < n; k++) {
            double a = i * cell - radius, b = k * cell - radius, turn = Math.atan2(b, a / LONG);
            int at = i * n + k;
            double ragged = 1 + 0.05 * Math.sin(turn * 5 + hole * 0.02) + 0.035 * Math.sin(turn * 11 + 2);
            double q = Math.hypot(a / LONG, b) / (hole * ragged), out = Math.hypot(a, b) / radius;
            double ripple = 0.5 + 0.5 * Math.sin(a * 0.21 + 1.7 * Math.sin(b * 0.047)) * Math.cos(b * 0.13 + 1.3 * Math.sin(a * 0.039));
            double rim = Math.exp(-(q - 1.2) * (q - 1.2) * 22);
            height[at] = y + 1.2 * Math.sin(a * 0.06) * Math.cos(b * 0.07);
            body[at] = strength * smooth(0.92, 1.3, q) * (1 - smooth(0.5, 1, out)) * Math.min(1, 0.45 + 0.45 * ripple + 0.35 * rim);
            double lit = (0.86 + 0.08 * ripple + 0.1 * rim) * day;
            colour[at] = shade((0.95 + 0.05 * low) * lit) << 16 | shade((0.96 - 0.1 * low) * lit) << 8 | shade((1 - 0.24 * low) * lit + 0.02);
        }
        BufferBuilder out = new BufferBuilder(MEMORY, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        boolean above = cam.y > y;
        for (int l = 0; l < LAYERS; l++) { // the far side first
            double up = GAP * (above ? l : LAYERS - 1 - l);
            for (int i = 0; i < CELLS; i++) for (int k = 0; k < CELLS; k++) {
                int a = i * n + k, b = a + n, c = b + 1, d = a + 1;
                if (body[a] + body[b] + body[c] + body[d] < 0.02) continue;
                for (int p = 0; p < 4; p++) {
                    int u = i + (p == 1 || p == 2 ? 1 : 0), v = k + (p > 1 ? 1 : 0), at = u * n + v;
                    double f = u * cell - radius, s = v * cell - radius;
                    double px = x + hx * f - hz * s - cam.x, py = height[at] + up - cam.y, pz = z + hz * f + hx * s - cam.z;
                    double near = smooth(0.3, 8, Math.abs(py)) * smooth(0.005, 0.1, Math.abs(py) / Math.hypot(px, pz)); // level with the eye a layer would be a line
                    out.addVertex((float) px, (float) py, (float) pz).setColor((int) (255 * THICK * body[at] * near) << 24 | colour[at]);
                }
            }
        }
        MeshData mesh = out.build();
        if (mesh != null) TYPE.draw(mesh);
    }

    private static int shade(double c) { return (int) (255 * Math.clamp(c, 0, 1)); }
}
