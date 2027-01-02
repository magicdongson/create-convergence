package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** Brief 6, part 9: AstemirLib (effects of Archie's Dinosaurs) copies the depth of the scene. On AMD cards that was refused, and its effects had no scene to stand in. */
final class B6Depth {
    static volatile int want; static volatile String got = "";

    static void main() throws Exception {
        create(); close();
        log("GL " + client(() -> GL11.glGetString(GL11.GL_RENDERER) + " | " + GL11.glGetString(GL11.GL_VERSION)));
        Looks.cmd("time set 6000"); sleep(3000);
        Class<?> c = Class.forName("com.astemir.astemirlib.re.client.shader.post.PostProcessEngine"); Object e = c.getField("INSTANCE").get(null);
        var active = c.getDeclaredMethod("getActiveSceneFbo"); var cap = c.getDeclaredMethod("ensureCapacity", int.class, int.class); var fmt = c.getDeclaredMethod("resolveWorldDepthFormat", int.class);
        var fbo = c.getDeclaredField("sceneDepthFbo"); var blit = java.util.Arrays.stream(c.getDeclaredMethods()).filter(m -> m.getName().equals("blitDepth")).findFirst().orElseThrow();
        for (var o : new java.lang.reflect.AccessibleObject[]{active, cap, fmt, fbo, blit}) o.setAccessible(true);
        java.util.function.Consumer<RenderLevelStageEvent> on = ev -> {
            if (want <= 0 || ev.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
            try {
                while (GL11.glGetError() != 0) { }
                var main = mc.getMainRenderTarget(); int from = (Integer) active.invoke(e); cap.invoke(e, main.width, main.height); int f = (Integer) fmt.invoke(e, from); Object to = fbo.get(e);
                var set = to.getClass().getMethod("setDepthInternalFormat", int.class); set.invoke(to, f); int e0 = GL11.glGetError();
                int was = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
                blit.invoke(e, from, to, main.width, main.height); int e1 = GL11.glGetError(); // the engine asks for the error itself, once; see its log line
                var t = (com.mojang.blaze3d.pipeline.RenderTarget) to; float[] d = new float[1], s = new float[1];
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, t.frameBufferId); GL11.glReadPixels(main.width / 2, main.height / 8, 1, 1, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, d);
                GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, from); GL11.glReadPixels(main.width / 2, main.height / 8, 1, 1, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, s); GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, was);
                String type = attach(from, GL30.GL_DEPTH_ATTACHMENT), type2 = attach(t.frameBufferId, GL30.GL_DEPTH_ATTACHMENT);
                got = "from " + from + (from == main.frameBufferId ? " (main)" : "") + " stencil " + main.isStencilEnabled() + ", asked format " + Integer.toHexString(f) + ", bits " + type + " to " + type2 + ", errors " + e0 + " " + e1 + ", depth " + s[0] + " copied " + d[0] + (Math.abs(s[0] - d[0]) < .0001 && s[0] < 1 ? " SAME" : " DIFFERENT");
            } catch (ReflectiveOperationException x) { got = x + " " + x.getCause(); }
            want--;
        };
        run(() -> NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, on));
        srv(p -> p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), 0, 50)); sleep(1500);
        copy("as it starts");
        run(() -> mc.getMainRenderTarget().enableStencil()); sleep(500); copy("with stencil"); // as some mods do in the middle of a game
        run(() -> { var w = mc.getWindow(); mc.getMainRenderTarget().resize(w.getWidth(), w.getHeight(), false); }); sleep(500); copy("made anew");
        check("B6Depth ran", true);
    }

    private static void copy(String when) { got = ""; want = 1; for (int i = 0; i < 40 && got.isEmpty(); i++) sleep(100); log("DEPTH " + when + ": " + got); check("the depth of the scene is copied, " + when, got.endsWith("SAME")); }

    private static String attach(int f, int a) {
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, f);
        return GL30.glGetFramebufferAttachmentParameteri(GL30.GL_FRAMEBUFFER, a, GL30.GL_FRAMEBUFFER_ATTACHMENT_DEPTH_SIZE) + "/" + GL30.glGetFramebufferAttachmentParameteri(GL30.GL_FRAMEBUFFER, a, GL30.GL_FRAMEBUFFER_ATTACHMENT_STENCIL_SIZE) + "/" + Integer.toHexString(GL30.glGetFramebufferAttachmentParameteri(GL30.GL_FRAMEBUFFER, a, GL30.GL_FRAMEBUFFER_ATTACHMENT_COMPONENT_TYPE));
    }
}
