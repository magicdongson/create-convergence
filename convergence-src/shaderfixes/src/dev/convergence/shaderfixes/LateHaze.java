// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.irisshaders.iris.Iris;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.slf4j.LoggerFactory;

/** The weather's haze, see {@link PackWeather}, for shader packs that know nothing of it (Complementary and any other): laid over their finished picture by the distance of
 *  each pixel. The dusk of a solar eclipse goes the same way. Only the Eclipse Convergence pack takes the haze as uniforms and draws it itself. The packs' files stay as they are. */
public final class LateHaze {
    private static final String VERTEX = """
        #version 330 core
        out vec2 place;
        void main() { place = vec2(gl_VertexID == 1 ? 3.0 : -1.0, gl_VertexID == 2 ? 3.0 : -1.0); gl_Position = vec4(place, 0.0, 1.0); }
        """;
    private static final String FRAGMENT = """
        #version 330 core
        in vec2 place;
        out vec4 colour;
        uniform sampler2D depth;
        uniform mat4 back;      // from the screen to the world around the camera
        uniform vec4 haze;      // colour, and how much one block of air holds
        uniform float clear;    // blocks of clear air under a roof
        uniform float most;     // rain and snow are in the picture already and must not drown
        uniform float dark;     // how much light a solar eclipse takes
        void main() {
            float d = texelFetch(depth, ivec2(gl_FragCoord.xy), 0).r;
            vec4 p = back * vec4(place, d * 2.0 - 1.0, 1.0);
            vec3 way = p.xyz / p.w;
            float far = length(way);
            // the haze lies on the ground: the sky is seen through less of it the higher one looks
            if (d >= 1.0) far = min(max(far, 400.0), 70.0 / max(normalize(way).y, 0.001));
            float a = 1.0 - exp(-haze.a * max(far - clear, 0.0));
            float grain = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) - 0.5;
            a = clamp(a, 0.0, most);
            float all = 1.0 - (1.0 - dark) * (1.0 - a);
            vec3 mixed = haze.rgb * (1.0 - 0.8 * dark) * a + vec3(0.015, 0.02, 0.045) * dark * (1.0 - a);
            colour = vec4(mixed / max(all, 0.0001), clamp(all + grain / 255.0, 0.0, 1.0));
        }
        """;
    private static int program = -1, vao, copy = -1, copied = -1, wide, high, kind;
    private static float open;
    private static long last;
    /** How much of the haze was drawn in the last frame, for the test. */
    public static float now;

    private LateHaze() {}

    static void onStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        now = 0;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || program == 0 || !Iris.isPackInUseQuick() || PackEclipse.drawn()) return;
        var camera = event.getCamera();
        // deep under the ground there is no weather
        float light = mc.level.getBrightness(LightLayer.SKY, BlockPos.containing(camera.getPosition())) / 15F;
        long time = System.nanoTime(); open += (Mth.clamp(light * 1.6F, 0, 1) - open) * Math.min(1, (time - last) / 1e9F * 1.5F); last = time;
        if (camera.getFluidInCamera() != FogType.NONE) return;
        Vector4f haze = PackWeather.haze(), air = PackWeather.air();
        float thick = haze.w * open, dark = 0.42F * Mth.clamp(PackEclipse.uniform().z, 0, 1) * open; // these packs dim their sunlight only a little in an eclipse
        if (thick < 1e-5F && dark < 0.004F) return;
        now = thick;
        LateDepth.ready();
        draw(event, haze, thick, air.x, dark);
    }

    private static void draw(RenderLevelStageEvent event, Vector4f haze, float thick, float clear, float dark) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (program < 0 && (program = program()) == 0) return;
        int unit = GlStateManager._getActiveTexture();
        RenderSystem.activeTexture(GL20.GL_TEXTURE0);
        int bound = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), sampler = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
        int used = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM), array = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        boolean test = GL11.glIsEnabled(GL11.GL_DEPTH_TEST), mask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK), cull = GL11.glIsEnabled(GL11.GL_CULL_FACE), blend = GL11.glIsEnabled(GL11.GL_BLEND);
        depth(main);
        main.bindWrite(true);
        GlStateManager._disableDepthTest(); GlStateManager._depthMask(false); GlStateManager._disableCull();
        RenderSystem.enableBlend(); RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        GlStateManager._bindTexture(copied); GL33.glBindSampler(0, 0);
        GlStateManager._glUseProgram(program); GlStateManager._glBindVertexArray(vao);
        Matrix4f back = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).invert();
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(program, "back"), false, back.get(new float[16]));
        GL20.glUniform4f(GL20.glGetUniformLocation(program, "haze"), seen(haze.x), seen(haze.y), seen(haze.z), thick);
        GL20.glUniform1f(GL20.glGetUniformLocation(program, "clear"), clear); GL20.glUniform1f(GL20.glGetUniformLocation(program, "dark"), dark);
        var level = Minecraft.getInstance().level; GL20.glUniform1f(GL20.glGetUniformLocation(program, "most"), Mth.lerp(level == null ? 0 : level.getRainLevel(1), 0.97F, 0.62F));
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
        GlStateManager._glBindVertexArray(array); BufferUploader.invalidate(); GlStateManager._glUseProgram(used);
        GL33.glBindSampler(0, sampler); GlStateManager._bindTexture(bound); RenderSystem.activeTexture(unit);
        RenderSystem.defaultBlendFunc(); if (!blend) RenderSystem.disableBlend();
        GlStateManager._depthMask(mask); if (test) GlStateManager._enableDepthTest(); if (cull) GlStateManager._enableCull();
    }

    /** Light to the colour of the screen. */
    private static float seen(float light) { return (float) Math.pow(Mth.clamp(light, 0, 1), 1 / 2.2); }

    /** The picture's depth in a texture of our own: what is being drawn into may not be read. */
    private static void depth(RenderTarget main) {
        GlStateManager._bindTexture(main.getDepthTextureId());
        int format = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_INTERNAL_FORMAT);
        if (copy < 0) { copy = GlStateManager.glGenFramebuffers(); copied = GlStateManager._genTexture(); }
        if (main.width != wide || main.height != high || format != kind) {
            boolean stencil = format == GL30.GL_DEPTH24_STENCIL8 || format == GL30.GL_DEPTH32F_STENCIL8;
            GlStateManager._bindTexture(copied);
            GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, format, main.width, main.height, 0, stencil ? GL30.GL_DEPTH_STENCIL : GL11.GL_DEPTH_COMPONENT,
                format == GL30.GL_DEPTH24_STENCIL8 ? GL30.GL_UNSIGNED_INT_24_8 : format == GL30.GL_DEPTH32F_STENCIL8 ? GL30.GL_FLOAT_32_UNSIGNED_INT_24_8_REV : GL11.GL_FLOAT, null);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST); GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, copy);
            GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, stencil ? GL30.GL_DEPTH_STENCIL_ATTACHMENT : GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, copied, 0);
            GL11.glDrawBuffer(GL11.GL_NONE); GL11.glReadBuffer(GL11.GL_NONE);
            wide = main.width; high = main.height; kind = format;
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId); GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, copy);
        GlStateManager._glBlitFrameBuffer(0, 0, wide, high, 0, 0, wide, high, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
    }

    /** 0: the driver refused, then there is no haze. */
    private static int program() {
        int p = GL20.glCreateProgram();
        for (int type : new int[] {GL20.GL_VERTEX_SHADER, GL20.GL_FRAGMENT_SHADER}) {
            int s = GL20.glCreateShader(type); GL20.glShaderSource(s, type == GL20.GL_VERTEX_SHADER ? VERTEX : FRAGMENT); GL20.glCompileShader(s);
            if (GL20.glGetShaderi(s, GL20.GL_COMPILE_STATUS) == 0) LoggerFactory.getLogger("shaderfixes").error("Late haze: {}", GL20.glGetShaderInfoLog(s));
            GL20.glAttachShader(p, s); GL20.glDeleteShader(s);
        }
        GL20.glLinkProgram(p);
        if (GL20.glGetProgrami(p, GL20.GL_LINK_STATUS) == 0) { LoggerFactory.getLogger("shaderfixes").error("Late haze: {}", GL20.glGetProgramInfoLog(p)); GL20.glDeleteProgram(p); return 0; }
        vao = GlStateManager._glGenVertexArrays();   // the sampler is unit 0 by itself
        LoggerFactory.getLogger("shaderfixes").info("The shader pack knows no weather haze: laid over its picture");
        return p;
    }
}
