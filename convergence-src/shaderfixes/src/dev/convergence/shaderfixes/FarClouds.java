package dev.convergence.shaderfixes;

import com.enzonic.aeronauticswinds.weather.CloudCoverage;
import com.enzonic.aeronauticswinds.client.FarCloudBand;
import com.enzonic.aeronauticswinds.client.IrisCloudCompat;
import com.enzonic.aeronauticswinds.client.WeatherCloudTexture;
import com.enzonic.aeronauticswinds.config.WindsConfig;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import dev.convergence.shaderfixes.mixin.AtmosphericsFarBandAccess;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.slf4j.LoggerFactory;

/**
 * Create: Atmospherics paints its clouds on out to the far land of Distant Horizons, but knows nothing of Voxy. This hands it Voxy's
 * distance and draws the clouds it paints: into a picture of their own, hidden by Voxy's depth and the game's, and laid over the view
 * before the near clouds, or after the shader pack when one is on. Its boxes are mixed with the fog beforehand, as Distant Horizons
 * can only draw solid ones; here they are see-through instead, see {@link #pack}.
 */
public final class FarClouds {
    private static final String VERTEX = """
        #version 330 core
        layout(location = 0) in vec4 box;
        layout(location = 1) in uint paint;
        uniform mat4 far;
        uniform mat4 near;
        uniform vec3 origin;
        uniform float tall;
        out float away;
        out vec3 off;
        flat out vec4 colour;
        const vec3 C[36] = vec3[36](
            vec3(0,1,0), vec3(0,1,1), vec3(1,1,1), vec3(0,1,0), vec3(1,1,1), vec3(1,1,0),
            vec3(0,0,0), vec3(1,0,0), vec3(1,0,1), vec3(0,0,0), vec3(1,0,1), vec3(0,0,1),
            vec3(0,0,0), vec3(0,0,1), vec3(0,1,1), vec3(0,0,0), vec3(0,1,1), vec3(0,1,0),
            vec3(1,0,0), vec3(1,1,0), vec3(1,1,1), vec3(1,0,0), vec3(1,1,1), vec3(1,0,1),
            vec3(0,0,0), vec3(0,1,0), vec3(1,1,0), vec3(0,0,0), vec3(1,1,0), vec3(1,0,0),
            vec3(0,0,1), vec3(1,0,1), vec3(1,1,1), vec3(0,0,1), vec3(1,1,1), vec3(0,1,1));
        const float SHADE[6] = float[6](1.0, 0.7, 0.9, 0.9, 0.8, 0.8);
        void main() {
            vec3 c = C[gl_VertexID];
            vec3 p = origin + vec3(mix(box.x, box.z, c.x), c.y * tall, mix(box.y, box.w, c.z));
            gl_Position = far * vec4(p, 1.0);
            away = (near * vec4(p, 1.0)).w;
            off = p;
            colour = vec4(vec3((paint >> 16) & 255u, (paint >> 8) & 255u, paint & 255u) / 255.0 * SHADE[gl_VertexID / 6], float(paint >> 24) / 127.0);
        }
        """;
    private static final String FRAGMENT = """
        #version 330 core
        uniform sampler2D farDepth;
        uniform sampler2D nearDepth;
        uniform vec2 screen;
        uniform float nearEnd;
        uniform vec2 lens;
        uniform sampler2D lastDepth;
        uniform bool late;
        uniform vec2 begin;
        uniform vec2 end;
        uniform vec3 tint;
        in float away;
        in vec3 off;
        flat in vec4 colour;
        out vec4 result;
        void main() {
            vec2 uv = gl_FragCoord.xy / screen;
            ivec2 size = textureSize(farDepth, 0);
            float land = texelFetch(farDepth, min(ivec2(uv * vec2(size)), size - 1), 0).r;
            if (land > 0.0 && land < 1.0 && land < gl_FragCoord.z) discard;
            // Voxy's land also lies in the game's depth, pressed against its end: only what is nearer counts here
            float thing = texelFetch(nearDepth, ivec2(gl_FragCoord.xy), 0).r;
            if (thing < nearEnd && lens.y / (thing * 2.0 - 1.0 + lens.x) < away) discard;
            float through = 1.0;
            if (late) {
                // what came after that picture of the depth is a near cloud or the hand. How clear a cloud is nobody knows: half
                float last = texelFetch(lastDepth, ivec2(gl_FragCoord.xy), 0).r;
                float hit = lens.y / (last * 2.0 - 1.0 + lens.x);
                if (last < nearEnd && last < thing && hit < away * 0.97) {
                    if (hit < 3.0) discard;
                    vec3 what = off * (hit / away);
                    if (max(abs(what.x), abs(what.z)) < begin.x) through = 0.5;
                }
            }
            float a = colour.a * through;
            float square = max(abs(off.x), abs(off.z));
            if (begin.y > begin.x) a *= clamp((square - begin.x) / (begin.y - begin.x), 0.0, 1.0);
            a *= 1.0 - smoothstep(end.x, end.y, length(off.xz));
            if (a < 0.004) discard;
            result = vec4(colour.rgb * tint, a);
        }
        """;
    /** Some points for each box: what a near cloud of this colour looks like in the finished picture, all of them added up in one pixel. */
    private static final String ASK = """
        #version 330 core
        layout(location = 0) in vec4 box;
        layout(location = 1) in uint paint;
        uniform mat4 near;
        uniform vec3 origin;
        uniform float tall;
        uniform vec2 range;
        uniform vec2 lens;
        uniform vec2 roll;
        uniform sampler2D view;
        uniform sampler2D nearDepth;
        flat out vec4 seen;
        flat out vec4 plain;
        void main() {
            bool above = origin.y + tall * 0.5 < 0.0;
            vec2 at = fract(roll + float(gl_InstanceID * 16 + gl_VertexID) * vec2(0.6180340, 0.7548777));
            vec3 p = origin + vec3(mix(box.x, box.z, at.x), above ? tall : 0.0, mix(box.y, box.w, at.y));
            vec4 c = near * vec4(p, 1.0);
            float square = max(abs(p.x), abs(p.z));
            gl_PointSize = 1.0;
            gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
            if (square < range.x || square > range.y || c.w <= 0.0 || any(greaterThan(abs(c.xy), vec2(c.w * 0.98))) || float(paint >> 24) < 100.0) return;
            vec2 uv = c.xy / c.w * 0.5 + 0.5;
            float hit = lens.y / (texture(nearDepth, uv).r * 2.0 - 1.0 + lens.x);
            if (abs(hit - c.w) > c.w * 0.01) return;
            gl_Position = vec4(0.0, 0.0, 0.0, 1.0);
            seen = vec4(texture(view, uv).rgb, 1.0);
            plain = vec4(vec3((paint >> 16) & 255u, (paint >> 8) & 255u, paint & 255u) / 255.0 * (above ? 1.0 : 0.7), 1.0);
        }
        """;
    private static final String ADD = """
        #version 330 core
        flat in vec4 seen;
        flat in vec4 plain;
        layout(location = 0) out vec4 a;
        layout(location = 1) out vec4 b;
        void main() { a = seen; b = plain; }
        """;
    private static final String SHEET = """
        #version 330 core
        void main() { gl_Position = vec4(vec2(gl_VertexID == 1 ? 3.0 : -1.0, gl_VertexID == 2 ? 3.0 : -1.0), 0.0, 1.0); }
        """;
    private static final String LAY = """
        #version 330 core
        uniform sampler2D clouds;
        out vec4 result;
        void main() { result = texelFetch(clouds, ivec2(gl_FragCoord.xy), 0); if (result.a == 0.0) discard; }
        """;

    /** Complementary lets the near clouds go between these distances, counted to the side, not across. */
    private static final float PACK_FADE = 250, PACK_GONE = 375, ASK_FROM = 120;
    private static final double REACH = 4096;

    private static int depth;
    private static long seen;
    private static final Matrix4f far = new Matrix4f(), near = new Matrix4f();
    private static float nearEnd, lensX, lensY;
    private static Vec3 eye = Vec3.ZERO;
    private static float distance;

    private static boolean broken, told;
    private static int program, lay, array, empty, buffer, sampler, count;
    private static FarCloudBand.Boxes sent;
    private static RenderTarget picture;

    private FarClouds() {}

    /** Voxy has drawn its land. */
    public static void land(int depthTexture, Matrix4f farView, Matrix4f projection, Matrix4f view, double x, double y, double z, float blocks) {
        depth = depthTexture; far.set(farView); projection.mul(view, near); eye = new Vec3(x, y, z); distance = blocks; seen = System.nanoTime();
        float end = Minecraft.getInstance().gameRenderer.getDepthFar() * .95F;
        lensX = projection.m22(); lensY = projection.m32();
        nearEnd = Math.min(.9999999F, (-projection.m22() + projection.m32() / end) * .5F + .5F);
    }

    private static boolean live() { return !broken && seen != 0 && System.nanoTime() - seen < 1_000_000_000L; }

    /** How far Atmospherics is to paint; under 0: not ours to say. */
    public static double reach() {
        if (!live()) return -1;
        // a pack that draws clouds of its own switches the game's off
        if (!WindsConfig.CLIENT.farCloudBand.get() || !WeatherCloudTexture.active() || Minecraft.getInstance().options.getCloudsType() == CloudStatus.OFF) return 0;
        double reach = Math.min(REACH, distance);
        return reach > 640 ? reach : 0;
    }
    /** Nearer than this the band leaves the clouds to the game. */
    public static double clip(double clip) { return live() && IrisCloudCompat.isShaderPackInUse() ? ASK_FROM : clip; }

    /** One colour of the band, not yet mixed with the fog: how solid it is goes into the free upper bits. -1: not ours. */
    public static int pack(int abgr, Vec3 light, double solid) {
        if (!live()) return -1;
        int a = Math.clamp((int) Math.round(solid / .8 * 127 / 4) * 4, 0, 127);  // .8 at most, where the near clouds are solid
        if (IrisCloudCompat.isShaderPackInUse()) light = PLAIN;  // the pack's light, see ask()
        return a << 24 | step((abgr & 255) * light.x) << 16 | step((abgr >> 8 & 255) * light.y) << 8 | step((abgr >> 16 & 255) * light.z);
    }
    private static final Vec3 PLAIN = new Vec3(1, 1, 1);
    private static int step(double c) { return Math.clamp((int) Math.round(c / 4) * 4, 0, 255); }

    static void tick(ClientTickEvent.Post event) {
        if (live()) AtmosphericsFarBandAccess.shaderfixes$tick(Minecraft.getInstance());
    }

    static void onStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES && live() && IrisCloudCompat.isShaderPackInUse() && !IrisCloudCompat.isRenderingShadowPass()) solid();
        boolean late = event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL;
        if (!late && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || !live()) return;
        boolean pack = IrisCloudCompat.isShaderPackInUse();
        if (pack != late || IrisCloudCompat.isRenderingShadowPass()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || event.getCamera().getFluidInCamera() != FogType.NONE) return;
        // the land is of this frame, or it is another view: a mirror, a map
        if (eye.distanceToSqr(event.getCamera().getPosition()) > 1) return;
        FarCloudBand.Boxes boxes = AtmosphericsFarBandAccess.shaderfixes$boxes();
        if (boxes == null || boxes.count() == 0) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        try {
            if (pack) LateDepth.ready();
            draw(mc, boxes, CloudCoverage.getRenderDriftX(mc.level, partial), CloudCoverage.getRenderDriftZ(mc.level, partial), pack);
        } catch (RuntimeException e) {
            broken = true; LoggerFactory.getLogger("shaderfixes").error("Clouds over Voxy's land are left out", e);
        }
    }

    private static int solid, solidWide, solidHigh, solidKind;
    private static boolean kept;
    /** The depth right before the near clouds are drawn: under a pack they stand in it like stone, however clear they are. */
    private static void solid() {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (solid == 0) { solid = GL11.glGenTextures(); }
        int bound = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, main.getDepthTextureId());
        int format = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_INTERNAL_FORMAT);
        if (solidWide != main.width || solidHigh != main.height || solidKind != format) {
            solidWide = main.width; solidHigh = main.height; solidKind = format;
            boolean stencil = format == GL30.GL_DEPTH24_STENCIL8 || format == GL30.GL_DEPTH32F_STENCIL8;
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, solid);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, format, solidWide, solidHigh, 0, stencil ? GL30.GL_DEPTH_STENCIL : GL11.GL_DEPTH_COMPONENT,
                format == GL30.GL_DEPTH24_STENCIL8 ? GL30.GL_UNSIGNED_INT_24_8 : format == GL30.GL_DEPTH32F_STENCIL8 ? GL30.GL_FLOAT_32_UNSIGNED_INT_24_8_REV : GL11.GL_FLOAT, (java.nio.ByteBuffer) null);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST); GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, bound);
        org.lwjgl.opengl.GL43.glCopyImageSubData(main.getDepthTextureId(), GL11.GL_TEXTURE_2D, 0, 0, 0, 0, solid, GL11.GL_TEXTURE_2D, 0, 0, 0, 0, solidWide, solidHigh, 1); // Voxy wants a newer card than this does
        kept = true;
    }

    /** What it switches it puts back, without the game's own notes: after Iris and Voxy these are not always right. */
    private static void draw(Minecraft mc, FarCloudBand.Boxes boxes, double driftX, double driftZ, boolean pack) {
        RenderTarget main = mc.getMainRenderTarget();
        int unit = GlStateManager._getActiveTexture();
        RenderSystem.activeTexture(GL20.GL_TEXTURE2);
        int bound2 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), sampler2 = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
        RenderSystem.activeTexture(GL20.GL_TEXTURE1);
        int bound1 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), sampler1 = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
        RenderSystem.activeTexture(GL20.GL_TEXTURE0);
        int bound0 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), sampler0 = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
        int used = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM), vao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING), func = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        int frame = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING), read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING), held = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        int[] view = new int[4]; GL11.glGetIntegerv(GL11.GL_VIEWPORT, view);
        boolean test = GL11.glIsEnabled(GL11.GL_DEPTH_TEST), mask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK), cull = GL11.glIsEnabled(GL11.GL_CULL_FACE), blend = GL11.glIsEnabled(GL11.GL_BLEND), scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        int[] mix = {GL11.glGetInteger(GL20.GL_BLEND_SRC_RGB), GL11.glGetInteger(GL20.GL_BLEND_DST_RGB), GL11.glGetInteger(GL20.GL_BLEND_SRC_ALPHA), GL11.glGetInteger(GL20.GL_BLEND_DST_ALPHA)};
        try {
            if (program == 0) make();
            if (picture == null) picture = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
            else if (picture.width != main.width || picture.height != main.height) picture.resize(main.width, main.height, Minecraft.ON_OSX);
            if (scissor) GL11.glDisable(GL11.GL_SCISSOR_TEST);
            GL11.glDepthMask(true); GL11.glColorMask(true, true, true, true);
            picture.setClearColor(0, 0, 0, 0); picture.clear(Minecraft.ON_OSX); picture.bindWrite(true);
            GL11.glEnable(GL11.GL_DEPTH_TEST); GL11.glDepthFunc(GL11.GL_LESS); GL11.glDisable(GL11.GL_BLEND); GL11.glDisable(GL11.GL_CULL_FACE);
            GlStateManager._bindTexture(depth); GL33.glBindSampler(0, sampler);
            RenderSystem.activeTexture(GL20.GL_TEXTURE1); GlStateManager._bindTexture(main.getDepthTextureId()); GL33.glBindSampler(1, sampler);
            GlStateManager._glBindVertexArray(array);
            if (boxes != sent) send(boxes);
            if (pack) { ask(main, boxes, driftX, driftZ); picture.bindWrite(true); GL11.glEnable(GL11.GL_DEPTH_TEST); GL11.glDisable(GL11.GL_BLEND); }
            if (pack) {
                GL33.glActiveTexture(GL20.GL_TEXTURE1); GL11.glBindTexture(GL11.GL_TEXTURE_2D, kept ? solid : main.getDepthTextureId());
                GL33.glActiveTexture(GL20.GL_TEXTURE2); GL11.glBindTexture(GL11.GL_TEXTURE_2D, main.getDepthTextureId()); GL33.glBindSampler(2, sampler);
                kept = false;
            }
            GlStateManager._glUseProgram(program);
            float[] m = new float[16];
            GL20.glUniformMatrix4fv(at("far"), false, far.get(m)); GL20.glUniformMatrix4fv(at("near"), false, near.get(m));
            GL20.glUniform3f(at("origin"), (float) (boxes.originX() + driftX - eye.x), (float) (boxes.bottom() + .33 - eye.y), (float) (boxes.originZ() + driftZ - eye.z));
            GL20.glUniform1f(at("tall"), boxes.top() - boxes.bottom());
            GL20.glUniform1i(at("late"), pack ? 1 : 0);
            GL20.glUniform2f(at("screen"), main.width, main.height); GL20.glUniform1f(at("nearEnd"), nearEnd);
            GL20.glUniform2f(at("lens"), lensX, lensY);
            GL20.glUniform2f(at("begin"), pack ? PACK_FADE : 0, pack ? PACK_GONE - 45 : 0);
            float reach = (float) Math.min(REACH, distance); GL20.glUniform2f(at("end"), reach * .8F, reach);
            float since = pack ? sky() / (known ? lit : 1) : 1;
            GL20.glUniform3f(at("tint"), pack ? tint[0] * since : 1, pack ? tint[1] * since : 1, pack ? tint[2] * since : 1);
            GL31.glDrawArraysInstanced(GL11.GL_TRIANGLES, 0, 36, count);

            if (pack) {
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, bound2); GL33.glBindSampler(2, sampler2);
                GL33.glActiveTexture(GL20.GL_TEXTURE1); GL11.glBindTexture(GL11.GL_TEXTURE_2D, main.getDepthTextureId());
            }
            main.bindWrite(true);
            GL11.glDisable(GL11.GL_DEPTH_TEST); GL11.glDepthMask(false); GL11.glEnable(GL11.GL_BLEND);
            GL33.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ZERO, GL11.GL_ONE);
            RenderSystem.activeTexture(GL20.GL_TEXTURE0); GlStateManager._bindTexture(picture.getColorTextureId());
            GlStateManager._glBindVertexArray(empty); GlStateManager._glUseProgram(lay);
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
            if (!told) { told = true; LoggerFactory.getLogger("shaderfixes").info("Create: Atmospherics' clouds reach {} blocks over Voxy's land, {} pieces{}", Math.round(reach), count, pack ? ", after the shader pack" : ""); }
        } finally {
            GlStateManager._glBindVertexArray(vao); GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, held); BufferUploader.invalidate(); GlStateManager._glUseProgram(used);
            RenderSystem.activeTexture(GL20.GL_TEXTURE1); GL33.glBindSampler(1, sampler1); GlStateManager._bindTexture(bound1);
            RenderSystem.activeTexture(GL20.GL_TEXTURE0); GL33.glBindSampler(0, sampler0); GlStateManager._bindTexture(bound0);
            RenderSystem.activeTexture(unit);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, frame); GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
            GlStateManager._viewport(view[0], view[1], view[2], view[3]);
            if (scissor) GL11.glEnable(GL11.GL_SCISSOR_TEST);
            if (cull) GL11.glEnable(GL11.GL_CULL_FACE);
            GL33.glBlendFuncSeparate(mix[0], mix[1], mix[2], mix[3]); if (blend) GL11.glEnable(GL11.GL_BLEND); else GL11.glDisable(GL11.GL_BLEND);
            GL11.glDepthFunc(func); GL11.glDepthMask(mask);
            if (test) GL11.glEnable(GL11.GL_DEPTH_TEST); else GL11.glDisable(GL11.GL_DEPTH_TEST);
        }
    }

    private static final float[] tint = {1, 1, 1};
    private static int ask, sum, sumA, sumB, back, turn;
    private static boolean asked, known;
    private static float samples, lit = 1;
    /** How bright the game itself draws clouds now: for the time after the last answer, when no near cloud was in view. */
    private static float sky() { var l = Minecraft.getInstance().level; return l == null ? 1 : Math.max(.05F, (float) l.getCloudColor(1).y); }
    /** A pack lights the near clouds its own way, and colours the whole picture afterwards. What came out of it for the clouds just before the
     *  far ones begin is the light for those. The answer is fetched some frames later, when the card has it ready; without one the last stays. */
    private static void ask(RenderTarget main, FarCloudBand.Boxes boxes, double driftX, double driftZ) {
        if (turn++ % 4 != 0) return;
        if (ask == 0) {
            ask = program(ASK, ADD); sumA = GL11.glGenTextures(); sumB = GL11.glGenTextures(); sum = GL30.glGenFramebuffers(); back = GL15.glGenBuffers();
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, sum);
            for (int i = 0; i < 2; i++) {
                GlStateManager._bindTexture(i == 0 ? sumA : sumB); GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA32F, 1, 1, 0, GL11.GL_RGBA, GL11.GL_FLOAT, (java.nio.ByteBuffer) null);
                GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0 + i, GL11.GL_TEXTURE_2D, i == 0 ? sumA : sumB, 0);
            }
            GL20.glDrawBuffers(new int[] {GL30.GL_COLOR_ATTACHMENT0, GL30.GL_COLOR_ATTACHMENT0 + 1});
            GL15.glBindBuffer(org.lwjgl.opengl.GL21.GL_PIXEL_PACK_BUFFER, back); GL15.glBufferData(org.lwjgl.opengl.GL21.GL_PIXEL_PACK_BUFFER, 32, GL15.GL_STREAM_READ);
            GlStateManager._glUseProgram(ask); GL20.glUniform1i(GL20.glGetUniformLocation(ask, "view"), 0); GL20.glUniform1i(GL20.glGetUniformLocation(ask, "nearDepth"), 1);
        }
        GL15.glBindBuffer(org.lwjgl.opengl.GL21.GL_PIXEL_PACK_BUFFER, back);
        if (asked) {
            float[] got = new float[8]; GL15.glGetBufferSubData(org.lwjgl.opengl.GL21.GL_PIXEL_PACK_BUFFER, 0, got);
            samples = got[3];
            if (got[3] >= 12) {
                float far = 0; float[] now = new float[3];
                for (int i = 0; i < 3; i++) { now[i] = Math.clamp(got[i] / Math.max(got[4 + i], .001F), 0, 2); far = Math.max(far, Math.abs(now[i] - tint[i])); }
                for (int i = 0; i < 3; i++) tint[i] += (now[i] - tint[i]) * (known && far < .3F ? .1F : 1);
                known = true; lit = sky();
            }
        }
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, sum); GlStateManager._viewport(0, 0, 1, 1);
        GL11.glClearColor(0, 0, 0, 0); GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST); GL11.glEnable(GL11.GL_BLEND); GL33.glBlendFuncSeparate(GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE);
        RenderSystem.activeTexture(GL20.GL_TEXTURE0); GlStateManager._bindTexture(main.getColorTextureId());
        GlStateManager._glUseProgram(ask);
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(ask, "near"), false, near.get(new float[16]));
        GL20.glUniform3f(GL20.glGetUniformLocation(ask, "origin"), (float) (boxes.originX() + driftX - eye.x), (float) (boxes.bottom() + .33 - eye.y), (float) (boxes.originZ() + driftZ - eye.z));
        GL20.glUniform1f(GL20.glGetUniformLocation(ask, "tall"), boxes.top() - boxes.bottom());
        GL20.glUniform2f(GL20.glGetUniformLocation(ask, "range"), ASK_FROM, PACK_FADE); GL20.glUniform2f(GL20.glGetUniformLocation(ask, "lens"), lensX, lensY);
        GL20.glUniform2f(GL20.glGetUniformLocation(ask, "roll"), (float) Math.random(), (float) Math.random());
        GL31.glDrawArraysInstanced(GL11.GL_POINTS, 0, 16, count);
        for (int i = 0; i < 2; i++) { GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0 + i); GL11.glReadPixels(0, 0, 1, 1, GL11.GL_RGBA, GL11.GL_FLOAT, 16L * i); }
        GL15.glBindBuffer(org.lwjgl.opengl.GL21.GL_PIXEL_PACK_BUFFER, 0); asked = true;
        GlStateManager._bindTexture(depth); RenderSystem.activeTexture(GL20.GL_TEXTURE1);
    }
    /** For the tests. */
    public static String light() { return known ? "%.2f %.2f %.2f of %.0f".formatted(tint[0], tint[1], tint[2], samples) : "not known"; }

    private static int at(String uniform) { return GL20.glGetUniformLocation(program, uniform); }

    private static void send(FarCloudBand.Boxes boxes) {
        sent = boxes; count = boxes.count();
        var b = BufferUtils.createByteBuffer(count * 20);
        for (int i = 0; i < count; i++) { for (int k = 0; k < 4; k++) b.putFloat(boxes.corners()[i * 4 + k]); b.putInt(boxes.rgb()[i]); }
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, buffer);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, b.flip(), GL15.GL_STREAM_DRAW);
    }

    private static void make() {
        int p = program(VERTEX, FRAGMENT); lay = program(SHEET, LAY);
        sampler = GL33.glGenSamplers();
        for (int k : new int[] {GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_TEXTURE_MAG_FILTER}) GL33.glSamplerParameteri(sampler, k, GL11.GL_NEAREST);
        buffer = GL15.glGenBuffers(); empty = GL30.glGenVertexArrays(); array = GL30.glGenVertexArrays();
        GlStateManager._glBindVertexArray(array); GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, buffer);
        GL20.glEnableVertexAttribArray(0); GL20.glVertexAttribPointer(0, 4, GL11.GL_FLOAT, false, 20, 0); GL33.glVertexAttribDivisor(0, 1);
        GL20.glEnableVertexAttribArray(1); GL30.glVertexAttribIPointer(1, 1, GL11.GL_UNSIGNED_INT, 20, 16); GL33.glVertexAttribDivisor(1, 1);
        GlStateManager._glUseProgram(p); GL20.glUniform1i(GL20.glGetUniformLocation(p, "farDepth"), 0); GL20.glUniform1i(GL20.glGetUniformLocation(p, "nearDepth"), 1); GL20.glUniform1i(GL20.glGetUniformLocation(p, "lastDepth"), 2);
        GlStateManager._glUseProgram(lay); GL20.glUniform1i(GL20.glGetUniformLocation(lay, "clouds"), 0);
        program = p;
    }
    private static int program(String vertex, String fragment) {
        int p = GL20.glCreateProgram(); int[] s = {part(GL20.GL_VERTEX_SHADER, vertex), part(GL20.GL_FRAGMENT_SHADER, fragment)};
        for (int i : s) GL20.glAttachShader(p, i);
        GL20.glLinkProgram(p);
        for (int i : s) GL20.glDeleteShader(i);
        if (GL20.glGetProgrami(p, GL20.GL_LINK_STATUS) == 0) throw new IllegalStateException(GL20.glGetProgramInfoLog(p));
        return p;
    }
    private static int part(int kind, String source) {
        int s = GL20.glCreateShader(kind); GL20.glShaderSource(s, source); GL20.glCompileShader(s);
        if (GL20.glGetShaderi(s, GL20.GL_COMPILE_STATUS) == 0) throw new IllegalStateException(GL20.glGetShaderInfoLog(s));
        return s;
    }
}
