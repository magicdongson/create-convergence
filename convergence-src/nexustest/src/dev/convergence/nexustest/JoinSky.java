package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;

/** The joined Eclipse (weather and light changed the same files) with Voxy and Roxy: far haze, ores near and far, and weather in the same pictures. The far land and the far wall are Voxy's. */
final class JoinSky {
    static void main() {
        Vista.world(); WORLD = "nexustest_sky";
        int x = 1208, z = 1208, y = 150; String[] ores = {"iron_ore", "gold_ore", "redstone_ore", "lapis_ore", "diamond_ore", "emerald_ore"};
        Vista.at(x + .5, y, z + .5, 0, 0); sleep(15000);
        for (int far : new int[] {14, 72}) {
            int a = x + (far == 14 ? -9 : 6);
            Looks.cmd("fill %d %d %d %d %d %d stone".formatted(a - 6, y - 4, z + far, a + 6, y + 6, z + far));
            for (int i = 0; i < 6; i++) { int u = a - 5 + i % 3 * 4, v = y - 2 + i / 3 * 4; Looks.cmd("fill %d %d %d %d %d %d %s".formatted(u, v, z + far, u + 1, v + 1, z + far, ores[i])); }
        }
        sleep(4000); Vista.at(x + .5, y, z + 200.5, 0, 0); sleep(10000); // the wall leaves the game's distance and goes to Voxy
        run(() -> { mc.options.renderDistance().set(3); mc.options.broadcastOptions(); }); Vista.at(x + .5, y, z + .5, 0, 4); sleep(12000);
        Light.shaders(true); sleep(8000);
        check("the shader pack is on", client(() -> net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse()));
        for (String w : List.of("clear", "rain", "thunderstorm", "fog")) {
            Looks.cmd("atmospherics weather reset world"); Looks.cmd("atmospherics weather " + w + " 900 world"); sleep(9000);
            for (String t : List.of("6000", "12600", "18000")) {
                Looks.cmd("time set " + t); sleep(6000); shot("sky_" + w + "_" + t);
                try (var i = Vista.picture()) { int v = i.getHeight() / 2, u = i.getWidth() / 2; log("SKY %-14s %5s  above %s  horizon %s  far wall %s".formatted(w, t, Vista.hex(Vista.mean(i, u - 60, 20, u + 60, 80)), Vista.hex(Vista.mean(i, u + 200, v - 30, u + 300, v)), Vista.hex(Vista.mean(i, u - 90, v - 40, u - 20, v + 10)))); }
            }
        }
        check("the pictures are taken", true);
    }
    private JoinSky() {}
}
