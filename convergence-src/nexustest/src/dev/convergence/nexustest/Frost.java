package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.duffopuffo.weatherglass.client.FogCover;
import com.duffopuffo.weatherglass.client.SpriteUpload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Weather Glass' fogged windows with a shader pack: seen in the room, never through the roof. The pictures have to be looked at. */
final class Frost {
    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent();
            p.getAbilities().flying = true; p.onUpdateAbilities();
            var l = p.serverLevel(); l.setDayTime(18000); l.setWeatherParameters(0, 24000, true, false);
            BlockPos o = Hidden.o = p.blockPosition();
            var cmd = p.server.createCommandSourceStack().withSuppressedOutput();
            p.server.getCommands().performPrefixedCommand(cmd, "fillbiome %d %d %d %d %d %d minecraft:snowy_plains".formatted(o.getX() - 14, o.getY() - 4, o.getZ() - 14, o.getX() + 14, o.getY() + 14, o.getZ() + 14));
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 14, 14))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            // a house of 11 by 11 with a row of windows on each side, a lamp inside and a roof that sticks out
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                l.setBlock(o.offset(x, 4, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
                if (Math.max(Math.abs(x), Math.abs(z)) != 5) continue;
                for (int y = 0; y < 4; y++) l.setBlock(o.offset(x, y, z), (y == 1 || y == 2) && Math.min(Math.abs(x), Math.abs(z)) < 4 ? Blocks.GLASS_PANE.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
            }
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = 1; y < 3; y++) { // the panes find each other
                BlockPos b = o.offset(x, y, z);
                l.setBlock(b, net.minecraft.world.level.block.Block.updateFromNeighbourShapes(l.getBlockState(b), l, b), 3);
            }
            l.setBlock(o, Blocks.SEA_LANTERN.defaultBlockState(), 3);
        });
        sleep(4000);
        run(() -> { mc.options.hideGui = true; FogCover.devHeld = true; FogCover.set(1); FilmSprites.setFrost(1); });
        Hidden.look(0, 1, -2, 0, 5, "frost_in");
        check("fogged windows are drawn in the room: " + FogBlurRenderer.lastFaces, FogBlurRenderer.lastFaces > 0);
        Hidden.look(3, 1, 2, 60, 5, "frost_slant");
        for (float pitch : new float[] {35, 60}) {
            Hidden.look(0.5, 5, -4.5, 20, pitch, "frost_roof" + (int) pitch);
            check("and they are drawn with the roof in front: " + FogBlurRenderer.lastFaces, FogBlurRenderer.lastFaces > 0);
        }
        roads();
        // the ground around the house in snowfall by day: grass, unless the shader's own ground snow is on
        srv(p -> p.serverLevel().setDayTime(6000));
        sleep(15000);
        Hidden.look(0.5, 5, -9, 160, 35, "ground_snowfall");
        run(() -> { FogCover.devHeld = false; mc.options.hideGui = false; });
    }

    private static java.lang.reflect.Field field(Class<?> c, String name) throws Exception { var f = c.getDeclaredField(name); f.setAccessible(true); return f; }
    private static long errors() throws Exception { try (var l = java.nio.file.Files.lines(mc.gameDirectory.toPath().resolve("logs/latest.log"))) { return l.filter(s -> s.contains("OpenGL debug message") && s.contains("ERROR")).count(); } }
    private static final int WIPED = 0xFFFF00FF;

    /** All frost pictures in the block atlas; wipe first if asked. */
    private static java.util.Map<String, int[]> frost(boolean wipe) {
        return client(() -> {
            try {
                var atlas = SpriteUpload.atlas(mc);
                var out = new java.util.TreeMap<String, int[]>();
                com.mojang.blaze3d.platform.GlStateManager._bindTexture(atlas.getId());
                org.lwjgl.opengl.GL11.glPixelStorei(org.lwjgl.opengl.GL11.GL_UNPACK_ROW_LENGTH, 0);
                org.lwjgl.opengl.GL11.glPixelStorei(org.lwjgl.opengl.GL11.GL_UNPACK_SKIP_ROWS, 0);
                org.lwjgl.opengl.GL11.glPixelStorei(org.lwjgl.opengl.GL11.GL_UNPACK_SKIP_PIXELS, 0);
                for (String kind : new String[] {"FROST", "FROST_INSIDE"}) for (var row : (net.minecraft.resources.ResourceLocation[][]) field(FilmSprites.class, kind).get(null)) for (var id : row) {
                    var s = atlas.getSprite(id);
                    if (!s.contents().name().equals(id)) continue;
                    int w = s.contents().width(), h = s.contents().height();
                    int[] px = new int[w * h];
                    if (wipe) { java.util.Arrays.fill(px, WIPED); org.lwjgl.opengl.GL11.glTexSubImage2D(0xDE1, 0, s.getX(), s.getY(), w, h, 0x1908, 0x1401, px); }
                    org.lwjgl.opengl.GL45.glGetTextureSubImage(atlas.getId(), 0, s.getX(), s.getY(), 0, w, h, 1, 0x1908, 0x1401, px);
                    out.put(id.toString(), px);
                }
                return out;
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    /** The frost reaches the block atlas as a direct copy, through a framebuffer if a driver refuses that, or without a copy (gpuCopies off). */
    @SuppressWarnings("unchecked")
    private static void roads() throws Exception {
        Class<?> copies = Class.forName("dev.convergence.shaderfixes.GlCopies");
        var format = copies.getMethod("format", int.class);
        var refused = (java.util.Set<Long>) field(copies, "REFUSED").get(null);
        int[] f = client(() -> {
            try {
                int staging = 0;
                for (Object s : ((java.util.Map<?, ?>) field(SpriteUpload.class, "STAGING").get(null)).values()) staging = (Integer) format.invoke(null, field(s.getClass(), "texture").getInt(s));
                return new int[] {staging, (Integer) format.invoke(null, SpriteUpload.atlas(mc).getId())};
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        // Mesa: the formats asked for have to be the same, or sized ones of one class. The atlas has a plain, unsized one
        check("Mesa takes the copy from 0x%x to 0x%x".formatted(f[0], f[1]), f[0] != 0 && f[0] == f[1]);
        long pair = (long) f[0] << 32 | f[1];
        java.util.Map<String, int[]> first = null;
        for (String road : new String[] {"direct", "framebuffer", "no copy"}) {
            long quiet = errors();
            run(() -> { try {
                SpriteUpload.gpuCopies = !road.equals("no copy");
                if (road.equals("framebuffer")) refused.add(pair); else refused.remove(pair);
                copies.getMethod("forget").invoke(null);
            } catch (Exception e) { throw new RuntimeException(e); } });
            frost(true);
            long nanos = FilmSprites.nanos; int ticks = FilmSprites.ticks;
            run(() -> { try { FilmSprites.setFrost(1); var m = FilmSprites.class.getDeclaredMethod("redrawFrost"); m.setAccessible(true); m.invoke(null); } catch (Exception e) { throw new RuntimeException(e); } });
            sleep(4000);
            var got = frost(false);
            int drawn = 0, ice = 0, same = 0, left = 0;
            for (var e : got.entrySet()) {
                boolean touched = false, some = false;
                for (int p : e.getValue()) { if (p == WIPED) left++; else touched = true; if (p != WIPED && p >>> 24 != 0) some = true; }
                if (touched) drawn++; if (some) ice++;
                if (first != null && java.util.Arrays.equals(e.getValue(), first.get(e.getKey()))) same++;
            }
            log("road " + road + ": " + drawn + " of " + got.size() + " pictures drawn, " + ice + " with ice, " + left + " pixels left wiped, same as the first road " + same
                + ", " + (FilmSprites.nanos - nanos) / 1000 / Math.max(1, FilmSprites.ticks - ticks) + " us a tick");
            check("frost arrives, " + road, drawn > 0 && ice > 0);
            if (first == null) first = got; else check("the same frost as directly, " + road, same == got.size());
            check("no OpenGL error, " + road, errors() == quiet);
            Hidden.look(0, 1, -2, 0, 5, "frost_road_" + road.replace(' ', '_'));
        }
        run(() -> { SpriteUpload.gpuCopies = true; refused.remove(pair); });
        // the pointer is still taken and let go
        run(() -> { long w = mc.getWindow().getWindow();
            com.mojang.blaze3d.platform.InputConstants.grabOrReleaseMouse(w, org.lwjgl.glfw.GLFW.GLFW_CURSOR_DISABLED, 100, 100);
            check("the mouse is taken", org.lwjgl.glfw.GLFW.glfwGetInputMode(w, org.lwjgl.glfw.GLFW.GLFW_CURSOR) == org.lwjgl.glfw.GLFW.GLFW_CURSOR_DISABLED);
            com.mojang.blaze3d.platform.InputConstants.grabOrReleaseMouse(w, org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL, 100, 100);
            check("the mouse is let go", org.lwjgl.glfw.GLFW.glfwGetInputMode(w, org.lwjgl.glfw.GLFW.GLFW_CURSOR) == org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL); });
    }
}
