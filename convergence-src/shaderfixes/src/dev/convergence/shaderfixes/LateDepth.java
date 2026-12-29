package dev.convergence.shaderfixes;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.uniforms.SystemTimeUniforms;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Eclipse can draw the world smaller than the screen (TAA_UPSCALING, SCALE_FACTOR) and enlarge the picture at the end, and with TAA it
 *  moves the world by a part of a pixel, differently in every frame. The depth stays small, in the lower left corner, and keeps that
 *  movement, so whatever is drawn after the pack was hidden by a shrunken ghost of the landscape, or flickered where it lies close to
 *  a surface. This makes a depth of full size that stands still, once a frame and only when something late needs it: flat surfaces are
 *  calculated through the coarse points, outlines keep the last frame's depth as long as the neighbouring points still have it. */
public final class LateDepth {
    private static final Logger LOG = LoggerFactory.getLogger("shaderfixes");
    private static final String VERTEX = """
        #version 330 core
        void main() { gl_Position = vec4(vec2(gl_VertexID == 1 ? 3.0 : -1.0, gl_VertexID == 2 ? 3.0 : -1.0), 0.0, 1.0); }
        """;
    private static final String FRAGMENT = """
        #version 330 core
        uniform sampler2D small;
        uniform sampler2D before;
        uniform vec2 scale;
        uniform vec2 jitter;
        uniform ivec2 last;
        float at(ivec2 p) { return texelFetch(small, clamp(p, ivec2(0), last), 0).r; }
        float gentle(float a, float b) { return abs(a) < abs(b) ? a : b; }
        void main() {
            vec2 place = gl_FragCoord.xy * scale + jitter;
            ivec2 p = clamp(ivec2(floor(place)), ivec2(0), last);
            float c = at(p), l = at(p + ivec2(-1, 0)), r = at(p + ivec2(1, 0)), d = at(p + ivec2(0, -1)), u = at(p + ivec2(0, 1));
            vec2 off = clamp(place - vec2(p) - 0.5, -1.0, 1.0);
            float now = clamp(c + off.x * gentle(r - c, c - l) + off.y * gentle(u - c, c - d), 0.0, 1.0);
            // a plane is a plane in this depth too: anything else here is an outline
            if (c >= 1.0 || abs(l + r - 2.0 * c) + abs(d + u - 2.0 * c) > 1.0e-6) {
                float a = at(p + ivec2(-1, -1)), b = at(p + ivec2(1, -1)), e = at(p + ivec2(-1, 1)), f = at(p + ivec2(1, 1));
                float old = texelFetch(before, ivec2(gl_FragCoord.xy), 0).r;
                float near = 1.0e-6 + 1.5 * max(abs(gentle(r - c, c - l)), abs(gentle(u - c, c - d)));
                float gap = min(min(min(abs(old - c), abs(old - l)), min(abs(old - r), abs(old - d))), min(min(abs(old - u), abs(old - a)), min(min(abs(old - b), abs(old - e)), abs(old - f))));
                if (gap <= near) now = old;
            }
            gl_FragDepth = now;
        }
        """;
    private static final float[][] EIGHT = {{1, -3}, {-1, 3}, {5, 1}, {-3, -5}, {-5, 5}, {-7, -1}, {3, 7}, {7, 7}};
    private static final float[][] FOUR = {{-1, -7}, {7, -1}, {1, 7}, {-7, 1}};
    private static final int[] fbo = {-1, -1}, texture = {-1, -1};
    private static int wide, high, kind, turn, program = -1, vao;
    private static boolean done, enlarged;
    private static Pack pack;
    /** How the pack in use draws: its size and whether it moves the picture in four steps or eight. */
    private record Pack(float scale, boolean four) {}

    private LateDepth() {}

    static void frameDone() { done = false; }

    /** True: the depth is one made here. */
    public static boolean ready() {
        if (done) return enlarged;
        done = true;
        pack = pack();
        enlarged = pack != null && program != 0;
        if (!enlarged) return false;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int w = main.width, h = main.height, unit = GlStateManager._getActiveTexture();
        RenderSystem.activeTexture(GL20.GL_TEXTURE1);
        int bound1 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), sampler1 = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
        RenderSystem.activeTexture(GL20.GL_TEXTURE0);
        int bound0 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), sampler0 = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
        int used = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM), array = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING), func = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        boolean test = GL11.glIsEnabled(GL11.GL_DEPTH_TEST), mask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK), cull = GL11.glIsEnabled(GL11.GL_CULL_FACE), scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (program < 0) program = program();
        if (program == 0) return enlarged = false;
        targets(main);
        int to = turn ^= 1;
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo[to]);
        GlStateManager._viewport(0, 0, w, h);
        GlStateManager._enableDepthTest(); GlStateManager._depthFunc(GL11.GL_ALWAYS); GlStateManager._depthMask(true);
        GlStateManager._disableCull();
        if (scissor) GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GlStateManager._bindTexture(main.getDepthTextureId()); GL33.glBindSampler(0, 0);
        RenderSystem.activeTexture(GL20.GL_TEXTURE1);
        GlStateManager._bindTexture(texture[to ^ 1]); GL33.glBindSampler(1, 0);
        GlStateManager._glUseProgram(program);
        GlStateManager._glBindVertexArray(vao);
        int frame = SystemTimeUniforms.COUNTER.getAsInt();
        float[] j = pack.four ? FOUR[frame % 4] : EIGHT[frame % 8];
        GL20.glUniform2f(GL20.glGetUniformLocation(program, "scale"), pack.scale, pack.scale);
        GL20.glUniform2f(GL20.glGetUniformLocation(program, "jitter"), j[0] / 16, j[1] / 16); // eighths, of a pixel's half
        GL20.glUniform2i(GL20.glGetUniformLocation(program, "last"), drawn(w), drawn(h));
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);

        GlStateManager._glBindVertexArray(array);
        BufferUploader.invalidate();
        GlStateManager._glUseProgram(used);
        GL33.glBindSampler(1, sampler1); GlStateManager._bindTexture(bound1);
        RenderSystem.activeTexture(GL20.GL_TEXTURE0);
        GL33.glBindSampler(0, sampler0); GlStateManager._bindTexture(bound0);
        RenderSystem.activeTexture(unit);
        if (scissor) GL11.glEnable(GL11.GL_SCISSOR_TEST);
        if (cull) GlStateManager._enableCull();
        GlStateManager._depthFunc(func); GlStateManager._depthMask(mask);
        if (!test) GlStateManager._disableDepthTest();

        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, fbo[to]);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(false);
        return true;
    }

    /** The last row or column the pack draws: a pixel is drawn when its middle is inside. */
    private static int drawn(int size) { return (int) Math.ceil(size * pack.scale - .5) - 1; }

    private static void targets(RenderTarget main) {
        GlStateManager._bindTexture(main.getDepthTextureId());
        int w = main.width, h = main.height, format = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_INTERNAL_FORMAT);
        if (fbo[0] >= 0 && w == wide && h == high && format == kind) return;
        boolean stencil = format == GL30.GL_DEPTH24_STENCIL8 || format == GL30.GL_DEPTH32F_STENCIL8;
        for (int i = 0; i < 2; i++) {
            if (fbo[i] < 0) { fbo[i] = GlStateManager.glGenFramebuffers(); texture[i] = GlStateManager._genTexture(); }
            GlStateManager._bindTexture(texture[i]);
            // a blit of depth wants the same format on both sides
            GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, format, w, h, 0, stencil ? GL30.GL_DEPTH_STENCIL : GL11.GL_DEPTH_COMPONENT,
                format == GL30.GL_DEPTH24_STENCIL8 ? GL30.GL_UNSIGNED_INT_24_8 : format == GL30.GL_DEPTH32F_STENCIL8 ? GL30.GL_FLOAT_32_UNSIGNED_INT_24_8_REV : GL11.GL_FLOAT, null);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo[i]);
            GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, stencil ? GL30.GL_DEPTH_STENCIL_ATTACHMENT : GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, texture[i], 0);
            GL11.glDrawBuffer(GL11.GL_NONE);
            GL11.glReadBuffer(GL11.GL_NONE);
        }
        wide = w; high = h; kind = format;
        LOG.info("The shader pack draws at {} of the size: steady depth of {}x{} for what is drawn after it", pack.scale, w, h);
    }

    /** 0: the driver refused, late things then use the pack's depth as it is. */
    private static int program() {
        int p = GL20.glCreateProgram();
        for (int kind : new int[] {GL20.GL_VERTEX_SHADER, GL20.GL_FRAGMENT_SHADER}) {
            int s = GL20.glCreateShader(kind);
            GL20.glShaderSource(s, kind == GL20.GL_VERTEX_SHADER ? VERTEX : FRAGMENT);
            GL20.glCompileShader(s);
            if (GL20.glGetShaderi(s, GL20.GL_COMPILE_STATUS) == 0) LOG.error("Late depth: {}", GL20.glGetShaderInfoLog(s));
            GL20.glAttachShader(p, s);
            GL20.glDeleteShader(s);
        }
        GL20.glLinkProgram(p);
        if (GL20.glGetProgrami(p, GL20.GL_LINK_STATUS) == 0) { LOG.error("Late depth: {}", GL20.glGetProgramInfoLog(p)); GL20.glDeleteProgram(p); return 0; }
        int used = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GlStateManager._glUseProgram(p);
        GL20.glUniform1i(GL20.glGetUniformLocation(p, "small"), 0);
        GL20.glUniform1i(GL20.glGetUniformLocation(p, "before"), 1);
        GlStateManager._glUseProgram(used);
        vao = GlStateManager._glGenVertexArrays();
        return p;
    }

    /** Null: a pack that leaves a depth of full size that does not move. */
    private static Pack pack() {
        var pack = Iris.getCurrentPack();
        if (pack.isEmpty() || !Iris.isPackInUseQuick()) return null;
        var set = pack.get().getShaderPackOptions();
        var bools = set.getOptionSet().getBooleanOptions();
        var strings = set.getOptionSet().getStringOptions();
        if (!bools.containsKey("TAA_UPSCALING") || !bools.containsKey("TAA") || !strings.containsKey("SCALE_FACTOR")) return null;
        var now = set.getOptionValues();
        if (!now.getBooleanValueOrDefault("TAA")) return null;
        float scale = 1;
        if (now.getBooleanValueOrDefault("TAA_UPSCALING")) try { scale = Float.parseFloat(now.getStringValueOrDefault("SCALE_FACTOR")); } catch (NumberFormatException e) { return null; }
        return scale > 0 && scale <= 1 ? new Pack(scale, bools.containsKey("RESPONSIVE_TAA") && now.getBooleanValueOrDefault("RESPONSIVE_TAA")) : null;
    }
}
