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

/** Create: Atmospherics' sea of clouds for shader packs. The mod draws one coarse sheet with a flat shade per tile, which looks like
 *  folded paper over a pack's soft picture. Here it is a few thin smooth layers, thicker and thinner in places, that fade
 *  near the eye and towards the rim. */
public final class Mist extends RenderStateShard {
    private static final RenderType TYPE = RenderType.create("convergence_mist", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
        RenderType.CompositeState.builder().setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setDepthTestState(LEQUAL_DEPTH_TEST).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private static final ByteBufferBuilder MEMORY = new ByteBufferBuilder(1 << 20);
    private static final int CELLS = 40, LAYERS = 8;
    private static final double SPAN = 520, CELL = SPAN / CELLS, GAP = 1.1;
    private static final float THICK = 0.21F;

    static { LateDraws.flat(TYPE); }

    private Mist() { super("", () -> {}, () -> {}); }

    private static double top(double x, double z, double t) { // the mod's own waves, half as high: steep ones show every layer's edge from the side
        return 1.8 * Math.sin(x * 0.045 + t * 0.02) * Math.cos(z * 0.05 - t * 0.015) + 0.9 * Math.sin(x * 0.11 + z * 0.09 + t * 0.03) + 0.5 * Math.sin(z * 0.17 - x * 0.05);
    }

    private static double smooth(double from, double to, double at) { double k = Math.clamp((at - from) / (to - from), 0, 1); return k * k * (3 - 2 * k); }

    /** @param time ticks, @param strength 0 to 1, @param day 0 to 1 */
    public static void draw(double deck, double time, double strength, float day, Vector3f sun) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double t = time / 20, x0 = Math.floor(cam.x / CELL) * CELL - SPAN / 2, z0 = Math.floor(cam.z / CELL) * CELL - SPAN / 2;
        double low = sun.y > -0.1F ? smooth(0.45, 0.05, sun.y) : 0;
        int n = CELLS + 1;
        double[] height = new double[n * n], body = new double[n * n];
        int[] colour = new int[n * n];
        for (int i = 0; i < n; i++) for (int k = 0; k < n; k++) {
            double x = x0 + i * CELL, z = z0 + k * CELL;
            int at = i * n + k;
            height[at] = deck + top(x, z, t);
            double slope = ((top(x - 3, z, t) - top(x + 3, z, t)) * sun.x + (top(x, z - 3, t) - top(x, z + 3, t)) * sun.z) / 6;
            double lit = (0.84 + 0.16 * Math.clamp(slope * 2 + 0.5, 0, 1)) * day;
            colour[at] = (int) (255 * Math.min(1, (0.9 + 0.1 * low) * lit + 0.04)) << 16 | (int) (255 * Math.min(1, (0.9 - 0.08 * low) * lit + 0.04)) << 8 | (int) (255 * Math.min(1, (0.94 - 0.2 * low) * lit + 0.06));
            double puff = 0.5 + 0.25 * Math.sin(x * 0.063 - t * 0.05 + 2 * Math.sin(z * 0.031)) + 0.25 * Math.sin(z * 0.077 + t * 0.04 + 2 * Math.sin(x * 0.027));
            body[at] = strength * (0.55 + 0.45 * puff) * (1 - smooth(SPAN * 0.28, SPAN * 0.48, Math.hypot(x - cam.x, z - cam.z)));
        }
        BufferBuilder out = new BufferBuilder(MEMORY, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        boolean above = cam.y > deck;
        for (int l = 0; l < LAYERS; l++) { // the far side first
            double down = GAP * (above ? LAYERS - 1 - l : l);
            for (int i = 0; i < CELLS; i++) for (int k = 0; k < CELLS; k++) {
                int a = i * n + k, b = a + n, c = b + 1, d = a + 1;
                if (body[a] + body[b] + body[c] + body[d] < 0.02) continue;
                put(out, cam, x0, z0, i, k, height[a] - down, body[a], colour[a]);
                put(out, cam, x0, z0, i + 1, k, height[b] - down, body[b], colour[b]);
                put(out, cam, x0, z0, i + 1, k + 1, height[c] - down, body[c], colour[c]);
                put(out, cam, x0, z0, i, k + 1, height[d] - down, body[d], colour[d]);
            }
        }
        MeshData mesh = out.build();
        if (mesh != null) TYPE.draw(mesh);
    }

    private static void put(BufferBuilder out, Vec3 cam, double x0, double z0, int i, int k, double y, double body, int rgb) {
        double x = x0 + i * CELL - cam.x, z = z0 + k * CELL - cam.z;
        y -= cam.y;
        double near = smooth(0.3, 6, Math.abs(y)) * (0.3 + 0.7 * smooth(0.01, 0.12, Math.abs(y) / Math.hypot(x, z))); // a layer level with the eye would be a line across the picture
        out.addVertex((float) x, (float) y, (float) z).setColor((int) (255 * THICK * body * near) << 24 | rgb);
    }
}
