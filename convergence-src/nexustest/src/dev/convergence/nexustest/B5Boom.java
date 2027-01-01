package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

/** Brief 5: blasts whose pictures their mods forgot. Needs --packs or --jar with Convergence Fixes. */
final class B5Boom {
    static void main() {
        create(); close();
        srv(p -> { p.setInvulnerable(true); p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), 0, 0); }); run(() -> mc.options.hideGui = true); sleep(1500);
        for (String n : new String[]{"legendary_monsters:annihilation_geyser", "legendary_monsters:black_hole", "subterrous:citrine_glow"})
            for (int wait : new int[]{120, 450}) {
                srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "particle " + n + " ~ ~1.2 ~5 0.6 0.3 0.6 0 6 force")); sleep(wait);
                shot("b5_boom_" + n.replace(':', '_') + "_" + wait); sleep(1500);
            }
        check("no particle picture is missing", client(() -> {
            var atlas = (net.minecraft.client.renderer.texture.TextureAtlas) mc.getTextureManager().getTexture(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_PARTICLES);
            for (String s : new String[]{"legendary_monsters:annihilation_geyser_0", "legendary_monsters:annihilation_geyser_6", "legendary_monsters:black_hole_5", "subterrous:citrine_glow"})
                if (atlas.getSprite(net.minecraft.resources.ResourceLocation.parse(s)).contents().name().getPath().contains("missing")) { log("missing " + s); return false; }
            return true;
        }));
    }
}
