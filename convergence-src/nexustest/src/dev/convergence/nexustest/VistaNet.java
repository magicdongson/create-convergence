package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.diorama.share.ShareClient;

/**
 * Diorama's map on a dedicated server: does the land that was made far from every player come to the map? For run.py with --server FOLDER
 * --own-server, once without and once with --jar .../diorama-server.properties.
 */
final class VistaNet {
    static void main() {
        Lan.hear("hosting");
        Lan.connect("on the dedicated server");
        close();
        String me = client(() -> mc.player.getGameProfile().getName());
        Lan.console("op " + me, "gamemode creative " + me, "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false", "time set 5000", "tp " + me + " 8.5 130 8.5 45 25");
        run(() -> { mc.player.getAbilities().flying = true; mc.player.onUpdateAbilities(); mc.options.renderDistance().set(4); mc.options.broadcastOptions(); mc.getToasts().clear(); });
        until(ShareClient::sharing, 30000);
        log("NET " + client(() -> "sharing " + ShareClient.sharing() + ", " + ShareClient.settings()));
        var land = mc.gameDirectory.toPath().resolve("server/world/region");
        try { log("NET the server's Voxy World Gen: " + java.nio.file.Files.readString(mc.gameDirectory.toPath().resolve("server/config/voxyworldgenv2.json")).replaceAll("\\s+", " ")); } catch (java.io.IOException e) { log("NET " + e); }
        // the land is made and written by itself; Diorama asks the server for what is new only while the big map is open
        for (int t = 0; t < 12; t++) { sleep(10000); int[] n = VistaMap.drawn(24); log("NET map closed %3d s: %d of %d chunks 8 to 24 chunks away, %s; %s".formatted(10 * t + 10, n[0], n[1], VistaMap.state(), VistaMap.inSave(land))); }
        int shut = VistaMap.drawn(24)[0];
        run(() -> mc.setScreen(new dev.diorama.MapScreen())); sleep(2000);
        for (int i = 0; i < 4; i++) { run(() -> mc.screen.mouseScrolled(mc.getWindow().getGuiScaledWidth() / 2.0, mc.getWindow().getGuiScaledHeight() / 2.0, 0, -1)); sleep(400); }
        int third = -1, all = -1;
        for (int t = 0; t < 30 && all < 0; t++) { sleep(10000); int[] n = VistaMap.drawn(24); if (third < 0 && n[0] > n[1] / 3) third = 10 * t + 10; if (n[0] > n[1] * 0.97) all = 10 * t + 10; log("NET map open %3d s: %d of %d, %s".formatted(10 * t + 10, n[0], n[1], VistaMap.state())); if (t == 0 || t == 5) shot("net_map_" + (10 * t + 10)); }
        int[] n = VistaMap.drawn(24); shot("net_map"); close();
        check("the map shows land that was never near a player: %d of %d chunks, %d before the map was open, a third after %d s, all after %d s".formatted(n[0], n[1], shut, third, all), n[0] > n[1] * 0.9);
        // another dimension has its own map and no land of this one on it
        Lan.console("execute in minecraft:the_nether run tp " + me + " 8.5 90 8.5 0 20"); sleep(30000);
        int[] h = VistaMap.drawn(24); log("NET nether: %d of %d, %s".formatted(h[0], h[1], VistaMap.state()));
        run(() -> mc.setScreen(new dev.diorama.MapScreen())); sleep(4000); shot("net_nether"); close();
        Lan.disconnect(); Lan.say("left");
    }
}
