package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector4f;

/** Weather over land of nine shapes (is any of it in the ground, under water or deep in a cave?), at three render distances, over time,
 *  while walking into a porch and out again, and on a trip to the Nether and the End. */
final class Lands {
    static final String[] KINDS = {"field", "mountain", "hills", "valley", "forest", "overhang", "cave", "water", "snow", "modded"};
    static final int GAP = 64;
    static BlockPos at(int k) { return Shelter.o.offset(k * GAP, 0, 0); }

    /** How high the land is above the flat world, x and z from the middle. */
    static int rise(String kind, int x, int z) {
        double far = Math.hypot(x, z);
        return switch (kind) {
            case "mountain" -> (int) Math.max(0, 26 - 1.3 * far);
            case "hills" -> (int) Math.max(0, (3 + 3 * Math.sin(x / 4.0) * Math.cos(z / 5.0)) * Mth.clamp((26 - far) / 6, 0, 1));
            case "valley" -> (int) (Mth.clamp((Math.abs(x) - 4) * 1.5, 0, 18) * Mth.clamp((27 - Math.abs(x)) / 5.0, 0, 1) * Mth.clamp((26 - Math.abs(z)) / 6.0, 0, 1));
            case "cave" -> Math.abs(x) < 14 && z > -12 && z < 16 ? 10 : 0;
            case "modded" -> (int) Math.max(0, 9 - far / 2.2);
            default -> 0;
        };
    }

    static void build() {
        srv(p -> {
            var l = p.serverLevel(); BlockState stone = Blocks.STONE.defaultBlockState();
            for (int k = 1; k < KINDS.length; k++) {
                String kind = KINDS[k]; BlockPos c = at(k);
                BlockState top = switch (kind) { case "snow" -> Blocks.SNOW_BLOCK.defaultBlockState(); case "modded" -> BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:limestone")).defaultBlockState(); case "cave", "mountain" -> stone; default -> Blocks.GRASS_BLOCK.defaultBlockState(); };
                for (int x = -28; x <= 28; x++) for (int z = -28; z <= 28; z++) {
                    int h = rise(kind, x, z);
                    for (int y = -1; y < h; y++) if (!(kind.equals("cave") && Math.abs(x) <= 1 && y >= 0 && y < 3 && z < 13)) l.setBlock(c.offset(x, y, z), top, 2);
                    if (h == 0 && (kind.equals("snow") || kind.equals("modded"))) l.setBlock(c.offset(x, -1, z), top, 2);
                    if (kind.equals("overhang") && Math.abs(x) <= 9) { if (z == 9) for (int y = 0; y < 7; y++) l.setBlock(c.offset(x, y, z), stone, 2); if (z >= -4 && z <= 9) l.setBlock(c.offset(x, 6, z), stone, 2); }
                    if (kind.equals("water") && Math.hypot(x, z) < 14) l.setBlock(c.offset(x, -1, z), Blocks.WATER.defaultBlockState(), 2);
                    if (kind.equals("forest") && Math.abs(x) < 21 && Math.abs(z) < 21) {
                        if (Math.floorMod(x, 5) == 2 && Math.floorMod(z, 5) == 2) for (int y = 0; y < 6; y++) l.setBlock(c.offset(x, y, z), Blocks.OAK_LOG.defaultBlockState(), 2);
                        else if (Math.floorMod(x * 7 + z * 3, 11) != 0) l.setBlock(c.offset(x, 5, z), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), 2);
                    }
                }
            }
        });
    }

    /** All in the air near the player; those in full blocks; those under water; those more than 5 blocks inside the cave or the overhang. Farthest from the camera. */
    static double[] look(int k, int times) {
        double[] r = new double[5]; BlockPos c = at(k); String kind = KINDS[k];
        for (int i = 0; i < times; i++) {
            sleep(400); var now = Orbs.now();
            run(() -> { var eye = mc.gameRenderer.getMainCamera().getPosition(); now.forEach((q, w) -> {
                if (!q.getClass().getName().matches(Shelter.WEATHER)) return;
                r[0]++; BlockPos b = BlockPos.containing(w[0], w[1], w[2]); var s = mc.level.getBlockState(b);
                if (s.isCollisionShapeFullBlock(mc.level, b) && w[1] - b.getY() < .8) r[1]++;
                if (!s.getFluidState().isEmpty() && w[1] - b.getY() < .6) r[2]++;
                double x = w[0] - c.getX() - .5, y = w[1] - c.getY(), z = w[2] - c.getZ();
                if (kind.equals("cave") && Math.abs(x) < 1.5 && y > 0 && y < 3 && z > -6 && z < 13 || kind.equals("overhang") && Math.abs(x) < 4 && y > 0 && y < 6 && z > 2 && z < 9) r[3]++;
                r[4] = Math.max(r[4], Math.sqrt((w[0] - eye.x) * (w[0] - eye.x) + (w[2] - eye.z) * (w[2] - eye.z)));
            }); });
        }
        for (int i = 0; i < 4; i++) r[i] /= times;
        return r;
    }
    static void go(BlockPos b, int turn) { Looks.cmd("tp @s %d %d %d %d 0".formatted(b.getX(), b.getY(), b.getZ(), turn)); }
    static void weather(String w) { Looks.cmd("atmospherics weather reset world"); Looks.cmd("atmospherics weather " + w + " 1200 world"); sleep(8000); float wet = client(() -> mc.level.getRainLevel(1)); check(w + " has come, rain %.2f".formatted(wet), wet > .5); }

    static void main() {
        // --part land, far or walk: together they take longer than a run may
        String part = System.getProperty("nexustest.part", "land");
        Shelter.begin(); Light.shaders(false);
        for (int k = 0; k < KINDS.length; k++) { go(at(k), 0); sleep(700); }
        if (part.equals("walk")) { build(); weather("monsoon"); trip(); Looks.cmd("tp @s %d %d %d".formatted(at(0).getX(), at(0).getY() + 20, at(0).getZ() + 900)); sleep(6000); go(at(5), 0); sleep(6000); walk(); return; }
        if (part.equals("far")) { far(); return; }
        for (String[] w : new String[][] {{"minecraft:plains", "monsoon"}, {"minecraft:snowy_plains", "blizzard"}}) {
            for (int k = 0; k < KINDS.length; k++) { BlockPos c = at(k); go(c.above(k == 1 ? 27 : 0), 0); sleep(900); Looks.cmd("fillbiome %d %d %d %d %d %d %s".formatted(c.getX() - 32, c.getY() - 4, c.getZ() - 32, c.getX() + 31, c.getY() + 40, c.getZ() + 31, w[0])); if (k == 9 && w[1].equals("monsoon")) build(); }
            weather(w[1]);
            for (int k = 0; k < KINDS.length; k++) {
                go(at(k).offset(0, switch (KINDS[k]) { case "mountain" -> 26; case "modded" -> 9; case "hills" -> 7; default -> 0; }, KINDS[k].equals("overhang") ? 4 : 0), KINDS[k].equals("mountain") ? 0 : 180); sleep(5000);
                double[] r = look(k, 10); shot("land_" + w[1] + "_" + KINDS[k]);
                String s = "%s, %s: %.1f in the air, %.1f in the ground, %.1f under water, %.1f deep inside, farthest %.0f blocks".formatted(w[1], KINDS[k], r[0], r[1], r[2], r[3], r[4]); log("LAND " + s);
                check(s, r[0] > (KINDS[k].equals("cave") ? 0 : 3) && r[1] <= r[0] * .03 && r[2] <= r[0] * .03 && r[3] < .3);
            }
        }
    }

    private static void far() {
        weather("monsoon");
        for (int far : new int[] {4, 8, 14}) {
            run(() -> mc.options.renderDistance().set(far)); go(at(0), 180); sleep(8000); double[] a = look(0, 10); sleep(20000); double[] b = look(0, 10); shot("land_far_" + far);
            check("render distance %d: %.0f at once, %.0f after 20 seconds, farthest %.0f and %.0f blocks".formatted(far, a[0], b[0], a[4], b[4]), a[0] > 5 && b[0] < a[0] * 1.6 + 20 && Math.max(a[4], b[4]) <= far * 16 + 16);
        }
        run(() -> mc.options.renderDistance().set(8));
        // how old they get, against the age they were given
        int[] old = new int[2]; run(() -> Orbs.now().forEach((q, w) -> { if (q.getClass().getName().matches(Shelter.WEATHER)) { old[0]++; if (Orbs.get(Orbs.field(net.minecraft.client.particle.Particle.class, "age"), q) > Orbs.get(Orbs.LIFE, q) + 1) old[1]++; } }));
        check("%d of %d are older than their time".formatted(old[1], old[0]), old[0] > 0 && old[1] == 0);
        // a leap of 400 blocks: nothing comes along, nothing of the old place is left in view
        go(at(6), 180); sleep(12000); double[] leap = look(6, 1); check("after a leap: farthest %.0f blocks".formatted(leap[4]), leap[4] < 144);
    }

    /** Out of the rain, under the overhang to its wall, and back: how much the clear air under a roof changes in a tenth of a second. */
    private static void walk() {
        BlockPos c = at(5); double most = 0, low = 99, high = 0; float before = -1;
        for (int i = 0; i <= 240; i++) {
            double z = i <= 120 ? -12 + i * 20 / 120.0 : 8 - (i - 120) * 20 / 120.0;
            run(() -> { mc.player.setPos(c.getX() + .5, c.getY(), c.getZ() + z); mc.player.xo = mc.player.xOld = c.getX() + .5; });
            sleep(100);
            float now = air();
            if (before >= 0) most = Math.max(most, Math.abs(now - before)); before = now; low = Math.min(low, now); high = Math.max(high, now);
            if (i % 40 == 0) shot("walk_" + i);
        }
        check("walking under a roof and out: clear air from %.1f to %.1f blocks, at most %.1f in a step".formatted(low, high, most), high - low > 6 && most < 3.5);
    }

    /** Blocks of air without haze around the camera. */
    static float air() { return client(() -> { try { return ((Vector4f) Class.forName("dev.convergence.shaderfixes.PackWeather").getMethod("air").invoke(null)).x; } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }

    private static void trip() {
        go(at(0), 180); sleep(5000); double home = look(0, 5)[0];
        for (String d : new String[] {"the_nether", "the_end"}) {
            Looks.cmd("execute in minecraft:" + d + " run tp @s 0 100 0"); sleep(8000); arrive();
            var t = new TreeMap<String, Integer>(); var now = Orbs.now(); run(() -> now.keySet().forEach(q -> { if (q.getClass().getName().matches(Shelter.WEATHER)) t.merge(Orbs.name(q), 1, Integer::sum); }));
            shot("trip_" + d); String wet = t.keySet().stream().filter(n -> n.matches("(?i).*(rain|flake|hail|splash).*")).toList().toString();
            check(d + ": no rain or snow there, seen " + t, client(() -> mc.level.dimension().location().getPath().equals(d)) && wet.equals("[]"));
            Looks.cmd("execute in minecraft:overworld run tp @s %d %d %d 180 0".formatted(at(0).getX(), at(0).getY(), at(0).getZ())); sleep(9000);
            double back = look(0, 5)[0]; shot("trip_back_" + d);
            check("back from %s: %.0f in the air, %.0f before".formatted(d, back, home), client(() -> mc.level.dimension() == Level.OVERWORLD) && back > home * .4 && back < home * 2.5);
        }
    }
    /** The picture of loading land is over. */
    static void arrive() { for (int i = 0; i < 60 && client(() -> mc.screen != null); i++) sleep(1000); sleep(3000); }
    private Lands() {}
}
