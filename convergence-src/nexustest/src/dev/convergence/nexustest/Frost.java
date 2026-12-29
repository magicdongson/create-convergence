package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.duffopuffo.weatherglass.client.FogCover;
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
        run(() -> { FogCover.devHeld = false; mc.options.hideGui = false; });
    }
}
