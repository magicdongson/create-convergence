package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

/** The part "map" of Vista. A class of its own: it names Diorama's classes, and without that mod Java would not load Vista. */
final class VistaMap {
    // ---- Diorama's map ----
    static void map() throws Exception {
        Light.shaders(false); Looks.cmd("time set 5000");
        run(() -> { mc.options.renderDistance().set(4); mc.options.broadcastOptions(); });
        Vista.at(8.5, 130, 8.5, 45, 25);
        for (int t = 0; t < 8; t++) { sleep(10000); log("MAP " + state()); }
        int[] n = drawn(24);
        check("land that was never near the player is on the map: %d of %d chunks 8 to 24 chunks away".formatted(n[0], n[1]), n[0] > n[1] / 3);
        run(() -> { mc.options.hideGui = false; mc.setScreen(new dev.diorama.MapScreen()); }); sleep(3000); shot("map_near");
        for (int i = 0; i < 4; i++) { run(() -> mc.screen.mouseScrolled(mc.getWindow().getGuiScaledWidth() / 2.0, mc.getWindow().getGuiScaledHeight() / 2.0, 0, -1)); sleep(400); }
        sleep(4000); shot("map_far"); close(); run(() -> mc.options.hideGui = true);
        Vista.at(8.5, 130, 8.5, 45, 25); sleep(3000); shot("map_eye");
    }
    static String state() { return client(() -> { var s = dev.diorama.MapSession.get(); var i = s == null ? null : s.savedChunks(); return i == null ? "no import" : "in the save, done " + i.percentDone() + "%, left " + i.chunksLeft() + ", tiles " + i.drawnCount(); }); }
    static int[] drawn(int reach) {
        return client(() -> {
            var i = dev.diorama.MapSession.get().savedChunks(); int cx = mc.player.chunkPosition().x, cz = mc.player.chunkPosition().z, yes = 0, all = 0;
            for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) if (Math.max(Math.abs(x), Math.abs(z)) >= 8) { all++; if (i != null && i.drewChunk(cx + x, cz + z)) yes++; }
            return new int[] {yes, all};
        });
    }

    /** What really lies in the region files: chunks 8 to reach chunks away that are there at all, those that are finished, those a player was ever near, and all places. */
    static int[] saved(java.nio.file.Path folder, int reach) {
        int cx = client(() -> mc.player.chunkPosition().x), cz = client(() -> mc.player.chunkPosition().z); int[] n = new int[4];
        var headers = new java.util.HashMap<String, byte[]>();
        for (int x = cx - reach; x <= cx + reach; x++) for (int z = cz - reach; z <= cz + reach; z++) {
            if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) < 8) continue;
            n[3]++; java.nio.file.Path f = folder.resolve("r." + (x >> 5) + "." + (z >> 5) + ".mca");
            byte[] h = headers.computeIfAbsent(f.toString(), k -> { try (var r = new java.io.RandomAccessFile(k, "r")) { byte[] b = new byte[4096]; r.readFully(b); return b; } catch (java.io.IOException e) { return new byte[4096]; } });
            int o = 4 * ((x & 31) + (z & 31) * 32), at = (h[o] & 255) << 16 | (h[o + 1] & 255) << 8 | h[o + 2] & 255; if (at == 0) continue;
            n[0]++;
            try (var r = new java.io.RandomAccessFile(f.toString(), "r")) {
                r.seek(at * 4096L); byte[] b = new byte[r.readInt() - 1]; int kind = r.read(); if (kind != 2) continue; r.readFully(b);
                var t = net.minecraft.nbt.NbtIo.read(new java.io.DataInputStream(new java.util.zip.InflaterInputStream(new java.io.ByteArrayInputStream(b))));
                if (t.getString("Status").endsWith("full")) n[1]++; if (t.getLong("InhabitedTime") > 0) n[2]++;
            } catch (Exception e) { /* being written just now */ }
        }
        return n;
    }
    static String inSave(java.nio.file.Path folder) { int[] n = saved(folder, 24); return "in the region files %d, finished %d, visited %d of %d".formatted(n[0], n[1], n[2], n[3]); }
    static java.nio.file.Path world() { return mc.gameDirectory.toPath().resolve("saves/" + WORLD); }

    /** Nether, End and a mod's dimension: a map of their own, with the far land that was made there. */
    static void dims() throws Exception {
        Light.shaders(false); run(() -> { mc.options.renderDistance().set(4); mc.options.broadcastOptions(); }); sleep(5000);
        for (String[] d : new String[][] {{"minecraft:the_nether", "DIM-1", "8 100 8"}, {"minecraft:the_end", "DIM1", "0 90 0"}, {"upfall:the_upfall", "dimensions/upfall/the_upfall", "8 160 8"}}) {
            String id = d[0], name = id.replace(':', '_');
            if (!server(p -> p.server.levelKeys().stream().anyMatch(k -> k.location().toString().equals(id)))) { log("DIM " + id + " is not in this list"); continue; }
            Looks.cmd("execute in " + id + " run tp @a " + d[2] + " 45 25"); until(() -> mc.level.dimension().location().toString().equals(id), 30000); run(() -> { mc.player.getAbilities().flying = true; mc.setScreen(null); });
            int first = 0; for (int t = 0; t < 17; t++) { sleep(10000); int[] n = drawn(24); if (t == 0) first = n[0]; log("DIM %s %d s: map %d of %d; %s; %s".formatted(id, t * 10 + 10, n[0], n[1], inSave(world().resolve(d[1] + "/region")), state())); }
            int[] n = drawn(24); check(id + ": far land came to the map, " + first + " chunks at first, " + n[0] + " of " + n[1] + " after 170 s", n[0] > first + 200);
            boolean caves = client(() -> dev.diorama.MapSession.get().isUnderground()); check(id + ": the map opens on " + (caves ? "caves" : "the surface"), caves == id.endsWith("the_nether"));
            run(() -> mc.setScreen(new dev.diorama.MapScreen())); sleep(3000); zoom(3); sleep(4000); shot("dim_" + name);
            if (caves) { run(() -> { try { var m = dev.diorama.MapScreen.class.getDeclaredMethod("toggleCaves"); m.setAccessible(true); m.invoke(mc.screen); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); sleep(6000); shot("dim_" + name + "_surface"); }
            close(); run(() -> mc.options.hideGui = true); sleep(500); shot("dim_" + name + "_eye");
        }
    }
    private static void zoom(int n) { for (int i = 0; i < n; i++) { run(() -> mc.screen.mouseScrolled(mc.getWindow().getGuiScaledWidth() / 2.0, mc.getWindow().getGuiScaledHeight() / 2.0, 0, -1)); sleep(400); } }

    /** Without far land (no Voxy, no Voxy World Gen): the map is Diorama's own, near land and clouds, and nothing breaks. */
    static void bare() throws Exception {
        for (String m : new String[] {"voxy", "voxyworldgenv2", "roxy"}) check(m + " is not here", !net.neoforged.fml.ModList.get().isLoaded(m));
        Light.shaders(false); run(() -> { mc.options.renderDistance().set(6); mc.options.broadcastOptions(); }); Vista.at(8.5, 130, 8.5, 45, 25); sleep(75000);
        int[] n = client(() -> { var i = dev.diorama.MapSession.get().savedChunks(); int cx = mc.player.chunkPosition().x, cz = mc.player.chunkPosition().z, near = 0; for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (i != null && i.drewChunk(cx + x, cz + z)) near++; return new int[] {near}; });
        int[] f = drawn(24); log("BARE imported near %d of 81, far %d of %d, %s; %s".formatted(n[0], f[0], f[1], state(), inSave(world().resolve("region"))));
        run(() -> { mc.options.hideGui = false; mc.setScreen(new dev.diorama.MapScreen()); }); sleep(4000); shot("bare_near"); zoom(4); sleep(4000); shot("bare_far"); check("the map opens without far land", client(() -> mc.screen instanceof dev.diorama.MapScreen)); close();
    }

    private static boolean cloud(com.mojang.blaze3d.platform.NativeImage i, int x, int y) {
        for (int dy = -20; dy <= 20; dy += 10) for (int dx = -20; dx <= 20; dx += 10) { int c = i.getPixelRGBA(Math.clamp(x + dx, 0, i.getWidth() - 1), Math.clamp(y + dy, 0, i.getHeight() - 1)); if (Math.min(c & 255, Math.min(c >> 8 & 255, c >> 16 & 255)) > 105) return true; }
        return false;
    }
    /** The same map with and without the shader pack, and the minimap in the game. */
    static void shader() throws Exception {
        run(() -> { mc.options.renderDistance().set(4); mc.options.broadcastOptions(); }); Vista.at(8.5, 130, 8.5, 45, 25); Light.shaders(false);
        for (int t = 0; t < 10; t++) { sleep(10000); log("MAP " + state() + "; " + inSave(world().resolve("region"))); }
        com.mojang.blaze3d.platform.NativeImage[] p = new com.mojang.blaze3d.platform.NativeImage[2];
        for (int i = 0; i < 2; i++) {
            Light.shaders(i == 1); sleep(4000); run(() -> { mc.options.hideGui = false; mc.getToasts().clear(); }); sleep(1500); shot("mini_" + (i == 1 ? "shader" : "plain"));
            run(() -> mc.setScreen(new dev.diorama.MapScreen())); sleep(3000); zoom(4); sleep(5000); shot("map_" + (i == 1 ? "shader" : "plain")); int k = i; run(() -> p[k] = net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())); close();
        }
        long sum = 0; int far = 0, all = 0;
        for (int y = 60; y < p[0].getHeight() - 60; y++) for (int x = 0; x < p[0].getWidth(); x++) { int a = p[0].getPixelRGBA(x, y), b = p[1].getPixelRGBA(x, y), e = 0; if (cloud(p[0], x, y) || cloud(p[1], x, y)) continue; /* the map still grows between the two */ for (int c = 0; c < 24; c += 8) e = Math.max(e, Math.abs((a >> c & 255) - (b >> c & 255))); sum += e; all++; if (e > 40) far++; }
        check("the map looks the same with the shader pack: %.2f of 255 apart on average, %.2f %% of the pixels clearly".formatted(sum / (double) all, 100.0 * far / all), all > 100000 && far < all / 200);
        Light.shaders(false);
    }
}
