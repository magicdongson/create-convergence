package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;

/** Brief 6, part 6: clouds from above, from a little over them to high over them, in several weathers and at several times. Logs how much of the lower half of the picture is nearly black. Start it once for every shader pack. */
final class B6Clouds {
    static void main() {
        Vista.world(); String part = System.getProperty("nexustest.part", "");
        double x = 1200.5, z = 1200.5;
        int deck = (int) Math.round(client(() -> { try { return (Double) Class.forName("com.enzonic.aeronauticswinds.client.WeatherCloudRenderer").getMethod("deck").invoke(null); } catch (ReflectiveOperationException e) { return 192.0; } })); log("deck " + deck);
        Looks.cmd("fill 1195 " + (deck + 6) + " 1206 1205 " + (deck + 6) + " 1216 jungle_leaves[persistent=true]"); // something of the world in the picture, for the exposure
        for (String w : part.isEmpty() ? List.of("fog", "clear", "cloudy", "mist", "overcast", "thunderstorm") : List.of(part.split(","))) {
            Looks.cmd("atmospherics weather set " + w + " 1 1200 world"); sleep(9000);
            for (int t : w.equals("cloudy") || w.equals("fog") ? new int[]{1000, 6000, 12500, 18000} : new int[]{6000}) {
                Looks.cmd("time set " + t); sleep(1500);
                for (int up : new int[]{11, 20, 48}) {
                    int y = deck + up; Vista.at(x, y, z, 0, up == 48 ? 40 : 22); sleep(1800);
                    String n = "b6_clouds_" + w + "_" + t + "_" + up; shot(n); int[] p = client(B5Sky::small); int dark = 0, sum = 0;
                    for (int i = p.length / 2; i < p.length; i++) { int l = (p[i] >> 16) + (p[i] >> 8 & 255) + (p[i] & 255); sum += l; if (l < 36) dark++; }
                    inside(n); stages(n); deck(n); if (System.getProperty("nexustest.part", "").contains("why")) { mesh(n); tries(n); } check(n + ": the clouds are not black from above: " + dark * 2000 / p.length + " of 1000", t == 18000 || dark * 2000 / p.length < 20);
                    log("ABOVE " + n + " black " + dark * 2000 / p.length + " of 1000, light " + sum * 2 / p.length / 3);
                }
            }
        }
        check("B6Clouds ran", true);
    }

    /** The clouds' own numbers: what colours they are made with. */
    static void inside(String n) {
        log("INSIDE " + n + client(() -> { var out = new StringBuilder(); try {
            Class<?> c = Class.forName("com.enzonic.aeronauticswinds.client.LayeredCloudRenderer"); var mc = net.minecraft.client.Minecraft.getInstance(); var l = mc.level;
            out.append(" daylight ").append(l.getCloudColor(1)).append(" sky ").append(l.getSkyColor(mc.gameRenderer.getMainCamera().getPosition(), 1)).append(" rain ").append(l.getRainLevel(1)).append(" thunder ").append(l.getThunderLevel(1)).append(" fogcolour ").append(java.util.Arrays.toString(com.mojang.blaze3d.systems.RenderSystem.getShaderFogColor())).append(" graphics ").append(mc.options.graphicsMode().get());
            for (String k : List.of("SCUD", "STRATUS", "STRATOCUMULUS", "CUMULUS", "FAR_STORM", "ALTO", "ANVIL", "CIRROCUMULUS", "CIRRUS", "CIRRUS_HIGH")) {
                Object slot = get(c, null, k), layer = get(slot.getClass(), slot, "shown"), mesh = get(slot.getClass(), slot, "mesh"); int count = (Integer) get(layer.getClass(), layer, "solidCount"); if (count == 0) continue;
                out.append(" | ").append(k).append(' ').append(count); int i = ((int[]) get(layer.getClass(), layer, "solid"))[count / 2];
                for (String f : List.of("base", "top", "alpha", "r", "g", "b", "dark", "stormy")) out.append(' ').append(f).append('=').append(((float[]) get(layer.getClass(), layer, f))[i]);
                out.append(" mesh fog ").append(get(mesh.getClass(), mesh, "fogR")).append(' ').append(get(mesh.getClass(), mesh, "fogG")).append(" empty ").append(get(mesh.getClass(), mesh, "empty"));
            }
        } catch (ReflectiveOperationException e) { out.append(e); } return out.toString(); }));
    }

    private static Object get(Class<?> c, Object o, String f) throws ReflectiveOperationException { var x = c.getDeclaredField(f); x.setAccessible(true); return x.get(o); }

    private static volatile int frame; private static StringBuilder seen;

    /** What one place in the lower middle of the picture looks like after each step of a frame. */
    static void stages(String n) {
        run(() -> { if (seen == null) net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderLevelStageEvent.class, e -> { if (frame > 0) { pixel(e.getStage().toString()); if (e.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) frame--; } }); seen = new StringBuilder(); frame = 1; });
        sleep(1000); log("STAGES " + n + seen);
        log("TINT " + n + client(() -> { var out = new StringBuilder(); try {
            Class<?> c = Class.forName("com.enzonic.aeronauticswinds.client.SeasonalAtmosphere"); float[] t = {1, 1, 1}; var m = c.getDeclaredMethod("clouds", float[].class); m.setAccessible(true); m.invoke(null, (Object) t); out.append(" season ").append(java.util.Arrays.toString(t));
            Class<?> l = Class.forName("com.enzonic.aeronauticswinds.client.LayeredCloudRenderer"); out.append(" haze ").append(get(l, null, "hazeR")).append(' ').append(get(l, null, "haze"));
            var sh = net.minecraft.client.renderer.GameRenderer.getRendertypeCloudsShader(); org.lwjgl.opengl.GL20.glUseProgram(sh.getId());
            int cnt = org.lwjgl.opengl.GL20.glGetProgrami(sh.getId(), org.lwjgl.opengl.GL20.GL_ACTIVE_UNIFORMS);
            for (int i = 0; i < cnt; i++) { var size = org.lwjgl.BufferUtils.createIntBuffer(1); var type = org.lwjgl.BufferUtils.createIntBuffer(1); String u = org.lwjgl.opengl.GL20.glGetActiveUniform(sh.getId(), i, size, type); float[] v = new float[16]; if (type.get(0) == 0x1406 || type.get(0) == 0x8B52) { org.lwjgl.opengl.GL20.glGetUniformfv(sh.getId(), org.lwjgl.opengl.GL20.glGetUniformLocation(sh.getId(), u), v); out.append(' ').append(u).append('=').append(v[0]).append(',').append(v[1]).append(',').append(v[2]).append(',').append(v[3]); } else out.append(' ').append(u); }
            org.lwjgl.opengl.GL20.glUseProgram(0);
        } catch (ReflectiveOperationException e) { out.append(e); } return out.toString(); }));
    }

    private static void pixel(String at) {
        var main = net.minecraft.client.Minecraft.getInstance().getMainRenderTarget(); int was = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER_BINDING); var b = org.lwjgl.BufferUtils.createByteBuffer(4); float[] d = new float[1];
        org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER, main.frameBufferId); int x = main.width * 55 / 100, y = main.height / 7;
        org.lwjgl.opengl.GL11.glReadPixels(x, y, 1, 1, org.lwjgl.opengl.GL11.GL_RGBA, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, b); org.lwjgl.opengl.GL11.glReadPixels(x, y, 1, 1, org.lwjgl.opengl.GL11.GL_DEPTH_COMPONENT, org.lwjgl.opengl.GL11.GL_FLOAT, d);
        org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER, was);
        seen.append(" | ").append(at.replace("minecraft:", "")).append(' ').append(b.get(0) & 255).append(',').append(b.get(1) & 255).append(',').append(b.get(2) & 255).append(" d").append(d[0]);
    }

    /** What really lies in the card's memory: the colours of the clouds' corners, and the picture on them. */
    static void mesh(String n) {
        log("MESH " + n + client(() -> { var out = new StringBuilder(); try {
            Class<?> c = Class.forName("com.enzonic.aeronauticswinds.client.LayeredCloudRenderer");
            for (String k : List.of("STRATUS", "ALTO", "CIRRUS")) {
                Object slot = get(c, null, k), mesh = get(slot.getClass(), slot, "mesh"), layer = get(mesh.getClass(), mesh, "layer"); var gpu = (com.mojang.blaze3d.vertex.VertexBuffer) get(mesh.getClass(), mesh, "gpu"); if (gpu == null || layer == null) continue;
                int count = (Integer) get(layer.getClass(), layer, "solidCount"); int[] solid = (int[]) get(layer.getClass(), layer, "solid"); float lo = 9, hi = -9; int bad = 0; float[] r = (float[]) get(layer.getClass(), layer, "r");
                for (int i = 0; i < count; i++) { float v = r[solid[i]]; if (Float.isNaN(v)) bad++; lo = Math.min(lo, v); hi = Math.max(hi, v); }
                out.append(" | ").append(k).append(" cells ").append(count).append(" r ").append(lo).append("..").append(hi).append(" nan ").append(bad);
                gpu.bind(); int vbo = org.lwjgl.opengl.GL20.glGetVertexAttribi(0, 0x889F), size = 0; int was = org.lwjgl.opengl.GL11.glGetInteger(0x8894);
                org.lwjgl.opengl.GL15.glBindBuffer(0x8892, vbo); size = org.lwjgl.opengl.GL15.glGetBufferParameteri(0x8892, 0x8764); int stride = org.lwjgl.opengl.GL20.glGetVertexAttribi(0, 0x8624);
                var b = org.lwjgl.BufferUtils.createByteBuffer(Math.min(size, 4 << 20)); org.lwjgl.opengl.GL15.glGetBufferSubData(0x8892, 0, b); org.lwjgl.opengl.GL15.glBindBuffer(0x8892, was); com.mojang.blaze3d.vertex.VertexBuffer.unbind();
                int all = 0, black = 0; for (int i = 0; i + stride <= b.capacity(); i += stride) { all++; if ((b.get(i + 20) & 255) < 20) black++; }
                out.append(" vbo ").append(size).append(" stride ").append(stride).append(" corners ").append(all).append(" black ").append(black); for (int i = 0; i < 3; i++) out.append(' ').append(Integer.toHexString(b.getInt(i * stride + 20)));
            }
            var t = mc.getTextureManager().getTexture(net.minecraft.resources.ResourceLocation.parse("aeronauticswinds:textures/environment/cloud_layer.png")); org.lwjgl.opengl.GL11.glBindTexture(0xDE1, t.getId());
            int w = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(0xDE1, 0, 0x1000), h = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(0xDE1, 0, 0x1001); var px = org.lwjgl.BufferUtils.createByteBuffer(Math.max(4, w * h * 4)); org.lwjgl.opengl.GL11.glGetTexImage(0xDE1, 0, 0x1908, 0x1401, px);
            out.append(" | picture ").append(w).append('x').append(h).append(' ').append(Integer.toHexString(px.getInt(0))).append(' ').append(Integer.toHexString(px.getInt(px.capacity() - 4)));
            org.lwjgl.opengl.GL11.glBindTexture(0xDE1, 0); com.mojang.blaze3d.platform.GlStateManager._bindTexture(0);
        } catch (ReflectiveOperationException e) { out.append(e); } return out.toString(); }));
    }

    private static volatile int mode; private static boolean hooked; private static volatile String units = "";

    /** Which leftover of another mod spoils the clouds: the same picture with one thing put right each time. */
    static void tries(String n) {
        run(() -> { if (!hooked) { hooked = true; net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderLevelStageEvent.class, e -> {
            if (mode == 9) { if (!DrawTrace.on) { if (e.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_SKY) DrawTrace.start(); } if (DrawTrace.on) { DrawTrace.units(e.getStage().toString()); if (e.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_WEATHER) { DrawTrace.on = false; mode = 0; } } return; }
            if (mode == 2 && e.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES) DrawTrace.mend();
            if (mode == 0 || e.getStage() != net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
            int unit = org.lwjgl.opengl.GL11.glGetInteger(0x84E0); var b = new StringBuilder();
            for (int i = 0; i < 12; i++) { org.lwjgl.opengl.GL13.glActiveTexture(0x84C0 + i); int smp = org.lwjgl.opengl.GL11.glGetInteger(0x8919); b.append(' ').append(smp); if (smp != 0 && i == 0) b.append("(min ").append(Integer.toHexString(org.lwjgl.opengl.GL33.glGetSamplerParameteri(smp, 0x2801))).append(" compare ").append(Integer.toHexString(org.lwjgl.opengl.GL33.glGetSamplerParameteri(smp, 0x884C))).append(')');  }
            org.lwjgl.opengl.GL13.glActiveTexture(unit);
            var t = mc.getTextureManager().getTexture(net.minecraft.resources.ResourceLocation.parse("aeronauticswinds:textures/environment/cloud_layer.png")); int was = org.lwjgl.opengl.GL11.glGetInteger(0x8069);
            org.lwjgl.opengl.GL11.glBindTexture(0xDE1, t.getId()); b.append(" picture min ").append(Integer.toHexString(org.lwjgl.opengl.GL11.glGetTexParameteri(0xDE1, 0x2801))).append(" levels ").append(org.lwjgl.opengl.GL11.glGetTexParameteri(0xDE1, 0x813D)).append(" compare ").append(Integer.toHexString(org.lwjgl.opengl.GL11.glGetTexParameteri(0xDE1, 0x884C)));
            if (mode == 3) { org.lwjgl.opengl.GL11.glTexParameteri(0xDE1, 0x2801, 0x2600); org.lwjgl.opengl.GL11.glTexParameteri(0xDE1, 0x813D, 0); }
            org.lwjgl.opengl.GL11.glBindTexture(0xDE1, was);
            b.append(" active ").append(unit - 0x84C0).append(" program ").append(org.lwjgl.opengl.GL11.glGetInteger(0x8B8D)).append(" blend ").append(org.lwjgl.opengl.GL11.glIsEnabled(0xBE2)).append(' ').append(Integer.toHexString(org.lwjgl.opengl.GL11.glGetInteger(0x80C9))).append(' ').append(Integer.toHexString(org.lwjgl.opengl.GL11.glGetInteger(0x80C8))).append(" attribute arrays");
            for (int i = 0; i < 6; i++) b.append(' ').append(org.lwjgl.opengl.GL20.glGetVertexAttribi(i, 0x8622)); units = b.toString();
            if (mode == 4) { org.lwjgl.opengl.GL14.glBlendFuncSeparate(0x302, 0x303, 1, 0x303); com.mojang.blaze3d.systems.RenderSystem.blendFuncSeparate(1, 0, 1, 0); com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc(); }
        }); } });
        mode = 9; sleep(1200); log("DRAWS " + n + DrawTrace.told);
        var clouds = mc.options.cloudStatus(); var old = clouds.get(); var out = new StringBuilder();
        for (int m = 1; m < 6; m++) { int k = m; if (m == 5) run(() -> clouds.set(net.minecraft.client.CloudStatus.OFF)); mode = k; sleep(1500); int[] p = client(B5Sky::small); int dark = 0; for (int i = p.length / 2; i < p.length; i++) if ((p[i] >> 16 & 255) + (p[i] >> 8 & 255) + (p[i] & 255) < 36) dark++; out.append(" | ").append(m).append(" black ").append(dark * 2000 / p.length); if (m == 1) out.append(" [").append(units).append(']'); mode = 0; }
        run(() -> clouds.set(old)); sleep(300); log("TRY " + n + out);
    }

    /** Atmospherics' other cloud, the painted deck in the game's own cloud step: its picture, its light and what both are made of. */
    static void deck(String n) {
        log("DECK " + n + client(() -> { var out = new StringBuilder(); try {
            String p = "com.enzonic.aeronauticswinds.client."; var l = mc.level; var eye = mc.gameRenderer.getMainCamera().getPosition();
            Class<?> t = Class.forName(p + "WeatherCloudTexture"), a = Class.forName(p + "AboveClouds");
            out.append(" above ").append(get(a, null, "factor")); var m = a.getDeclaredMethod("target", net.minecraft.client.multiplayer.ClientLevel.class, double.class, double.class, double.class); m.setAccessible(true); out.append(" target ").append(m.invoke(null, l, eye.x, eye.y, eye.z));
            m = Class.forName(p + "LayeredCloudRenderer").getDeclaredMethod("lowCloudAround", net.minecraft.client.multiplayer.ClientLevel.class, double.class, double.class); m.setAccessible(true); out.append(" low ").append(java.util.Arrays.toString((float[]) m.invoke(null, l, eye.x, eye.z)));
            m = t.getDeclaredMethod("deckLight", net.minecraft.client.multiplayer.ClientLevel.class, float.class); m.setAccessible(true); out.append(" light ").append(m.invoke(null, l, 1F)).append(" time ").append(l.getTimeOfDay(1));
            for (String f : List.of("prevCloudColor", "generateClouds", "prevCloudsType")) out.append(' ').append(f).append(' ').append(get(net.minecraft.client.renderer.LevelRenderer.class, mc.levelRenderer, f));
            var pic = ((net.minecraft.client.renderer.texture.DynamicTexture) get(t, null, "texture")).getPixels(); int solid = 0, black = 0, some = 0; for (int i = 0; i < 65536; i++) { int c = pic.getPixelRGBA(i & 255, i >> 8); if (c >>> 24 < 30) continue; solid++; some = c; if ((c & 255) + (c >> 8 & 255) + (c >> 16 & 255) < 12) black++; }
            out.append(" picture solid ").append(solid).append(" black ").append(black).append(" last ").append(Integer.toHexString(some));
            var buf = (com.mojang.blaze3d.vertex.VertexBuffer) get(net.minecraft.client.renderer.LevelRenderer.class, mc.levelRenderer, "cloudBuffer"); if (buf != null) { int id = (Integer) get(com.mojang.blaze3d.vertex.VertexBuffer.class, buf, "vertexBufferId"); org.lwjgl.opengl.GL15.glBindBuffer(0x8892, id); int[] v = new int[14]; org.lwjgl.opengl.GL15.glGetBufferSubData(0x8892, 0, v); org.lwjgl.opengl.GL15.glBindBuffer(0x8892, 0); out.append(" corner "); for (int x : v) out.append(Integer.toHexString(x)).append(' '); }
        } catch (ReflectiveOperationException e) { out.append(e); } return out.toString(); }));
    }
}
