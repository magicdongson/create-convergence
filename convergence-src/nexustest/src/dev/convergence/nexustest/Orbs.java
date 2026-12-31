package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Which particles are in the air in snowy weather, and which of them hang there: a count of every particle near the player by class and picture, with its speed. */
final class Orbs {
    private static BlockPos o;
    static Field field(Class<?> c, String n) { try { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; } catch (NoSuchFieldException e) { throw new RuntimeException(e); } }
    static final Field ALL = field(ParticleEngine.class, "particles"), X = field(Particle.class, "x"), Y = field(Particle.class, "y"), Z = field(Particle.class, "z"), LIFE = field(Particle.class, "lifetime"),
            ALPHA = field(Particle.class, "alpha"), SPRITE = field(TextureSheetParticle.class, "sprite"), GROUND = field(Particle.class, "onGround");
    static double get(Field f, Particle p) { try { return ((Number) f.get(p)).doubleValue(); } catch (IllegalAccessException e) { throw new RuntimeException(e); } }

    @SuppressWarnings("unchecked") static Map<Particle, double[]> now() {
        return client(() -> {
            var out = new IdentityHashMap<Particle, double[]>();
            try { for (var q : ((Map<?, Queue<Particle>>) ALL.get(mc.particleEngine)).values()) for (Particle p : q) if (p.isAlive()) out.put(p, new double[] {get(X, p), get(Y, p), get(Z, p)}); }
            catch (IllegalAccessException e) { throw new RuntimeException(e); }
            return out;
        });
    }
    static String name(Particle p) {
        String s = p.getClass().getName().replaceAll("^.*\\.([a-z_0-9]+)\\.[a-z.]*([A-Z])", "$1:$2");
        try { if (p instanceof TextureSheetParticle t && SPRITE.get(t) instanceof net.minecraft.client.renderer.texture.TextureAtlasSprite q) s += " " + q.contents().name(); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
        return s.replaceAll("_?\\d+$", "");
    }

    /** seen, in open air, slow ones, sum of speed, sum of fall, sum of size, sum of alpha, sum of life */
    static TreeMap<String, double[]> census(int seconds) {
        var out = new TreeMap<String, double[]>();
        for (int i = 0; i < seconds; i++) {
            var a = now(); sleep(500); var b = now(); sleep(500);
            run(() -> {
                for (var e : b.entrySet()) {
                    double[] was = a.get(e.getKey()), is = e.getValue();
                    if (was == null) continue;
                    double dx = is[0] - was[0], dy = is[1] - was[1], dz = is[2] - was[2], v = Math.sqrt(dx * dx + dy * dy + dz * dz) * 2;
                    double[] r = out.computeIfAbsent(name(e.getKey()), k -> new double[8]);
                    r[0]++;
                    boolean air = !(boolean) (Boolean) bool(e.getKey());
                    if (air) r[1]++;
                    if (air && v < .35 && mc.level.getBlockState(BlockPos.containing(is[0], is[1] - .2, is[2])).isAir()) r[2]++;  // lying on the ground is no hanging
                    r[3] += v; r[4] += dy * 2; r[5] += e.getKey() instanceof SingleQuadParticle q ? q.getQuadSize(0) : 0; r[6] += get(ALPHA, e.getKey()); r[7] += get(LIFE, e.getKey());
                }
            });
        }
        return out;
    }
    private static Object bool(Particle p) { try { return GROUND.get(p); } catch (IllegalAccessException e) { throw new RuntimeException(e); } }

    static void table(String when, Map<String, double[]> t, int seconds) {
        t.entrySet().stream().sorted((x, y) -> Double.compare(y.getValue()[0], x.getValue()[0])).limit(22).forEach(e -> { double[] r = e.getValue(); double n = r[0];
            log("ORB %-9s %-70s at once %6.1f  hanging %3.0f%%  speed %5.2f  fall %6.2f  size %.3f  alpha %.2f  life %4.0f".formatted(when, e.getKey(), n / seconds, 100 * r[2] / n, r[3] / n, r[4] / n, r[5] / n, r[6] / n, r[7] / n)); });
    }

    static void ground() {
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent(); p.getAbilities().flying = false; p.onUpdateAbilities();
            var l = p.serverLevel(); var r = l.getGameRules();
            r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT).set(1 << 24, p.server); r.getRule(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT).set(1, p.server);
            l.setDayTime(3000); o = Hidden.o = p.blockPosition();
            for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) {
                int rise = (int) (3 * Math.max(0, Math.sin((x + 60) / 9.0) + Math.cos(z / 11.0)) * Math.min(1, Math.max(0, (Math.hypot(x, z) - 10) / 14)));
                for (int y = -1; y < rise; y++) l.setBlock(o.offset(x, y, z), y == rise - 1 ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), 2);
                l.setBlock(o.offset(x, rise, z), Blocks.SNOW.defaultBlockState(), 2);
            }
        });
        run(() -> { mc.options.renderDistance().set(8); mc.options.hideGui = true; mc.getWindow().setWindowed(1280, 720); mc.options.particles().set(net.minecraft.client.ParticleStatus.ALL); });
        for (int x = -64; x < 64; x += 32) for (int z = -64; z < 64; z += 32) Looks.cmd("fillbiome %d %d %d %d %d %d minecraft:snowy_plains".formatted(o.getX() + x, o.getY() - 4, o.getZ() + z, o.getX() + x + 31, o.getY() + 60, o.getZ() + z + 31));
        srv(p -> { for (int i = 0; i < 14; i++) { BlockPos t = o.offset(-18 + i * 7 % 37, 0, 9 + i * 5 % 17); for (int y = 0; y < 6; y++) p.serverLevel().setBlock(t.above(y), Blocks.SPRUCE_LOG.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(t.offset(-2, 3, -2), t.offset(2, 7, 2))) if (p.serverLevel().getBlockState(b).isAir()) p.serverLevel().setBlock(b, Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 2); } });
        Looks.cmd("tp @s %d %d %d 0 2".formatted(o.getX(), o.getY() + 1, o.getZ()));
    }

    static void main() {
        create(); close(); ground(); Light.shaders(false); sleep(3000);
        String[] kinds = System.getProperty("nexustest.part", "").isEmpty() ? new String[] {"clear", "snow", "blizzard", "squall", "deep_freeze", "fog"} : System.getProperty("nexustest.part").split(",");
        for (String w : kinds) {
            Looks.cmd("atmospherics weather " + w + " 900 world"); sleep(9000);
            var seen = census(8); table(w, seen, 8); shot("orbs_" + w + "_p");
            // plants, twigs and snow on leaves are particles too, but stand on blocks and never end; mist is a bank of fog
            double still = seen.entrySet().stream().filter(e -> !e.getKey().matches(".*(LeafSnow|Tuft|Twig|GroundBit|Mist|Steam).*") && true).mapToDouble(e -> e.getValue()[2] / 8).sum();
            double falling = seen.entrySet().stream().filter(e -> e.getKey().matches(".*flake.*|.*Snowflake.*")).mapToDouble(e -> e.getValue()[0] / 8).sum();
            check("%s: %.1f specks hang in the air, %.0f flakes fall".formatted(w, still, falling), still < 3 && (w.matches("clear|fog|ice_storm") || falling > 20));
        }
        if (Light.SHADERS) { Light.shaders(true); for (String w : kinds) { Looks.cmd("atmospherics weather " + w + " 900 world"); sleep(9000); shot("orbs_" + w + "_s"); } }
        check("counted", true);
    }
    private Orbs() {}
}
