package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.duffopuffo.weatherglass.client.FogCover;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import java.io.File;

/** Framed panes beside normal ones with the shader pack, in snow, rain, fog and lamp light. West half of each wall normal, east half framed. */
final class PaneWeather {
    private static BlockPos o;
    private static final String GP = "minecraft:glass_pane";

    /** @return mean colour of the left and of the right half of the window band */
    private static float[][] view(double x, double y, double z, float yaw, float pitch, String name) throws Exception {
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch));
        sleep(3500);
        NativeImage[] shot = {null};
        run(() -> shot[0] = Screenshot.takeScreenshot(mc.getMainRenderTarget()));
        NativeImage i = shot[0];
        new File(mc.gameDirectory, "screenshots").mkdirs();
        i.writeToFile(new File(mc.gameDirectory, "screenshots/" + name + ".png"));
        int w = i.getWidth(), h = i.getHeight();
        float[][] out = new float[2][3];
        for (int s = 0; s < 2; s++) {
            int n = 0;
            for (int yy = h * 40 / 100; yy < h * 60 / 100; yy++) for (int xx = 0; xx < w / 5; xx++) {
                int c = i.getPixelRGBA(s == 0 ? w / 2 - w / 20 - xx : w / 2 + w / 20 + xx, yy);
                for (int k = 0; k < 3; k++) out[s][k] += c >> 8 * k & 255;
                n++;
            }
            for (int k = 0; k < 3; k++) out[s][k] /= n;
        }
        i.close();
        return out;
    }

    private static void same(String name, float[][] m) {
        float d = 0; for (int k = 0; k < 3; k++) d = Math.max(d, Math.abs(m[0][k] - m[1][k]));
        check("%s: both halves alike, colours %.0f %.0f %.0f and %.0f %.0f %.0f".formatted(name, m[0][0], m[0][1], m[0][2], m[1][0], m[1][1], m[1][2]), d < 9);
    }

    private static void biome(String id) {
        srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withSuppressedOutput(),
            "fillbiome %d %d %d %d %d %d %s".formatted(o.getX() - 14, o.getY() - 4, o.getZ() - 14, o.getX() + 14, o.getY() + 14, o.getZ() + 14, id)));
    }
    private static void sky(int time, boolean wet) { srv(p -> { p.serverLevel().setDayTime(time); p.serverLevel().setWeatherParameters(wet ? 0 : 24000, wet ? 24000 : 0, wet, false); }); }
    private static void redraw() { run(() -> mc.levelRenderer.allChanged()); sleep(5000); }

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent();
            p.getAbilities().flying = true; p.onUpdateAbilities();
            var l = p.serverLevel(); var r = l.getGameRules();
            r.getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            r.getRule(GameRules.RULE_RANDOMTICKING).set(0, p.server); r.getRule(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT).set(0, p.server);
            Hidden.o = o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 14, 14))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, -1, 14))) l.setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                l.setBlock(o.offset(x, 5, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
                if (Math.max(Math.abs(x), Math.abs(z)) == 5) for (int y = 0; y < 5; y++) if (Math.abs(z) != 5 || y == 0 || y == 4 || Math.abs(x) == 5) l.setBlock(o.offset(x, y, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
            }
            l.setBlock(o.offset(0, 4, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        });
        biome("minecraft:snowy_plains");
        var cube = Hidden.one("framed_cube");
        // north wall: normal on the west, framed on the east. The south wall holds shapes
        for (int y = 1; y < 4; y++) for (int x = -4; x <= 4; x++) if (x < 0) Hidden.real(o.offset(x, y, -5), GP); else Hidden.framed(o.offset(x, y, -5), cube, GP);
        String[] south = {"framed_slab", "framed_stairs", "framed_slope", "framed_panel"};
        for (int i = 0; i < 4; i++) {
            Hidden.real(o.offset(-4 + 2 * i, 1, 5), GP);
            Hidden.framed(o.offset(-3 + 2 * i, 1, 5), Hidden.one(south[i]), GP);
            Hidden.real(o.offset(-4 + 2 * i, 3, 5), GP);
            Hidden.framed(o.offset(-3 + 2 * i, 3, 5), Hidden.one(new String[] {"framed_double_slab", "framed_double_stairs", "framed_double_slope", "framed_double_panel"}[i]).rotate(i == 2 ? Rotation.CLOCKWISE_90 : Rotation.NONE), "minecraft:stone_bricks", GP);
            Hidden.real(o.offset(-4 + 2 * i, 2, 5), GP); Hidden.real(o.offset(-3 + 2 * i, 2, 5), GP);
        }
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); mc.getWindow().setWindowed(1280, 720); });
        sleep(3000);
        // [view from inside looks north: the west is on the left], [from outside looks south: the west is on the right]
        run(() -> { FogCover.devHeld = true; FogCover.set(0); FilmSprites.setFrost(0); });
        sky(5000, false); redraw();
        same("day, inside", view(.5, .8, 0, 180, 0, "pw_day_in"));
        same("day, outside", view(.5, .8, -10, 0, 0, "pw_day_out"));
        view(-4, 1, -8, 40, 5, "pw_day_slant"); view(5, 1, -8, -40, 5, "pw_day_slant2");
        view(.5, .8, 0, 0, 0, "pw_day_shapes");
        sky(18000, false); sleep(1500);
        same("night, inside", view(.5, .8, 0, 180, 0, "pw_night_in"));
        same("night, outside", view(.5, .8, -10, 0, 0, "pw_night_out"));
        sky(5000, true);
        run(() -> { FogCover.set(1); FilmSprites.setFrost(1); }); redraw();
        same("frost, inside", view(.5, .8, 0, 180, 0, "pw_frost_in"));
        int faces = FogBlurRenderer.lastFaces;
        check("the fog covers framed panes too: " + faces + " faces", faces >= 27);
        same("frost, outside", view(.5, .8, -10, 0, 0, "pw_frost_out"));
        view(.5, .8, 0, 0, 0, "pw_frost_shapes"); view(-2, 2, 2.6, 0, 0, "pw_frost_shapes_near"); view(2.5, 2, 2.6, 0, 0, "pw_frost_shapes_near2");
        view(.5, .8, 10, 180, 0, "pw_frost_shapes_out");
        run(() -> { FogCover.set(0); FilmSprites.setFrost(0); }); biome("minecraft:plains"); sleep(4000); redraw();
        same("rain, inside", view(.5, .8, 0, 180, 0, "pw_rain_in"));
        same("rain, outside", view(.5, .8, -7.5, 0, 0, "pw_rain_out"));
        view(.5, .8, 7.5, 180, 0, "pw_rain_shapes");
        run(() -> { FogCover.devHeld = false; mc.options.hideGui = false; });
    }
}
