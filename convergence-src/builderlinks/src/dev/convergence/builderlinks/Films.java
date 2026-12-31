package dev.convergence.builderlinks;

import com.duffopuffo.weatherglass.client.FilmLayout;
import com.duffopuffo.weatherglass.client.GlassBlocks;
import com.duffopuffo.weatherglass.neoforge.FrapiGlassModel;
import com.mojang.blaze3d.vertex.BufferBuilder;
import dev.convergence.builderlinks.mixin.WeatherFilmsAccessor;
import dev.convergence.builderlinks.mixin.WeatherWrappedAccessor;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

/** Weather Glass on framed glass. Only loaded when that mod is there. */
public final class Films {
    private static RenderMaterial material;

    /** Create puts the model that joins its glass around that of Weather Glass, whose films then were never drawn: once more around the whole. */
    static void outermost(ModelEvent.ModifyBakingResult e) {
        e.getModels().replaceAll((id, m) -> {
            if (m instanceof FrapiGlassModel) return m;
            for (BakedModel in = m; in instanceof BakedModelWrapper<?>; in = ((WeatherWrappedAccessor) in).links$original())
                if (in instanceof FrapiGlassModel w) return new FrapiGlassModel(m, ((WeatherFilmsAccessor) (Object) w).links$films());
            return m;
        });
    }

    /** The model of the glass without the weather on it, which would also draw the glass itself a second time. */
    static BakedModel bare(BakedModel m) { return m instanceof FrapiGlassModel w ? ((WeatherWrappedAccessor) (Object) w).links$original() : m; }

    /** Rain, snow, frost and dust on one shape of a framed block, as Weather Glass puts it on glass of its own. */
    static void emit(BlockAndTintGetter level, BlockPos pos, BlockState shape, BlockState camo, RenderContext ctx) {
        if (ctx.getRenderType() != null && ctx.getRenderType() != RenderType.translucent()) return;
        emit(level, pos, Windows.pane(shape, camo), ctx);
    }

    static void emit(BlockAndTintGetter level, BlockPos pos, Windows.Pane pane, RenderContext ctx) {
        if (ctx.getRenderType() != null && ctx.getRenderType() != RenderType.translucent()) return;
        if (pane == null || !GlassBlocks.is(pane.glass()) || !(Minecraft.getInstance().getBlockRenderer().getBlockModel(pane.glass()) instanceof FrapiGlassModel m)) return;
        if (material == null) material = RendererAccess.INSTANCE.getRenderer().materialFinder().blendMode(BlendMode.TRANSLUCENT).ambientOcclusion(TriState.FALSE).find();
        var out = ctx.getEmitter();
        FilmLayout.emit(level, pos, pane.glass(), GlassBlocks.isPane(pane.glass()), ctx::isFaceCulled, ((WeatherFilmsAccessor) (Object) m).links$films(), (v, light, face, cull, sprite) -> {
            float[][] corners = new float[4][];
            for (int i = 0; i < 4; i++) corners[i] = new float[] {v[i * 5] + (float) pane.x(), v[i * 5 + 1], v[i * 5 + 2] + (float) pane.z(), v[i * 5 + 3], v[i * 5 + 4], LightTexture.block(light[i]), LightTexture.sky(light[i])};
            for (float[][] q : Windows.cut(pane, corners, face)) {
                for (int i = 0; i < 4; i++) {
                    float[] c = q[i];
                    out.pos(i, c[0], c[1], c[2]).uv(i, c[3], c[4]).lightmap(i, LightTexture.pack(Math.round(c[5]), Math.round(c[6])));
                }
                out.spriteBake(sprite, MutableQuadView.BAKE_NORMALIZED).color(-1, -1, -1, -1).colorIndex(-1).nominalFace(face).cullFace(pane.cells() == null ? cull : null).material(material).emit();
            }
        });
    }

    // ---- the fog on the inside, which is drawn over the finished picture ----
    private static Windows.Pane cutting;
    private static Direction side;
    private static float ox, oy, oz;
    private static final float[][] CORNERS = new float[4][];
    private static int count;

    /** Call before the four corners of a face are drawn. */
    public static void begin(BlockPos pos, Direction d, Vec3 camera) {
        var level = Minecraft.getInstance().level;
        Windows.Pane p = level == null ? null : Windows.at(level, pos, level.getBlockState(pos));
        cutting = p != null && (p.cells() != null || p.x() != 0 || p.z() != 0) ? p : null;
        side = d; count = 0;
        ox = (float) (pos.getX() - camera.x); oy = (float) (pos.getY() - camera.y); oz = (float) (pos.getZ() - camera.z);
    }

    /** @return false when this face needs no cut */
    public static boolean corner(float x, float y, float z, float... rest) {
        if (cutting == null) return false;
        float[] c = new float[3 + rest.length];
        c[0] = x - ox + (float) cutting.x(); c[1] = y - oy; c[2] = z - oz + (float) cutting.z();
        System.arraycopy(rest, 0, c, 3, rest.length);
        CORNERS[count++ & 3] = c;
        return true;
    }

    public static void endFog(BufferBuilder out, int overlay) {
        if (cutting == null) return;
        for (float[][] q : Windows.cut(cutting, CORNERS, side)) for (float[] c : q)
            out.addVertex(c[0] + ox, c[1] + oy, c[2] + oz, Math.round(c[3]) << 24 | 0xFFFFFF, c[4], c[5], overlay, LightTexture.pack(Math.round(c[6]), Math.round(c[7])), side.getStepX(), 0, side.getStepZ());
        cutting = null;
    }

    public static void endMask(BufferBuilder out) {
        if (cutting == null) return;
        for (float[][] q : Windows.cut(cutting, CORNERS, side)) for (float[] c : q) out.addVertex(c[0] + ox, c[1] + oy, c[2] + oz).setColor(255, 255, 255, Math.round(c[3]));
        cutting = null;
    }

    private Films() {}
}
