package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Every kind of weather from the same spot, how much two of them differ, and whether its particles stay in the world when the player moves.
 *  --part p or s: without or with the shader pack. */
final class Skies {
    static final String[] MILD = {"clear", "breeze", "cloudy", "overcast", "windy", "gale", "drizzle", "light_rain", "rain", "storm", "thunderstorm", "monsoon", "hurricane", "squall", "fog", "mist", "hail"},
            COLD = {"clear", "snow", "blizzard", "ice_storm", "deep_freeze"}, HOT = {"clear", "heatwave", "scorcher", "sandstorm"};

    /** 32 by 18 tiles, three colours each. */
    static float[] tiles() {
        NativeImage[] shot = {null};
        run(() -> shot[0] = Screenshot.takeScreenshot(mc.getMainRenderTarget()));
        try (NativeImage i = shot[0]) {
            int w = i.getWidth(), h = i.getHeight(); float[] m = new float[32 * 18 * 3]; int[] n = new int[m.length];
            for (int y = 0; y < h; y += 2) for (int x = 0; x < w; x += 2) { int c = i.getPixelRGBA(x, y), t = (y * 18 / h * 32 + x * 32 / w) * 3; for (int k = 0; k < 3; k++) { m[t + k] += c >> 8 * k & 255; n[t + k]++; } }
            for (int k = 0; k < m.length; k++) m[k] /= n[k];
            return m;
        }
    }
    static float apart(float[] a, float[] b) { float s = 0; for (int i = 0; i < a.length; i++) s += Math.abs(a[i] - b[i]); return s / a.length; }

    /** The player jumps 3 blocks to the side: a particle bound to him goes along. Share of those that did, by class. */
    static void space(String weather) {
        var was = Orbs.now(); Vec3 from = client(() -> mc.player.position());
        run(() -> { mc.player.setPos(from.x + 3, from.y, from.z); mc.player.xo = mc.player.xOld = from.x + 3; });
        sleep(120); var is = Orbs.now();
        run(() -> mc.player.setPos(from));
        var t = new TreeMap<String, int[]>();
        run(() -> is.forEach((p, w) -> { double[] b = was.get(p); if (b == null) return; int[] r = t.computeIfAbsent(Orbs.name(p), k -> new int[2]); r[0]++; double dx = w[0] - b[0]; if (dx > 2.4 && dx < 3.6 && Math.abs(w[2] - b[2]) < .5) r[1]++; }));
        int all = t.values().stream().mapToInt(r -> r[0]).sum(), along = t.values().stream().mapToInt(r -> r[1]).sum();
        t.forEach((k, r) -> { if (r[1] * 10 > r[0]) log("SPACE %s %s: %d of %d went along".formatted(weather, k, r[1], r[0])); });
        check("%s: %d of %d particles follow the player".formatted(weather, along, all), along * 20 <= all);
    }

    /** Open land with a hill in front of us and nothing over us, in what lies on the ground of each climate. */
    static void ground(int g) {
        srv(p -> {
            var l = p.serverLevel(); BlockPos o = Hidden.o;
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-40, -1, -40), o.offset(40, 14, 40))) {
                var s = l.getBlockState(b); boolean top = l.isEmptyBlock(b.above()) || l.getBlockState(b.above()).is(Blocks.SNOW);
                if (s.is(Blocks.SNOW) && g != 1) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
                else if (g == 2 && (s.is(Blocks.SPRUCE_LOG) || s.is(Blocks.SPRUCE_LEAVES))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
                else if (top && (s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.GRASS_BLOCK)) && g != 1) l.setBlock(b, (g == 0 ? Blocks.GRASS_BLOCK : Blocks.SANDSTONE).defaultBlockState(), 2);
            }
        });
        Looks.cmd("tp @s %d %d %d 200 -6".formatted(Hidden.o.getX(), Hidden.o.getY() + 1, Hidden.o.getZ())); sleep(2000);
    }

    static void main() {
        create(); close(); Orbs.ground(); BlockPos o = Hidden.o;
        boolean s = System.getProperty("nexustest.part", "").startsWith("s"); Light.shaders(s); sleep(3000);
        String[][] all = {MILD, COLD, HOT}; String[] biomes = {"minecraft:plains", "minecraft:snowy_plains", "minecraft:desert"};
        for (int g = 0; g < 3; g++) {
            for (int x = -64; x < 64; x += 32) for (int z = -64; z < 64; z += 32) Looks.cmd("fillbiome %d %d %d %d %d %d %s".formatted(o.getX() + x, o.getY() - 4, o.getZ() + z, o.getX() + x + 31, o.getY() + 60, o.getZ() + z + 31, biomes[g]));
            ground(g); var shots = new LinkedHashMap<String, float[]>();
            String only = System.getProperty("nexustest.part", "").replaceFirst("^[ps]:?", "");  // s:storm,rain
            for (String w : all[g]) {
                if (!only.isEmpty() && !w.equals("clear") && !java.util.List.of(only.split(",")).contains(w)) continue;
                srv(p -> p.serverLevel().setDayTime(4000));
                Looks.cmd("atmospherics weather reset world"); Looks.cmd("atmospherics weather " + w + " 900 world"); sleep(8000);
                shot("sky_" + (s ? "s" : "p") + g + "_" + w); shots.put(w, tiles());
                space(w);
            }
            for (var a : shots.entrySet()) {
                String near = ""; float least = 999;
                for (var b : shots.entrySet()) if (a != b && apart(a.getValue(), b.getValue()) < least) { least = apart(a.getValue(), b.getValue()); near = b.getKey(); }
                log("SKY %s %s: %.1f from clear, most like %s (%.1f)".formatted(s ? "s" : "p", a.getKey(), apart(a.getValue(), shots.get("clear")), near, least));
            }
        }
        check("seen", true);
    }
    private Skies() {}
}
