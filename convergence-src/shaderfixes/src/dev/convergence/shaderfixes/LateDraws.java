package dev.convergence.shaderfixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.pipeline.programs.ExtendedShader;
import net.irisshaders.iris.pipeline.programs.FallbackShader;
import net.irisshaders.iris.shadows.ShadowRenderingState;
import net.irisshaders.iris.vertices.ImmediateState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.LoggerFactory;

/** Effects that a shader pack cannot show, drawn once its picture is finished. Two kinds end up here:
 *  <ul><li>anything drawn with a shader that a mod brings itself: Iris knows no place for it in the pack and drops it without a word;
 *  <li>render types registered with {@link #flat}: glows and veils that a mod sends as entities when a pack is on. The pack lights
 *  them like solid things and replaces their blending, so they came out as grey streaks and white discs.</ul>
 *  The vertices are copied with the matrices of that moment and drawn after the level, still hidden by whatever is in front. */
public final class LateDraws {
    private record Held(RenderType type, ShaderInstance shader, MeshData mesh, Matrix4f view, Matrix4f projection, VertexSorting sorting, float[] colour, float fogStart, float fogEnd) {}

    private static final Set<RenderType> FLAT = Collections.newSetFromMap(new IdentityHashMap<>());
    /** Flat types whose see-through is a pattern of holes in the texture: how much thicker than meant the mod draws each. */
    private static final Map<RenderType, Float> STRIPED = new IdentityHashMap<>();
    private static final Set<String> SEEN = new HashSet<>();
    private static final List<Held> held = new ArrayList<>();
    private static final ByteBufferBuilder MEMORY = new ByteBufferBuilder(1 << 18);

    private LateDraws() {}

    /** Draw this type late, with its own blending and without the pack's light. Its texture must be plain white: it is left out, as the
     *  textured shader drops everything fainter than a tenth and soft glows got a hard edge. */
    public static void flat(RenderType type) { FLAT.add(type); }

    /** As {@link #flat}, for Create: Atmospherics' veil_coverage texture: row 0 to 15 of it is full of ever more stripes, because a
     *  pack knows no half see-through things. The row becomes real transparency again: mist came out as white banded sheets
     *  and thin haze as a few long hairlines in the sky. */
    public static void striped(RenderType type, float boost) { flat(type); STRIPED.put(type, boost); }

    private static void unstripe(MeshData mesh, MeshData copy, float boost) {
        VertexFormat from = mesh.drawState().format(), to = copy.drawState().format();
        long row = MemoryUtil.memAddress(mesh.vertexBuffer()) + from.getOffset(VertexFormatElement.UV0) + 4;
        long alpha = MemoryUtil.memAddress(copy.vertexBuffer()) + to.getOffset(VertexFormatElement.COLOR) + 3;
        for (int i = 0; i < copy.drawState().vertexCount(); i++, row += from.getVertexSize(), alpha += to.getVertexSize()) {
            float cover = Math.clamp((MemoryUtil.memGetFloat(row) * 16 - 0.5F) / 15 / boost, 0, 1);
            // some effects also keep it in the colour, but without the dimming the mod means for shader packs
            MemoryUtil.memPutByte(alpha, (byte) Math.min(MemoryUtil.memGetByte(alpha) & 255, Math.round(255 * cover)));
        }
    }

    /** Called with the type's state set up, right before it draws. True: it is kept for later and must not be drawn now. */
    public static boolean hold(RenderType type, MeshData mesh) {
        if (!ImmediateState.isRenderingLevel || !Iris.isPackInUseQuick()) return false;
        boolean flat = FLAT.contains(type);
        ShaderInstance shader = RenderSystem.getShader();
        if (!flat && (shader == null || shader instanceof ExtendedShader || shader instanceof FallbackShader)) return false;
        if (shader != null && shader == GameRenderer.getRendertypeOutlineShader()) return false; // glowing mobs: a mask for the outline, not a picture
        if (ShadowRenderingState.areShadowsCurrentlyBeingRendered()) { if (flat) mesh.close(); return flat; }
        MeshData copy = copy(mesh, flat ? DefaultVertexFormat.POSITION_COLOR : shader.getVertexFormat());
        if (copy == null) return false;
        Float boost = STRIPED.get(type);
        if (boost != null) unstripe(mesh, copy, boost);
        held.add(new Held(type, flat ? null : shader, copy, new Matrix4f(RenderSystem.getModelViewMatrix()), new Matrix4f(RenderSystem.getProjectionMatrix()),
            RenderSystem.getVertexSorting(), RenderSystem.getShaderColor().clone(), RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd()));
        String what = flat ? type.toString().split(":")[0] : shader.getName();
        if (SEEN.add(what)) LoggerFactory.getLogger("shaderfixes").info("The shader pack cannot show {}: drawn after it", what);
        mesh.close();
        return true;
    }

    /** The same vertices in another format. Iris widens some formats while the level is drawn, so parts are found by name. Null if a part is missing. */
    private static MeshData copy(MeshData mesh, VertexFormat to) {
        MeshData.DrawState draw = mesh.drawState();
        VertexFormat from = draw.format();
        List<VertexFormatElement> parts = to.getElements();
        for (VertexFormatElement e : parts) if (!from.contains(e)) return null;
        ByteBuffer in = mesh.vertexBuffer();
        long source = MemoryUtil.memAddress(in);
        int count = draw.vertexCount(), wide = to.getVertexSize(), step = from.getVertexSize();
        long target = MEMORY.reserve(count * wide);
        if (from == to) MemoryUtil.memCopy(source, target, (long) count * wide);
        else for (VertexFormatElement e : parts) {
            int a = from.getOffset(e), b = to.getOffset(e), size = e.byteSize();
            for (int i = 0; i < count; i++) MemoryUtil.memCopy(source + (long) i * step + a, target + (long) i * wide + b, size);
        }
        ByteBufferBuilder.Result result = MEMORY.build();
        return result == null ? null : new MeshData(result, new MeshData.DrawState(to, count, draw.indexCount(), draw.mode(), draw.indexType()));
    }

    static void onStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        if (!held.isEmpty()) LateDepth.ready();
        LateDepth.frameDone(); // the sun beams come before
        if (held.isEmpty()) return;
        Matrix4fStack view = RenderSystem.getModelViewStack();
        RenderSystem.backupProjectionMatrix();
        float[] colour = RenderSystem.getShaderColor().clone();
        float fogStart = RenderSystem.getShaderFogStart(), fogEnd = RenderSystem.getShaderFogEnd();
        view.pushMatrix();
        try {
            for (Held h : held) {
                view.set(h.view);
                RenderSystem.applyModelViewMatrix();
                RenderSystem.setProjectionMatrix(h.projection, h.sorting);
                h.type.setupRenderState();
                Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
                RenderSystem.setShaderColor(h.colour[0], h.colour[1], h.colour[2], h.colour[3]);
                RenderSystem.setShaderFogStart(h.fogStart);
                RenderSystem.setShaderFogEnd(h.fogEnd);
                if (h.shader == null) { RenderSystem.setShader(GameRenderer::getPositionColorShader); RenderSystem.depthMask(false); }
                else RenderSystem.setShader(() -> h.shader);
                BufferUploader.drawWithShader(h.mesh);
                RenderSystem.depthMask(true);
                h.type.clearRenderState();
            }
        } finally {
            held.clear();
            view.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.setShaderColor(colour[0], colour[1], colour[2], colour[3]);
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
        }
    }
}
