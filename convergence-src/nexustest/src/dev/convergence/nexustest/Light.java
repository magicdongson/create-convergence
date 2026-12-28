package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.opengl.GL11C;

/**
 * Clouds, item displays on chests, puddles, light in terrain slabs, and near beside far terrain. All of it has to be looked at:
 * the checks only say that the scene was built. -Dnexustest.part is a list of: clouds chests puddles slabs hole far (all by default).
 * Films are raw RGB, 320 x 180, one picture for every drawn frame: film_NAME.rgb in the game folder.
 */
final class Light {
    private static final int X = 1200, Y = 90, Z = 1200;
    private static final boolean SHADERS = java.nio.file.Files.exists(mc.gameDirectory.toPath().resolve("shaderpacks/Eclipse Convergence.zip"));

    static void main() throws Exception {
        String part = System.getProperty("nexustest.part", "");
        List<String> parts = part.isEmpty() ? List.of("clouds", "chests", "puddles", "slabs", "hole", "far") : List.of(part.split(","));
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class, e -> frame());
        run(() -> mc.createWorldOpenFlows().createFreshLevel(WORLD, new net.minecraft.world.level.LevelSettings(WORLD, GameType.CREATIVE, false, net.minecraft.world.Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(), net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
            new net.minecraft.world.level.levelgen.WorldOptions(1, false, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen));
        inWorld("world created");
        srv(p -> { p.setInvulnerable(true); p.getAbilities().flying = true; p.onUpdateAbilities(); });
        for (String c : List.of("gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "gamerule randomTickSpeed 0", "gamerule commandModificationBlockLimit 2000000", "time set 5000")) Looks.cmd(c);
        run(() -> { mc.options.hideGui = true; mc.options.fov().set(70); mc.options.bobView().set(false); mc.options.renderDistance().set(8); mc.options.framerateLimit().set(120); mc.options.enableVsync().set(false); mc.getToasts().clear(); });
        srv(p -> p.teleportTo(p.server.overworld(), X, Y, Z, 0, 0)); sleep(4000);
        // warm: no snow instead of rain, no breath before the eyes
        for (int x = -32; x < 128; x += 40) Looks.cmd("fillbiome " + (X + x) + " " + (Y - 16) + " " + (Z - 32) + " " + (X + x + 39) + " " + (Y + 24) + " " + (Z + 32) + " minecraft:jungle");
        shaders(false);
        for (String s : parts) try {
            log("part " + s);
            switch (s) { case "clouds" -> clouds(); case "chests" -> chests(); case "puddles" -> puddles(); case "slabs" -> slabs(); case "hole" -> hole(); case "far" -> far(); default -> check("no part " + s, false); }
        } catch (Throwable t) { check(s + ": " + t, false); t.printStackTrace(); }
    }

    // ---- films ----
    private static List<byte[]> film;
    private static List<Long> times;
    private static ByteBuffer pixels;
    private static float turn;     // degrees a second
    private static double fly;     // blocks a second
    private static long last;
    private static void frame() {
        long now = System.nanoTime();
        double dt = Math.min(.1, (now - last) / 1e9);
        last = now;
        if (mc.player != null && turn != 0) { mc.player.setYRot(mc.player.getYRot() + (float) (turn * dt)); mc.player.yRotO = mc.player.getYRot(); mc.player.setYHeadRot(mc.player.getYRot()); }
        if (mc.player != null && fly != 0) mc.player.setDeltaMovement(-Math.sin(Math.toRadians(mc.player.getYRot())) * fly / 20, 0, Math.cos(Math.toRadians(mc.player.getYRot())) * fly / 20);
        if (film == null) return;
        var t = mc.getMainRenderTarget();
        int w = t.width, h = t.height;
        if (pixels == null) pixels = org.lwjgl.BufferUtils.createByteBuffer(w * h * 4);
        t.bindRead();
        com.mojang.blaze3d.systems.RenderSystem.bindTexture(t.getColorTextureId());
        GL11C.glPixelStorei(GL11C.GL_PACK_ALIGNMENT, 4); GL11C.glPixelStorei(GL11C.GL_PACK_ROW_LENGTH, 0); GL11C.glPixelStorei(GL11C.GL_PACK_SKIP_ROWS, 0); GL11C.glPixelStorei(GL11C.GL_PACK_SKIP_PIXELS, 0);
        GL11C.glGetTexImage(GL11C.GL_TEXTURE_2D, 0, GL11C.GL_RGBA, GL11C.GL_UNSIGNED_BYTE, pixels);
        t.unbindRead();
        byte[] out = new byte[320 * 180 * 3];
        for (int y = 0; y < 180; y++) for (int x = 0; x < 320; x++) {
            int i = ((h - 1 - y * h / 180) * w + x * w / 320) * 4, o = (y * 320 + x) * 3;
            out[o] = pixels.get(i); out[o + 1] = pixels.get(i + 1); out[o + 2] = pixels.get(i + 2);
        }
        film.add(out); times.add(now);
    }
    private static void film(String name, int ms) throws Exception {
        rebuilds();
        run(() -> { times = new ArrayList<>(); film = new ArrayList<>(); });
        sleep(ms);
        var got = client(() -> { var f = film; film = null; return f; });
        try (var o = new FileOutputStream(mc.gameDirectory.toPath().resolve("film_" + name + ".rgb").toFile())) { for (byte[] b : got) o.write(b); }
        log("film " + name + ": " + got.size() + " frames in " + ms + " ms; cloud meshes " + rebuilds());
    }
    private static String rebuilds() {
        return client(() -> { try { var m = Class.forName("com.enzonic.aeronauticswinds.client.LayeredCloudRenderer").getDeclaredMethod("devRebuilds"); m.setAccessible(true); return (String) m.invoke(null); } catch (ReflectiveOperationException e) { return "" + e; } });
    }

    // ---- helpers ----
    static void shaders(boolean on) {
        if (!SHADERS) return;
        run(() -> { try {
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
            Object c = iris.getMethod("getIrisConfig").invoke(null);
            c.getClass().getMethod("setShadersEnabled", boolean.class).invoke(c, on);
            c.getClass().getMethod("save").invoke(c);
            iris.getMethod("reload").invoke(null);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        sleep(3000);
        boolean is = client(() -> { try { Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi"); return (Boolean) api.getMethod("isShaderPackInUse").invoke(api.getMethod("getInstance").invoke(null)); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        if (is != on) check("shaders " + (on ? "on" : "off"), false);
    }
    private static void at(double x, double y, double z, float yaw, float pitch) {
        srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.server.overworld(), x, y, z, yaw, pitch); });
        sleep(600);
        run(() -> { mc.player.getAbilities().flying = true; mc.player.setDeltaMovement(0, 0, 0); mc.player.setYRot(yaw); mc.player.setXRot(pitch); mc.options.hideGui = true; mc.getToasts().clear(); });
        until(() -> mc.levelRenderer.hasRenderedAllSections(), 30000);
        sleep(1200);
    }
    private static void both(String name, Runnable... looks) {
        for (boolean on : SHADERS ? new boolean[]{false, true} : new boolean[]{false}) {
            shaders(on);
            for (int i = 0; i < looks.length; i++) { looks[i].run(); sleep(on ? 4500 : 500); shot(name + (looks.length > 1 ? "_" + (char) ('a' + i) : "") + (on ? "_shader" : "_plain")); }
        }
    }
    static BlockState state(String text) {
        try { return net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), text, false).blockState(); }
        catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { log("WARN " + text + ": " + e.getMessage()); return net.minecraft.world.level.block.Blocks.MAGENTA_WOOL.defaultBlockState(); }
    }
    private static void put(int x, int y, int z, String s) { BlockState b = state(s); srv(p -> p.server.overworld().setBlock(new BlockPos(X + x, Y + y, Z + z), b, 2 | 16)); }
    private static void fill(int x0, int y0, int z0, int x1, int y1, int z1, String s) {
        BlockState b = state(s);
        srv(p -> { for (BlockPos q : BlockPos.betweenClosed(X + x0, Y + y0, Z + z0, X + x1, Y + y1, Z + z1)) p.server.overworld().setBlock(q, b, 2 | 16); });
    }
    private static void look(double x, double y, double z, float yaw, float pitch) { at(X + x, Y + y, Z + z, yaw, pitch); }

    // ---- 16: clouds with shaders off ----
    private static void clouds() throws Exception {
        shaders(false);
        at(300, 110, 300, 30, -22);
        for (String weather : List.of("natural", "cloudy", "storm")) {
            if (!weather.equals("natural")) { Looks.cmd("atmospherics weather " + weather + " 600 world"); sleep(9000); }
            shot("clouds_" + weather);
            film(weather + "_still", 9000);
            run(() -> turn = 40); film(weather + "_turn", 5000); run(() -> turn = 0);
            run(() -> fly = 24); film(weather + "_fly", 7000); run(() -> fly = 0);
        }
        Looks.cmd("atmospherics weather cloudy 600 world"); sleep(15000); // rain would hide a change of the clouds
        for (int rd : new int[]{4, 12, 8}) { run(() -> distance(rd)); film("distance_" + rd, 6000); }
        Looks.cmd("atmospherics weather reset world");
    }

    // ---- 12: item displays on chests ----
    private static void chests() {
        look(0, 3, -6, 0, 10);
        fill(-10, -1, -10, 10, -1, 10, "minecraft:stone_bricks");
        fill(-10, 0, 4, 10, 5, 4, "minecraft:stone_bricks");
        String[] what = {"minecraft:iron_ingot", "minecraft:oak_log", "minecraft:diamond", "minecraft:bread"};
        for (int i = 0; i < 4; i++) {
            int x = -3 + i * 2, k = i;
            put(x, 0, 2, "minecraft:chest[facing=north]");
            srv(p -> { var c = (net.minecraft.world.level.block.entity.ChestBlockEntity) p.server.overworld().getBlockEntity(new BlockPos(X + x, Y, Z + 2)); for (int s = 0; s < 27; s++) c.setItem(s, item(what[(k + s % 3) % 4], 16)); });
        }
        put(-5, 0, 1, "minecraft:torch");
        look(0, 0, -.5, 0, 12);
        for (int i = 0; i < 4; i++) {  // Sorted knows what is in a chest after it was opened
            BlockPos c = new BlockPos(X - 3 + i * 2, Y, Z + 2);
            run(() -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(c.getCenter(), net.minecraft.core.Direction.NORTH, c, false)));
            sleep(900);
            log("opened " + client(() -> mc.screen));
            run(() -> { if (mc.player != null) mc.player.closeContainer(); if (mc.screen != null) mc.setScreen(null); });
            sleep(300);
        }
        Looks.cmd("time set 18000");
        both("chests_night", () -> look(0, 0, -.2, 0, 14));
        Looks.cmd("time set 5000");
        both("chests_day", () -> look(0, 0, -.2, 0, 14));
    }

    // ---- 5: puddles ----
    private static void puddles() {
        look(40, 6, -6, 0, 20);
        fill(30, -3, -8, 56, -1, 14, "minecraft:dirt");
        fill(30, -1, -8, 38, -1, 14, "minecraft:grass_block");
        fill(48, -1, -8, 56, -1, 14, "minecraft:stone");
        fill(40, -2, 9, 47, -1, 13, "minecraft:water");
        fill(33, 0, 14, 36, 4, 14, "minecraft:red_wool"); fill(42, 0, 14, 45, 6, 14, "minecraft:white_concrete");
        String p = "aeronauticswinds:puddle";
        for (int x : new int[]{34, 43, 52}) {
            put(x - 2, 0, -1, p + "[size=0]"); put(x, 0, -1, p + "[size=1]"); put(x + 2, 0, -1, p + "[size=2]");
            for (int[] q : new int[][]{{0, 2}, {1, 2}, {0, 3}, {1, 3}, {2, 3}, {1, 4}, {-1, 3}, {-2, 5}, {-1, 5}, {-1, 6}, {0, 6}, {0, 5}}) put(x + q[0], 0, q[1], p + "[size=2]");
            put(x + 3, 0, 1, p + "[frozen=true,size=2]");
        }
        Looks.cmd("weather clear"); Looks.cmd("atmospherics weather clear 900 world");
        Looks.cmd("time set 2500");
        both("puddles_day", () -> look(43, 2, -4, 0, 28), () -> look(34, 1, -3, 0, 25), () -> look(43, 1, 4, 0, 20));
        Looks.cmd("time set 12500");
        both("puddles_dusk", () -> look(43, 2, -4, 0, 28));
        Looks.cmd("time set 18000");
        both("puddles_night", () -> look(43, 2, -4, 0, 28));
        Looks.cmd("time set 5000"); Looks.cmd("atmospherics weather rain 900 world"); sleep(12000);
        both("puddles_rain", () -> look(43, 1.5, -3, 0, 28));
        Looks.cmd("atmospherics weather clear 900 world"); sleep(4000);
    }

    // ---- 13: slabs beside their full blocks ----
    private static final String[][] PAIRS = {{"sand", "sand_slab"}, {"red_sand", "red_sand_slab"}, {"grass_block", "grass_slab"}, {"dirt", "dirt_slab"}, {"snow_block", "snow_slab"}, {"gravel", "gravel_slab"}, {"podzol", "podzol_slab"}, {"moss_block", "moss_slab"}, {"mud", "mud_slab"}, {"clay", "clay_slab"}};
    private static void slabs() {
        look(90, 5, 0, 0, 20);
        fill(78, -2, -4, 102, -1, 12, "minecraft:stone");
        for (int i = 0; i < PAIRS.length; i++) {
            int x = 80 + i * 2;
            for (int z = 0; z < 3; z++) { put(x, 0, 2 + z, "minecraft:" + PAIRS[i][0]); put(x + 1, 0, 2 + z, "terrain_slabs:" + PAIRS[i][1] + "[type=double]"); }
            put(x, 0, 0, "terrain_slabs:" + PAIRS[i][1] + "[type=bottom]"); put(x + 1, 0, 0, "terrain_slabs:" + PAIRS[i][1] + "[type=bottom]");
            put(x, 1, 4, "terrain_slabs:" + PAIRS[i][1] + "[type=bottom]");
        }
        Looks.cmd("atmospherics weather clear 900 world");
        for (int t : new int[]{1200, 6000}) {
            Looks.cmd("time set " + t);
            both("slabs_" + t, () -> look(85, 1.2, -3.5, 0, 25), () -> look(95, 1.2, -3.5, 0, 25), () -> look(82, .6, 8, 180, 15));
        }
        Looks.cmd("time set 5000");
    }

    // ---- fallstreak hole with shaders ----
    private static void hole() {
        look(0, 12, 0, 0, -50);
        Looks.cmd("time set 5000"); Looks.cmd("atmospherics weather cloudy 900 world"); Looks.cmd("atmospherics event start fallstreak_hole");
        sleep(15000);
        both("hole", () -> look(0, 12, 0, 0, -50), () -> look(0, 12, 0, 180, -35));
        Looks.cmd("atmospherics event stop"); Looks.cmd("atmospherics weather clear 900 world");
    }

    /** The server only sends more chunks once it is told. */
    private static void distance(int chunks) { mc.options.renderDistance().set(chunks); mc.options.broadcastOptions(); }

    /** Sodium leaves out sections beyond the fog; by reflection, the test does not build against Sodium. */
    private static void fogCulling(boolean on) {
        run(() -> { try {
            Object o = Class.forName("net.caffeinemc.mods.sodium.client.SodiumClientMod").getMethod("options").invoke(null), q = o.getClass().getField("performance").get(o);
            q.getClass().getField("useFogOcclusion").setBoolean(q, on); mc.levelRenderer.needsUpdate();
            log("fog culling " + on);
        } catch (Exception e) { log("fog culling: " + e); } });
    }

    // ---- 17: near and far terrain ----
    private static void far() {
        Looks.cmd("time set 5000"); Looks.cmd("atmospherics weather clear 900 world");
        run(() -> distance(4));
        String only = System.getProperty("nexustest.biomes", System.getenv().getOrDefault("LIGHT_BIOMES", ""));
        var biomes = only.isEmpty() ? List.of("minecraft:plains", "minecraft:snowy_plains", "minecraft:savanna", "minecraft:ocean", "minecraft:desert") : List.of(only.split(","));
        for (String b : biomes) {
            BlockPos q = server(p -> { var f = p.server.overworld().findClosestBiome3d(h -> h.is(ResourceLocation.parse(b)), new BlockPos(0, 80, 0), 6400, 64, 64); return f == null ? null : f.getFirst(); });
            if (q == null) { log("no " + b); continue; }
            shaders(false);
            at(q.getX(), 115, q.getZ(), 45, 25);
            sleep(20000);
            String n = b.substring(10);
            at(q.getX(), 115, q.getZ(), 45, 25); sleep(6000);
            both("far_" + n, () -> look(q.getX() - X, 115 - Y, q.getZ() - Z, 45, 25));
            // the water of near chunks over a deep sea: is the seam the short distance of this test?
            if (n.equals("ocean")) { run(() -> distance(12)); sleep(25000); both("far_ocean_12", () -> look(q.getX() - X, 115 - Y, q.getZ() - Z, 45, 25)); run(() -> distance(4)); sleep(8000);
                fogCulling(false); sleep(6000); both("far_ocean_nocull", () -> look(q.getX() - X, 115 - Y, q.getZ() - Z, 45, 25)); fogCulling(true); }
        }
        run(() -> distance(8));
    }
}
