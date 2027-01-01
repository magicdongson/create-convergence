package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

/** Voxy SeedGen on a server that shares its seed: srv.sh NAME B5Share 8 --all --user Guest --server /t/server5 --own-server --level-type wover:normal --jar voxyseedgen-server.json */
final class B5Share {
    static void main() throws Exception {
        hear("hosting");
        connect("joined the dedicated server");
        console("op Guest", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "weather clear 1000000", "gamemode spectator Guest", "tp Guest 0.5 190 0.5 45 18"); sleep(3000); close(); Light.shaders(false);
        if (System.getProperty("nexustest.part", "").equals("reload")) {  // change the view distance again and again while the far land comes
            long end = System.currentTimeMillis() + 240000; int n = 0;
            while (System.currentTimeMillis() < end) { int d = 5 + n % 3; run(() -> { mc.options.renderDistance().set(d); mc.options.broadcastOptions(); }); n++; if (n % 20 == 0) { int x = n * 60; console("tp Guest " + x + ".5 190 0.5 45 18"); log("RELOAD " + n); } sleep(700 + n % 7 * 150); }
            check("the view distance was changed " + n + " times without a stop", true); return;
        }
        run(() -> { mc.options.renderDistance().set(6); mc.options.broadcastOptions(); }); sleep(3000);
        for (int t = 1; t <= 4; t++) {
            sleep(10000); run(() -> mc.player.connection.sendCommand("voxyseedgen status")); sleep(500);
            log("SHARE " + t * 10 + " s " + B5Hunt.chat().stream().limit(6).toList());
        }
        check("the far land of the server is drawn from its seed", B5Hunt.chat().stream().anyMatch(l -> l.matches(".*Voxy SeedGen: [\\d,]+ of [\\d,]+ chunks.*")));
        if (System.getProperty("nexustest.part", "").equals("leave")) { leave(); return; }
        run(() -> mc.options.hideGui = true); sleep(500);
        for (int yaw = 45; yaw < 360; yaw += 90) { console("tp Guest 0.5 190 0.5 " + yaw + " 15"); sleep(3000); shot("share_yaw" + yaw); }
        // the real chunks and what was drawn have to be the same land: far off, first the drawing, then the real thing in the middle of it
        for (int x : new int[]{3000}) {
            console("tp Guest " + x + ".5 230 " + x + ".5 225 35"); int n = 0;
            for (int wait : new int[]{2500, 6000, 25000}) { sleep(wait); shot("share_" + x + "_" + n++); }
        }
        done();
    }
    private static void leave() throws Exception {
        // leaving must not stop the server, and the next visit gets the seed again
        disconnect(); sleep(8000);
        connect("joined again after leaving"); sleep(15000); int before = B5Hunt.chat().size(); run(() -> mc.player.connection.sendCommand("voxyseedgen status")); sleep(1500);
        check("and it is drawn again " + B5Hunt.chat().stream().limit(2).toList() + before, B5Hunt.chat().stream().limit(3).anyMatch(l -> l.contains("chunks")));
        console("execute in minecraft:the_nether run tp Guest 0.5 80 0.5"); sleep(12000); run(() -> mc.player.connection.sendCommand("voxyseedgen status")); sleep(1500); log("NETHER " + B5Hunt.chat().stream().limit(2).toList());
        disconnect(); sleep(5000);
    }
    private static void done() { check("B5Share ran", true); }
}
