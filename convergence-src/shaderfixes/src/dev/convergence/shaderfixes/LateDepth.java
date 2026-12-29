package dev.convergence.shaderfixes;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import net.irisshaders.iris.Iris;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.slf4j.LoggerFactory;

/** Eclipse can draw the world smaller than the screen (TAA_UPSCALING, SCALE_FACTOR) and enlarge the picture at the end. The depth stays
 *  small in the lower left corner, so whatever is drawn after the pack was hidden by a shrunken ghost of the landscape and not by
 *  the real one. This enlarges the depth too, once a frame and only when something late needs it. */
public final class LateDepth {
    private static int fbo = -1, texture = -1, wide, high, kind;
    private static boolean done, enlarged;

    private LateDepth() {}

    static void frameDone() { done = false; }

    /** True: the depth is an enlarged one. */
    public static boolean ready() {
        if (done) return enlarged;
        done = true;
        float scale = scale();
        enlarged = scale < 1 && scale > 0;
        if (!enlarged) return false;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int w = main.width, h = main.height;
        GlStateManager._bindTexture(main.getDepthTextureId());
        int format = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_INTERNAL_FORMAT);
        if (fbo < 0 || w != wide || h != high || format != kind) {
            if (fbo < 0) { fbo = GlStateManager.glGenFramebuffers(); texture = GlStateManager._genTexture(); }
            boolean stencil = format == GL30.GL_DEPTH24_STENCIL8 || format == GL30.GL_DEPTH32F_STENCIL8;
            GlStateManager._bindTexture(texture);
            GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, format, w, h, 0, stencil ? GL30.GL_DEPTH_STENCIL : GL11.GL_DEPTH_COMPONENT,
                format == GL30.GL_DEPTH24_STENCIL8 ? GL30.GL_UNSIGNED_INT_24_8 : format == GL30.GL_DEPTH32F_STENCIL8 ? GL30.GL_FLOAT_32_UNSIGNED_INT_24_8_REV : GL11.GL_FLOAT, null);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
            GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, stencil ? GL30.GL_DEPTH_STENCIL_ATTACHMENT : GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, texture, 0);
            GL11.glDrawBuffer(GL11.GL_NONE);
            GL11.glReadBuffer(GL11.GL_NONE);
            wide = w; high = h; kind = format;
            LoggerFactory.getLogger("shaderfixes").info("The shader pack draws at {} of the size: depth enlarged for what is drawn after it", scale);
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo);
        GlStateManager._glBlitFrameBuffer(0, 0, Math.round(w * scale), Math.round(h * scale), 0, 0, w, h, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(false);
        return true;
    }

    private static float scale() {
        var pack = Iris.getCurrentPack();
        if (pack.isEmpty() || !Iris.isPackInUseQuick()) return 1;
        var set = pack.get().getShaderPackOptions();
        var bools = set.getOptionSet().getBooleanOptions();
        var strings = set.getOptionSet().getStringOptions();
        if (!bools.containsKey("TAA_UPSCALING") || !bools.containsKey("TAA") || !strings.containsKey("SCALE_FACTOR")) return 1;
        var now = set.getOptionValues();
        if (!now.getBooleanValueOrDefault("TAA_UPSCALING") || !now.getBooleanValueOrDefault("TAA")) return 1;
        try { return Float.parseFloat(now.getStringValueOrDefault("SCALE_FACTOR")); } catch (NumberFormatException e) { return 1; }
    }
}
