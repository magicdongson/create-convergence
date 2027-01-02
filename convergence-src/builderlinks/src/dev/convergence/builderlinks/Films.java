package dev.convergence.builderlinks;

import com.duffopuffo.weatherglass.client.FilmLayout;
import com.duffopuffo.weatherglass.client.FilmLight;
import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.FogBlur;
import com.duffopuffo.weatherglass.client.FrostPattern;
import com.duffopuffo.weatherglass.client.GlassBlocks;
import com.duffopuffo.weatherglass.client.PlainGlass;
import com.duffopuffo.weatherglass.client.RainExposure;
import com.duffopuffo.weatherglass.WeatherGlassConfig;
import com.duffopuffo.weatherglass.neoforge.FrapiGlassModel;
import com.mojang.blaze3d.vertex.BufferBuilder;
import dev.convergence.builderlinks.mixin.WeatherFilmsAccessor;
import dev.convergence.builderlinks.mixin.WeatherWrappedAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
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

    /** How far the frost grows into the glass from an edge. */
    private static final float FROST = 6 / 16F;

    /**
     * Frost along the cuts. Weather Glass has it at the borders of a window, where the next block has no glass; the edge that a slab or stairs cut into the glass
     * was left bare, a light line between the frosted ones.
     */
    static void edges(BlockAndTintGetter level, BlockPos pos, Windows.Pane pane, RenderContext ctx, Supplier<List<BakedQuad>> quads) {
        if (ctx.getRenderType() != null && ctx.getRenderType() != RenderType.translucent()) return;
        if (pane == null || pane.cells() == null || !GlassBlocks.isPane(pane.glass()) || !(Minecraft.getInstance().getBlockRenderer().getBlockModel(pane.glass()) instanceof FrapiGlassModel m)) return;
        WeatherGlassConfig config = WeatherGlassConfig.get();
        if (!config.enabled() || !config.snowOn() || PlainGlass.has(pos)) return;
        List<ThinQuads.Rim> rims = null;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            float[] span = FilmLayout.span(pane.glass(), side);
            if (span == null) continue;
            int weather = RainExposure.check(level, pos, side);
            if ((weather & 1) == 0 || (weather & 4) == 0 || (weather & 8) != 0 && (weather & 2) != 0) continue;
            var films = ((WeatherFilmsAccessor) (Object) m).links$films();
            int res = FilmSprites.res(config.snowPixels);
            TextureAtlasSprite sprite; float gap; boolean behind = false;
            // number 1 has its frost at the top
            if (RainExposure.outside(level, pos, side)) { sprite = films.frost()[res][1]; gap = .0027F; }
            else if (config.inside && RainExposure.outside(level, pos, side.getOpposite()) && FilmSprites.rimVisibility() > 0) { sprite = films.rim()[res][1 + 16 * FrostPattern.rimVariant(pos, side)]; gap = -.0032F; behind = FogBlur.selfDrawn(); }
            else continue;
            FilmSprites.frostFilms = true; FilmSprites.frosty(pos);
            if (rims == null) rims = ThinQuads.rims(quads.get());
            if (rims.isEmpty()) return;
            if (material == null) material = RendererAccess.INSTANCE.getRenderer().materialFinder().blendMode(BlendMode.TRANSLUCENT).ambientOcclusion(TriState.FALSE).find();
            int[] light = FilmLight.corners(level, pos, side);
            for (ThinQuads.Rim rim : rims) if (rim.side() == side) for (float[][] q : edge(rim.corners(), pane, side, gap, light)) for (int back = behind ? 1 : 0; back < 2; back++) {
                var out = ctx.getEmitter();
                for (int i = 0; i < 4; i++) {
                    float[] c = q[back == 0 ? i : 3 - i];
                    out.pos(i, c[0], c[1], c[2]).uv(i, c[3], c[4]).lightmap(i, LightTexture.pack(Math.round(c[5]), Math.round(c[6])));
                }
                out.spriteBake(sprite, MutableQuadView.BAKE_NORMALIZED).color(-1, -1, -1, -1).colorIndex(-1).nominalFace(back == 0 ? side : side.getOpposite()).cullFace(null).material(material).emit();
            }
        }
    }

    /** @return faces of four corners: the place, the place in the picture, and the light */
    private static List<float[][]> edge(float[][] rim, Windows.Pane pane, Direction side, float gap, int[] light) {
        boolean x = side.getAxis() == Direction.Axis.X; // the glass lies along z
        int h = x ? 2 : 0;
        // which way the distance from the cut grows
        float gh = 0, gy = 0, most = 0;
        for (int i = 0; i < 4; i++) {
            float[] a = rim[i], b = rim[(i + 1) % 4], c = rim[(i + 2) % 4];
            float abh = b[h] - a[h], aby = b[1] - a[1], ach = c[h] - a[h], acy = c[1] - a[1], det = abh * acy - aby * ach;
            if (Math.abs(det) <= most) continue;
            most = Math.abs(det); gh = ((b[3] - a[3]) * acy - (c[3] - a[3]) * aby) / det; gy = ((c[3] - a[3]) * abh - (b[3] - a[3]) * ach) / det;
        }
        float l = (float) Math.hypot(gh, gy);
        if (l < .1F) return List.of();
        gh /= l; gy /= l;
        boolean up = Math.abs(gy) < .7F;
        float[][] corners = new float[4][];
        for (int i = 0; i < 4; i++) {
            float[] c = rim[i].clone();
            float far = c[3];
            if (far > .12F) { c[h] += gh * (FROST - .125F); c[1] += gy * (FROST - .125F); far = FROST; } else if (far < .004F) far = 0;
            c[x ? 0 : 2] += side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? gap : -gap;
            float px = c[0] - (float) pane.x(), pz = c[2] - (float) pane.z();
            int lit = FilmLight.at(light, 0, FilmLight.along(side, px, pz), FilmLight.across(side, c[1], pz));
            corners[i] = new float[] {c[0], c[1], c[2], up ? 1 - c[1] : c[h], far, LightTexture.block(lit), LightTexture.sky(lit)};
        }
        return Windows.cut(pane, corners, side);
    }

    /** The cuts of one face of the glass, for the frost that is drawn over the finished picture. */
    public record Cuts(Windows.Pane pane, List<float[][]> rims) {}

    public static Cuts cuts(BlockAndTintGetter level, BlockPos pos, Direction d) {
        BlockState here = level.getBlockState(pos);
        Windows.Pane pane = Windows.at(level, pos, here);
        if (pane == null || pane.cells() == null || !GlassBlocks.isPane(pane.glass())) return null;
        List<float[][]> out = new ArrayList<>();
        for (ThinQuads.Rim r : ThinQuads.rims(level, pos, here, RandomSource.create(42))) if (r.side() == d) out.add(r.corners());
        return out.isEmpty() ? null : new Cuts(pane, out);
    }

    public static void drawCuts(BufferBuilder out, Cuts cuts, BlockPos pos, Direction d, Vec3 camera, int[] light, int variant, int pixels, int overlay) {
        TextureAtlasSprite s = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(FilmSprites.rimId(pixels, 1 + 16 * variant));
        float x = (float) (pos.getX() - camera.x), y = (float) (pos.getY() - camera.y), z = (float) (pos.getZ() - camera.z);
        for (float[][] rim : cuts.rims) for (float[][] q : edge(rim, cuts.pane, d, -.0028F, light)) for (float[] c : q)
            out.addVertex(c[0] + x, c[1] + y, c[2] + z, -1, s.getU(c[3]), s.getV(c[4]), overlay, LightTexture.pack(Math.round(c[5]), Math.round(c[6])), d.getStepX(), 0, d.getStepZ());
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
