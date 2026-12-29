package dev.convergence.shaderfixes;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL43C;
import org.slf4j.LoggerFactory;

/** Copies between two textures. glCopyImageSubData only accepts formats of one class and AMD's driver compares them more strictly than
 *  NVIDIA's, so a mod's copy did nothing there and wrote an error each frame. The first copy between two textures is checked. If the
 *  driver refuses it, that pair of formats is copied through a framebuffer from then on, which every driver accepts. */
public final class GlCopies {
    private static final Map<Long, Boolean> KNOWN = new HashMap<>();
    private static final Set<Long> REFUSED = new HashSet<>();
    private static int fbo;

    private GlCopies() {}

    public static void forget() { if (!KNOWN.isEmpty()) KNOWN.clear(); }

    public static int format(int texture) {
        int before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        int f = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_INTERNAL_FORMAT);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, before);
        return f;
    }

    public static boolean stencil(int format) {
        return format == GL30.GL_DEPTH24_STENCIL8 || format == GL30.GL_DEPTH32F_STENCIL8 || format == GL30.GL_DEPTH_STENCIL;
    }

    private static boolean depth(int format) {
        return stencil(format) || format == GL11.GL_DEPTH_COMPONENT || format >= 0x81A5 && format <= 0x81A7 || format == GL30.GL_DEPTH_COMPONENT32F;
    }

    /** True: the driver's direct copy did it. False: it went through a framebuffer. */
    public static boolean copy(int from, int fromLevel, int fromX, int fromY, int to, int toLevel, int toX, int toY, int w, int h) {
        long pair = (long) from << 32 | to & 0xFFFFFFFFL;
        Boolean direct = KNOWN.get(pair);
        if (direct == null) {
            if (KNOWN.size() > 200) KNOWN.clear();
            int a = format(from), b = format(to);
            long formats = (long) a << 32 | b;
            direct = false;
            // two kinds of depth: NVIDIA takes the copy without an error, but moves the bits as they are and the depths come out wrong
            if (!REFUSED.contains(formats) && (a == b || !depth(a))) {
                for (int i = 0; i < 16 && GL11.glGetError() != GL11.GL_NO_ERROR; i++) {}
                GL43C.glCopyImageSubData(from, GL11.GL_TEXTURE_2D, fromLevel, fromX, fromY, 0, to, GL11.GL_TEXTURE_2D, toLevel, toX, toY, 0, w, h, 1);
                int error = GL11.glGetError();
                direct = error == GL11.GL_NO_ERROR;
                if (!direct) {
                    REFUSED.add(formats);
                    LoggerFactory.getLogger("shaderfixes").info("The graphics driver does not copy format 0x{} to 0x{} directly (error 0x{}), from now on through a framebuffer",
                        Integer.toHexString(a), Integer.toHexString(b), Integer.toHexString(error));
                }
            }
            KNOWN.put(pair, direct);
            if (direct) return true;
        } else if (direct) {
            GL43C.glCopyImageSubData(from, GL11.GL_TEXTURE_2D, fromLevel, fromX, fromY, 0, to, GL11.GL_TEXTURE_2D, toLevel, toX, toY, 0, w, h, 1);
            return true;
        }
        throughFramebuffer(from, fromLevel, fromX, fromY, to, toLevel, toX, toY, w, h);
        return false;
    }

    private static void throughFramebuffer(int from, int fromLevel, int fromX, int fromY, int to, int toLevel, int toX, int toY, int w, int h) {
        int read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING), bound = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D), format = format(from);
        if (fbo == 0) fbo = GL30.glGenFramebuffers();
        int at = !depth(format) ? GL30.GL_COLOR_ATTACHMENT0 : stencil(format) ? GL30.GL_DEPTH_STENCIL_ATTACHMENT : GL30.GL_DEPTH_ATTACHMENT;
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, fbo);
        GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER, at, GL11.GL_TEXTURE_2D, from, fromLevel);
        GL11.glReadBuffer(at == GL30.GL_COLOR_ATTACHMENT0 ? at : GL11.GL_NONE);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, to);
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, toLevel, toX, toY, fromX, fromY, w, h);
        GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER, at, GL11.GL_TEXTURE_2D, 0, 0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, bound);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
    }
}
