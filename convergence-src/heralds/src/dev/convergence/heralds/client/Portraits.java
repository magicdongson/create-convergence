package dev.convergence.heralds.client;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.convergence.heralds.Heralds;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Diorama cuts a face from a mob's model where it is made of the game's own parts. The models of several mods are not, and their mobs were bare dots. Each such kind is photographed once, from the front, when it first
 *  comes on the map: its head and shoulders, or all of it if it is wide. So it looks as it does in the world, in the resource packs of the day. */
public final class Portraits {
    public static final int SIZE = 16;
    private static final int SHOT = 128;
    private static final Map<EntityType<?>, ResourceLocation> DONE = new HashMap<>();
    private static final ArrayDeque<EntityType<?>> WANTED = new ArrayDeque<>();
    private static TextureTarget target;

    private Portraits() {}

    /** The picture, or null: not taken yet, or nothing to see. */
    public static ResourceLocation of(Entity e) {
        if (!(e instanceof LivingEntity)) return null;
        EntityType<?> t = e.getType();
        ResourceLocation at = DONE.get(t);
        if (at == null && !DONE.containsKey(t)) { DONE.put(t, null); WANTED.add(t); }
        return at;
    }

    /** New resource packs, new looks. */
    static void forget() {
        for (ResourceLocation r : DONE.values()) if (r != null) Minecraft.getInstance().getTextureManager().release(r);
        DONE.clear();
        WANTED.clear();
    }

    /** One a tick, outside of the world's own drawing. */
    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (WANTED.isEmpty() || mc.level == null || mc.player == null) return;
        EntityType<?> t = WANTED.poll();
        NativeImage image = take(t);
        if (image == null) return;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(t), at = ResourceLocation.fromNamespaceAndPath(Heralds.ID, "portrait/" + id.getNamespace() + "/" + id.getPath());
        mc.getTextureManager().register(at, new DynamicTexture(image));
        DONE.put(t, at);
    }

    /** Null if it cannot be made or shows nothing. */
    public static NativeImage take(EntityType<?> type) {
        try {
            if (!(type.create(Minecraft.getInstance().level) instanceof LivingEntity e)) return null;
            float r = Math.max(e.getBbHeight() * 0.6F, e.getBbWidth() * 0.8F) + 0.2F;
            for (int i = 0; i < 4; i++, r *= 1.7F) {
                NativeImage big = shoot(e, r);
                try {
                    int[] b = bounds(big);
                    if (b == null) return null;
                    boolean cut = b[0] == 0 || b[1] == 0 || b[2] == SHOT - 1;
                    if (!cut || i == 3) return small(big, b);
                } finally { big.close(); }
            }
        } catch (RuntimeException | LinkageError x) { // a mob whose drawing needs more than being there: it keeps its dot
            LoggerHolder.LOG.debug("No portrait of {}", type, x);
        }
        return null;
    }

    private static final class LoggerHolder { static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(Heralds.ID); }

    private static NativeImage shoot(LivingEntity e, float r) {
        Minecraft mc = Minecraft.getInstance();
        e.setPos(mc.player.position());
        e.xo = e.xOld = e.getX(); e.yo = e.yOld = e.getY(); e.zo = e.zOld = e.getZ();
        e.setYRot(0); e.yRotO = 0; e.setXRot(0); e.xRotO = 0;
        e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = 0;
        if (target == null) { target = new TextureTarget(SHOT, SHOT, true, Minecraft.ON_OSX); target.setClearColor(0, 0, 0, 0); }
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(-r, r, -r, r, -500, 500), VertexSorting.ORTHOGRAPHIC_Z);
        var view = RenderSystem.getModelViewStack();
        view.pushMatrix().identity();
        RenderSystem.applyModelViewMatrix();
        FogRenderer.setupNoFog();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderLights(new Vector3f(0.4F, 0.9F, 1).normalize(), new Vector3f(-0.6F, 0.5F, 1).normalize());
        var dispatcher = mc.getEntityRenderDispatcher();
        var buffers = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        try {
            dispatcher.setRenderShadow(false);
            dispatcher.overrideCameraOrientation(new Quaternionf());
            float up = e.getBbHeight() / 2;
            RenderSystem.runAsFancy(() -> dispatcher.render(e, 0, -up, 0, 0, 1, pose, buffers, 0xF000F0));
            buffers.endBatch();
            NativeImage out = new NativeImage(SHOT, SHOT, false);
            RenderSystem.bindTexture(target.getColorTextureId());
            out.downloadTexture(0, false);
            out.flipY();
            return out;
        } catch (RuntimeException | LinkageError x) {
            try { buffers.endBatch(); } catch (RuntimeException y) { x.addSuppressed(y); } // what it left half drawn must not turn up in the world
            throw x;
        } finally {
            dispatcher.setRenderShadow(true);
            view.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            mc.getMainRenderTarget().bindWrite(true);
        }
    }

    private static boolean solid(int abgr) { return (abgr >>> 24) > 100; }

    /** Left, top, right, bottom of what is there. */
    private static int[] bounds(NativeImage i) {
        int x0 = SHOT, y0 = SHOT, x1 = -1, y1 = -1, n = 0;
        for (int y = 0; y < SHOT; y++) for (int x = 0; x < SHOT; x++) if (solid(i.getPixelRGBA(x, y))) { x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y); n++; }
        return n < 30 ? null : new int[]{x0, y0, x1, y1};
    }

    /** A square of it in few pixels, each the mean of what it covers. Of something taller than wide it is the upper part, around the middle of what is up there. */
    private static NativeImage small(NativeImage big, int[] b) {
        int w = b[2] - b[0] + 1, h = b[3] - b[1] + 1;
        double side = h > w * 1.15 ? Math.max(w * 0.8, h * 0.42) : Math.max(w, h), cx = (b[0] + b[2] + 1) / 2.0, top = h > w * 1.15 ? b[1] : (b[1] + b[3] + 1 - side) / 2;
        if (h > w * 1.15) {
            long sum = 0, n = 0;
            for (int y = b[1]; y < b[1] + h / 4; y++) for (int x = b[0]; x <= b[2]; x++) if (solid(big.getPixelRGBA(x, y))) { sum += x; n++; }
            if (n > 0) cx = (double) sum / n + 0.5;
        }
        NativeImage out = new NativeImage(SIZE, SIZE, true);
        double cell = side / SIZE;
        for (int py = 0; py < SIZE; py++) for (int px = 0; px < SIZE; px++) {
            int x0 = (int) (cx - side / 2 + px * cell), y0 = (int) (top + py * cell), n = 0, all = 0, r = 0, g = 0, bl = 0;
            for (int y = y0; y < Math.max(y0 + 1, y0 + cell); y++) for (int x = x0; x < Math.max(x0 + 1, x0 + cell); x++) {
                all++;
                if (x < 0 || y < 0 || x >= SHOT || y >= SHOT) continue;
                int c = big.getPixelRGBA(x, y);
                if (!solid(c)) continue;
                n++; r += c & 255; g += c >> 8 & 255; bl += c >> 16 & 255;
            }
            if (n * 5 >= all * 2) out.setPixelRGBA(px, py, 0xFF000000 | lift(bl / n) << 16 | lift(g / n) << 8 | lift(r / n));
        }
        return out;
    }

    /** Many of them are nearly black, as is the ground of the map. */
    private static int lift(int c) { return Math.min(255, (int) (255 * Math.pow(c / 255.0, 0.75))); }
}
