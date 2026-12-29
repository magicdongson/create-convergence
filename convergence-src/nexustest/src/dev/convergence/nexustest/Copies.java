package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.Map;
import net.minecraft.world.level.GameType;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** The copies between textures that wrote an error each frame: the formats on both sides in this game, whether each copy arrives, and
 *  the way round a driver that refuses the direct one (AMD). Needs iris, weatherglass, sorted; sable for Veil. */
final class Copies {
    private static Object get(Object o, Class<?> c, String field) throws Exception { var f = c.getDeclaredField(field); f.setAccessible(true); return f.get(o); }
    private static int format(int tex) { GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex); return GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_INTERNAL_FORMAT); }
    private static String hex(int i) { return "0x" + Integer.toHexString(i); }
    private static long errors() throws Exception { try (var l = Files.lines(mc.gameDirectory.toPath().resolve("logs/latest.log"))) { return l.filter(s -> s.contains("OpenGL debug message") && s.contains("ERROR")).count(); } }

    private static int make(int internal, int kind, int type, float fill) {
        int t = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, t);
        float[] data = new float[64 * (kind == GL11.GL_RGBA ? 4 : 1)];
        java.util.Arrays.fill(data, fill);
        if (type == GL11.GL_FLOAT) GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, internal, 8, 8, 0, kind, type, data);
        else GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, internal, 8, 8, 0, kind, type, (java.nio.ByteBuffer) null);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        return t;
    }
    private static float[] read(int tex, int kind, int n) { float[] f = new float[n]; GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex); GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, kind, GL11.GL_FLOAT, f); return f; }

    /** The other causes of log noise that shaderfixes removes. */
    private static void noise() throws Exception {
        long recipes;
        try (var l = Files.lines(mc.gameDirectory.toPath().resolve("logs/latest.log"))) { recipes = l.filter(s -> s.contains("Unknown recipe category")).count(); }
        check("no recipe without a word about the recipe book (" + recipes + ")", recipes == 0);
        if (!net.neoforged.fml.ModList.get().isLoaded("ntgl")) return;
        Class<?> guns = Class.forName("com.nukateam.ntgl.modules.datapack.managers.NetworkProjectileManager");
        Object kept = guns.getMethod("get").invoke(null);
        guns.getMethod("onServerStopped").invoke(null);   // as on a player's side of a server
        boolean there = guns.getMethod("get").invoke(null) != null;
        var f = guns.getDeclaredField("instance"); f.setAccessible(true); f.set(null, kept);
        check("the gun library can take the server's projectiles", there);
        // the list of all packs is made once; what is found has to be the same as with a list for each item
        Class<?> tools = Class.forName("com.nukateam.ntgl.modules.datapack.ConfigUtils");
        var single = tools.getDeclaredMethod("getJsonResources", net.minecraft.server.packs.resources.ResourceManager.class, String.class, net.minecraft.resources.ResourceLocation.class);
        single.setAccessible(true);
        var packs = mc.getSingleplayerServer().getResourceManager();
        var items = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        java.util.function.Predicate<net.minecraft.world.item.Item> own = i -> items.getKey(i).getNamespace().equals("ntgl");
        for (String folder : new String[] {"weapons", "ammo", "attachments", "cc/equipment"}) {
            long a = System.nanoTime();
            java.util.Set<Object> expected = new java.util.HashSet<>();
            for (var item : items) if (own.test(item)) {
                var id = items.getKey(item);
                for (Object o : ((java.util.Map<?, ?>) single.invoke(null, packs, folder, id)).keySet()) {
                    String path = ((net.minecraft.resources.ResourceLocation) o).getPath();
                    if (((net.minecraft.resources.ResourceLocation) o).getNamespace().equals("ntgl") && path.substring(path.lastIndexOf('/') + 1).equals(id.getPath() + ".json")) expected.add(item);
                }
            }
            long b = System.nanoTime();
            var found = (java.util.Map<?, ?>) tools.getMethod("getConfigMap", net.minecraft.server.packs.resources.ResourceManager.class, net.minecraft.core.Registry.class, java.util.function.Predicate.class, Class.class, String.class)
                .invoke(null, packs, items, own, com.google.gson.JsonObject.class, folder);
            log("ntgl " + folder + ": " + expected.size() + " with a list for each item in " + (b - a) / 1000000 + " ms, " + found.size() + " with one list in " + (System.nanoTime() - b) / 1000000 + " ms");
            check("the gun library finds the same files for " + folder, found.keySet().equals(expected));
        }
    }

    /** Whether the player wears the ring of invisibility is asked for each creature drawn: the answer is kept, but never older than a tick. */
    private static void ring() throws Exception {
        if (!net.neoforged.fml.ModList.get().isLoaded("irons_spellbooks")) return;
        var id = net.minecraft.resources.ResourceLocation.parse("irons_spellbooks:invisibility_ring");
        var ring = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id);
        var ask = ring.getClass().getMethod("isEquippedBy", net.minecraft.world.entity.LivingEntity.class);
        check("the ring is not worn", !(Boolean) client(() -> { try { return ask.invoke(ring, mc.player); } catch (Exception e) { throw new RuntimeException(e); } }));
        for (boolean on : new boolean[] {true, false}) {
            srv(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).get().setEquippedCurio("ring", 0, on ? new net.minecraft.world.item.ItemStack(ring) : net.minecraft.world.item.ItemStack.EMPTY));
            sleep(1500);
            check("the ring is " + (on ? "worn" : "off") + " a moment later", on == (Boolean) client(() -> { try { return ask.invoke(ring, mc.player); } catch (Exception e) { throw new RuntimeException(e); } }));
        }
        long[] ns = new long[1];
        run(() -> { long t = System.nanoTime(); try { for (int i = 0; i < 10000; i++) ask.invoke(ring, mc.player); } catch (Exception e) { throw new RuntimeException(e); } ns[0] = (System.nanoTime() - t) / 10000; });
        log("one question about the ring: " + ns[0] + " ns");
        check("the question costs less than a microsecond", ns[0] < 1000);
    }

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        noise();
        ring();
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.serverLevel().setDayTime(5000); });
        sleep(6000);
        Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
        boolean shaders = client(() -> { try { return (Boolean) iris.getMethod("isPackInUseQuick").invoke(null); } catch (Exception e) { return false; } });
        check("the shader pack is on", shaders);
        log("driver " + client(() -> GL11.glGetString(GL11.GL_VENDOR) + ", " + GL11.glGetString(GL11.GL_VERSION)));
        boolean small = false;   // the pack draws smaller than the screen: then the enlarged depth has to stay
        try { small = (Boolean) client(() -> { try { return (Boolean) Class.forName("dev.convergence.shaderfixes.LateDepth").getMethod("ready").invoke(null); } catch (Exception e) { return false; } }); } catch (RuntimeException e) { log("LateDepth: " + e); }
        log("the pack draws smaller: " + small);
        long quiet = errors();
        log("OpenGL errors so far " + quiet);

        Class<?> shim = Class.forName("com.voxelsprout.common.render.compat.IrisShim"), over = Class.forName("com.voxelsprout.common.render.WorldOverlay261");
        Method copy = over.getDeclaredMethod("copyIrisDepthToMain"), id = over.getDeclaredMethod("irisGlId", Object.class);
        copy.setAccessible(true); id.setAccessible(true);
        float[][] was = {null, null, null};
        run(() -> {
            try {
                RenderTarget main = mc.getMainRenderTarget();
                Object depth = shim.getMethod("irisDepthBeforeTranslucents").invoke(null);
                int source = (Integer) id.invoke(null, depth);
                log("formats: main depth " + hex(format(main.getDepthTextureId())) + ", shader pack depth " + hex(format(source)) + ", main colour " + hex(format(main.getColorTextureId())));
                int n = main.width * main.height;
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, main.frameBufferId);
                GL11.glDepthMask(true); GL11.glClearDepth(0.25); GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT); GL11.glClearDepth(1);
                was[0] = read(source, GL11.GL_DEPTH_COMPONENT, n);
                copy.invoke(null);
                was[1] = read(main.getDepthTextureId(), GL11.GL_DEPTH_COMPONENT, n);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        int same = 0, cleared = 0;
        for (int i = 0; i < was[0].length; i++) { if (Math.abs(was[0][i] - was[1][i]) < 1e-5) same++; if (was[1][i] == 0.25F) cleared++; }
        log("Voxel Sprout's copy: " + same + " of " + was[0].length + " depths arrived, " + cleared + " untouched");
        sleep(1500);
        check("Voxel Sprout's copy writes no OpenGL error (" + (errors() - quiet) + ")", errors() == quiet);
        if (small) check("the enlarged depth is not overwritten with the small one", cleared == was[0].length);
        else check("the shader pack's depth arrives in the main picture", cleared == 0 && same == was[0].length);
        quiet = errors();

        Class<?> film = Class.forName("com.duffopuffo.weatherglass.client.FilmSprites"), up = Class.forName("com.duffopuffo.weatherglass.client.SpriteUpload");
        for (int i = 0; i <= 4; i++) { float f = i / 4F; run(() -> { try { film.getMethod("setFrost", float.class).invoke(null, f); } catch (Exception e) { log("frost: " + e); } }); sleep(1500); }
        run(() -> {
            try {
                int atlas = mc.getModelManager().getAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS).getId();
                log("formats: block atlas " + hex(format(atlas)));
                for (Object s : ((Map<?, ?>) get(null, up, "STAGING")).values()) log("formats: Weather Glass staging " + hex(format((Integer) get(s, s.getClass(), "texture"))));
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        sleep(500);
        check("Weather Glass's copies write no OpenGL error", errors() == quiet);

        Class<?> ours;
        try { ours = Class.forName("dev.convergence.shaderfixes.GlCopies"); } catch (ClassNotFoundException e) { log("old shaderfixes: the way round is not there"); return; }
        Method m = ours.getMethod("copy", int.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class);
        // pairs this driver refuses, as AMD's refuses the mods' own
        run(() -> {
            try {
                int[][] pairs = {{GL11.GL_RGBA8, GL30.GL_RGBA16F, GL11.GL_RGBA}, {0x81A6, GL30.GL_DEPTH_COMPONENT32F, GL11.GL_DEPTH_COMPONENT}, {GL11.GL_RGBA8, GL11.GL_RGBA8, GL11.GL_RGBA}};
                for (int[] p : pairs) {
                    int a = make(p[0], p[2], GL11.GL_FLOAT, 0.5F), b = make(p[1], p[2], GL11.GL_FLOAT, 0F);
                    for (int round = 0; round < 2; round++) {
                        boolean direct = (Boolean) m.invoke(null, a, 0, 0, 0, b, 0, 4, 4, 4, 4);
                        float[] got = read(b, p[2], 64 * (p[2] == GL11.GL_RGBA ? 4 : 1));
                        int right = 0, step = got.length / 64;
                        for (int i = 0; i < 64; i++) if (Math.abs(got[i * step] - (i % 8 >= 4 && i / 8 >= 4 ? 0.5F : 0F)) < 0.01F) right++;
                        check("copy " + hex(p[0]) + " to " + hex(p[1]) + (direct ? " directly" : " through a framebuffer") + ", time " + (round + 1) + ": " + right + " of 64 pixels", right == 64 && direct == (p[0] == p[1]));
                    }
                    com.mojang.blaze3d.platform.GlStateManager._deleteTexture(a); com.mojang.blaze3d.platform.GlStateManager._deleteTexture(b);
                }
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        sleep(1500);
        long now = errors();
        check("a refused pair is tried once and never again (" + (now - quiet) + " errors for 2 pairs)", now - quiet <= 2);
        sleep(5000);
        check("and then the game stays quiet", errors() == now);
    }
}
