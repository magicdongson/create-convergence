package dev.convergence.shaderfixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

/** Create: Atmospherics' sunbeams are light added to the picture. A shader pack replaces the blending of everything drawn
 *  into its own buffers, so there they came out as dim solid stripes. With a pack in use they are held back and drawn here,
 *  once the pack has finished its picture: added light again, still hidden by whatever stands in front (the depth is kept). */
public final class LateSunBeams {
    private static final RenderType GLOW = Type.glow();
    private static Consumer<VertexConsumer> held;
    private static final Matrix4f VIEW = new Matrix4f(), PROJECTION = new Matrix4f();
    private static boolean drawing;

    private LateSunBeams() {}

    /** True while the beams are drawn from here: then the mod's own code has to run. */
    public static boolean drawing() { return drawing; }

    /** Keep this frame's beams, with the matrices they would have been drawn with. */
    public static void hold(Consumer<VertexConsumer> beams) {
        held = beams;
        VIEW.set(RenderSystem.getModelViewMatrix());
        PROJECTION.set(RenderSystem.getProjectionMatrix());
    }

    static void onStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || held == null) return;
        Consumer<VertexConsumer> beams = held;
        held = null;
        LateDepth.ready();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        drawing = true;
        try {
            beams.accept(buffer);
        } finally {
            drawing = false;
        }
        MeshData mesh = buffer.build();
        if (mesh == null) return;
        Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        Matrix4fStack view = RenderSystem.getModelViewStack();
        RenderSystem.backupProjectionMatrix();
        view.pushMatrix();
        try {
            view.set(VIEW);
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(PROJECTION, VertexSorting.DISTANCE_TO_ORIGIN);
            GLOW.draw(mesh);
        } finally {
            view.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
        }
    }

    /** Only here to reach the protected render states. */
    private abstract static class Type extends RenderStateShard {
        private Type() { super("shaderfixes", () -> {}, () -> {}); }

        static RenderType glow() {
            return RenderType.create("shaderfixes_sun_beams", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
                RenderType.CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
        }
    }
}
