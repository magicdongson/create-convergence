package dev.convergence.nexustest;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/** Which draw changes one pixel of the picture, who made it, and how the card was set. */
public final class DrawTrace {
    public static volatile boolean on;
    static final StringBuilder told = new StringBuilder();
    private static String last = "";

    private DrawTrace() {}

    static void start() { told.setLength(0); last = ""; lastUnits = "-"; on = true; }

    private static java.lang.reflect.Field textures, binding;
    private static String lastUnits = "";

    /** What the game believes is bound on a unit. */
    static int believed(int unit) {
        try {
            if (textures == null) { textures = com.mojang.blaze3d.platform.GlStateManager.class.getDeclaredField("TEXTURES"); textures.setAccessible(true); Object one = java.lang.reflect.Array.get(textures.get(null), 0); binding = one.getClass().getDeclaredField("binding"); binding.setAccessible(true); }
            return binding.getInt(java.lang.reflect.Array.get(textures.get(null), unit));
        } catch (ReflectiveOperationException e) { return -1; }
    }

    /** Units where the card holds something else than the game believes. */
    static void units(String where) {
        int active = GL11.glGetInteger(0x84E0); var b = new StringBuilder();
        for (int i = 0; i < 12; i++) { org.lwjgl.opengl.GL13.glActiveTexture(0x84C0 + i); int real = GL11.glGetInteger(0x8069), think = believed(i), sampler = GL11.glGetInteger(0x8919); if (real != think || sampler != 0) b.append(' ').append(i).append(": card ").append(real).append(" game ").append(think).append(" sampler ").append(sampler); }
        org.lwjgl.opengl.GL13.glActiveTexture(active);
        int thought = com.mojang.blaze3d.platform.GlStateManager._getActiveTexture(); if (thought != active) b.append(" ACTIVE card ").append(active - 0x84C0).append(" game ").append(thought - 0x84C0);
        String now = b.toString(); if (now.equals(lastUnits)) return; lastUnits = now;
        told.append("\n   units at ").append(where).append(now.isEmpty() ? " all right" : now); stack();
    }

    static void mend() {
        int active = GL11.glGetInteger(0x84E0);
        for (int i = 0; i < 12; i++) { org.lwjgl.opengl.GL13.glActiveTexture(0x84C0 + i); int t = believed(i); if (t >= 0) GL11.glBindTexture(0xDE1, t); }
        org.lwjgl.opengl.GL13.glActiveTexture(active);
    }

    private static void stack() {
        int n = 0;
        for (var s : Thread.currentThread().getStackTrace()) { String c = s.getClassName(); if (c.startsWith("java.") || c.contains("DrawTrace") || c.contains("blaze3d")) continue; told.append(" < ").append(c.substring(c.lastIndexOf('.') + 1)).append('.').append(s.getMethodName()); if (++n == 6) break; }
    }

    public static void at(boolean before) {
        units(before ? "before a draw" : "after a draw");
        var main = Minecraft.getInstance().getMainRenderTarget();
        int was = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING), pbo = GL11.glGetInteger(0x88ED);
        int[] p = new int[1];
        if (pbo != 0) org.lwjgl.opengl.GL15.glBindBuffer(0x88EB, 0);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GL11.glReadPixels(main.width * 55 / 100, main.height / 7, 1, 1, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, p);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, was);
        if (pbo != 0) org.lwjgl.opengl.GL15.glBindBuffer(0x88EB, pbo);
        String now = (p[0] & 255) + "," + (p[0] >> 8 & 255) + "," + (p[0] >> 16 & 255);
        if (now.equals(last)) return;
        last = now;
        told.append("\n   ").append(before ? "between " : "draw ").append(now).append(" program ").append(GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)).append(" blend ").append(GL11.glIsEnabled(GL11.GL_BLEND))
            .append(" equation ").append(Integer.toHexString(GL11.glGetInteger(0x8009))).append('/').append(Integer.toHexString(GL11.glGetInteger(0x883D)))
            .append(" func ").append(Integer.toHexString(GL11.glGetInteger(0x80C9))).append(' ').append(Integer.toHexString(GL11.glGetInteger(0x80C8))).append(" logic ").append(GL11.glIsEnabled(0xBF2));
        int prog = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM), at = prog == 0 ? -1 : GL20.glGetUniformLocation(prog, "Sampler0");
        if (at >= 0) { int u = GL20.glGetUniformi(prog, at), active = GL11.glGetInteger(0x84E0); org.lwjgl.opengl.GL13.glActiveTexture(0x84C0 + u); int real = GL11.glGetInteger(0x8069); told.append(" Sampler0 on unit ").append(u).append(" card ").append(real).append(" game ").append(believed(u)).append(" wanted ").append(com.mojang.blaze3d.systems.RenderSystem.getShaderTexture(0)).append(" size ").append(GL11.glGetTexLevelParameteri(0xDE1, 0, 0x1000)); org.lwjgl.opengl.GL13.glActiveTexture(active); }
        stack();
    }
}
