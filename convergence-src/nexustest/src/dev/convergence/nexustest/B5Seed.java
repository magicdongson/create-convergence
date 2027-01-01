package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import net.minecraft.client.Minecraft;

/** Brief 5: Voxy SeedGen beside Voxy World Gen, and Diorama's map with both. For the whole pack. */
final class B5Seed {
    static void main() throws Exception {
        run(() -> mc.createWorldOpenFlows().createFreshLevel(WORLD, new net.minecraft.world.level.LevelSettings(WORLD, net.minecraft.world.level.GameType.CREATIVE, false, net.minecraft.world.Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(), net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
            new net.minecraft.world.level.levelgen.WorldOptions(20261227L, true, false), a -> a.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen));
        inWorld("world created"); close(); Light.shaders(false); Looks.cmd("time set 5000");
        check("Voxy SeedGen is here", net.neoforged.fml.ModList.get().isLoaded("voxyseedgen"));
        check("Voxy World Gen is here", net.neoforged.fml.ModList.get().isLoaded("voxyworldgenv2"));
        run(() -> { mc.options.renderDistance().set(6); mc.options.broadcastOptions(); mc.options.hideGui = true; });
        Vista.at(8.5, 190, 8.5, 45, 18);
        for (int t = 0; t < 12; t++) {
            sleep(10000); run(() -> mc.player.connection.sendCommand("voxyseedgen status")); sleep(300); log("CHAT " + B5Hunt.chat().stream().limit(4).toList());
            if (t == 1 || t == 5 || t == 11) shot("seed_far_" + t);
            log("SEED " + (t + 1) * 10 + " s, map " + VistaMap.state() + "; " + VistaMap.inSave(VistaMap.world().resolve("region")));
        }
        run(() -> mc.player.connection.sendCommand("voxyseedgen stored")); sleep(1500); log("CHAT " + B5Hunt.chat().stream().limit(6).toList());
        int[] n = VistaMap.drawn(24);
        check("the far land still comes to Diorama's map: %d of %d chunks 8 to 24 away".formatted(n[0], n[1]), n[0] > n[1] / 3);
        for (int yaw = 135; yaw < 360; yaw += 90) { int y = yaw; Vista.at(8.5, 190, 8.5, y, 12); sleep(2500); shot("seed_far_yaw" + yaw); }
        run(() -> { mc.options.hideGui = false; mc.setScreen(new dev.diorama.MapScreen()); }); sleep(3000);
        for (int i = 0; i < 4; i++) { run(() -> mc.screen.mouseScrolled(mc.getWindow().getGuiScaledWidth() / 2.0, mc.getWindow().getGuiScaledHeight() / 2.0, 0, -1)); sleep(400); }
        sleep(4000); shot("seed_map"); close();
        // into land nobody has made yet: what SeedGen drew must give way to the real thing
        Vista.at(3008.5, 190, 8.5, 45, 18); sleep(25000); run(() -> mc.options.hideGui = true); shot("seed_moved"); run(() -> mc.player.connection.sendCommand("voxyseedgen status")); sleep(500);
        check("B5Seed ran", true);
    }
}
