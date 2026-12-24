package dev.convergence.supergear.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.convergence.supergear.GearColors;
import dev.convergence.supergear.SuperGear;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Colors the gray armor textures. A vertex color can only darken, which would leave dark plates without highlights and
 * white ones gray, so each color set gets its own small texture. Textures are reused, and each wearer costs one lookup.
 */
final class Paint {
    /** One painted texture. The name stays, the pixels change when another color set needs the room. */
    private static final class Can { ResourceLocation id; DynamicTexture texture; int a, b; long used; }

    private static final int KEEP = 24;
    /** Milliseconds. Short, because dragging a color bar asks for a new color every frame. */
    private static final long IDLE = 250;
    private static final List<Can> SOLID = new ArrayList<>(), GLOW = new ArrayList<>();
    private static int[] plate, trim, glow;
    private static int width, height;

    static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(SuperGear.ID, path); }

    static ResourceLocation solid(GearColors c) { return find(SOLID, "solid", c.plate(), c.trim()); }
    static ResourceLocation glow(GearColors c) { return find(GLOW, "glow", c.glow(), 0); }

    /** Resource packs changed: read the gray textures again and paint anew. */
    static void clear() {
        plate = trim = glow = null;
        for (var cans : List.of(SOLID, GLOW)) {
            for (Can c : cans) Minecraft.getInstance().getTextureManager().release(c.id);
            cans.clear();
        }
    }

    private static ResourceLocation find(List<Can> cans, String name, int a, int b) {
        long now = Util.getMillis();
        Can old = null;
        for (Can c : cans) {
            if (c.a == a && c.b == b) { c.used = now; return c.id; }
            if (old == null || c.used < old.used) old = c;
        }
        if (plate == null) { plate = read("plate"); trim = read("trim"); glow = read("glow"); }
        // only reuse one that no frame in flight can still be drawing
        if (old == null || cans.size() < KEEP || now - old.used < IDLE) {
            old = new Can();
            old.id = id("painted/" + name + "_" + cans.size());
            old.texture = new DynamicTexture(width, height, true);
            Minecraft.getInstance().getTextureManager().register(old.id, old.texture);
            cans.add(old);
        }
        old.a = a; old.b = b; old.used = now;
        NativeImage to = old.texture.getPixels();
        boolean solid = cans == SOLID;
        for (int i = 0; i < width * height; i++) {
            int p = solid ? pixel(plate[i], a, pixel(trim[i], b, 0)) : pixel(glow[i], a, 0);
            to.setPixelRGBA(i % width, i / width, p);
        }
        old.texture.upload();
        return old.id;
    }

    private static int pixel(int gray, int rgb, int other) { return gray < 0 ? other : 0xFF000000 | ramp(rgb, gray, 0) << 16 | ramp(rgb, gray, 8) << 8 | ramp(rgb, gray, 16); }

    /** Gray to color, one channel: 128 is the color, below goes dark, above goes to a bright tint of it. Same sums as in supergear_art.py. */
    private static int ramp(int rgb, int gray, int shift) {
        float c = rgb >> shift & 255;
        return (int) (gray <= 128 ? c * (.18F + .82F * gray / 128) : c + (Math.min(255, c * 2.6F + 40) - c) * (gray - 128) / 127);
    }

    /** The gray of every pixel, -1 where the picture is empty. */
    private static int[] read(String part) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(id("textures/models/armor/convergence_" + part + ".png")); NativeImage im = NativeImage.read(in)) {
            width = im.getWidth(); height = im.getHeight();
            int[] out = new int[width * height];
            for (int i = 0; i < out.length; i++) { int p = im.getPixelRGBA(i % width, i / width); out[i] = p >>> 24 < 128 ? -1 : p & 255; }
            return out;
        } catch (IOException e) { throw new IllegalStateException("Convergence armor has no texture: " + part, e); }
    }

    /** Like the glowing eyes of mobs, but with the small push to the front that armor gets, or it would hide behind the armor. */
    static RenderType light(ResourceLocation texture) { return Types.LIGHT.apply(texture); }

    private static final class Types extends RenderType {
        private Types() { super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {}); }
        static final Function<ResourceLocation, RenderType> LIGHT = Util.memoize(t -> create("supergear_light", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true,
                CompositeState.builder().setShaderState(RENDERTYPE_EYES_SHADER).setTextureState(new TextureStateShard(t, false, false)).setTransparencyState(ADDITIVE_TRANSPARENCY)
                        .setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).setLayeringState(VIEW_OFFSET_Z_LAYERING).createCompositeState(false)));
    }

    private Paint() {}
}
