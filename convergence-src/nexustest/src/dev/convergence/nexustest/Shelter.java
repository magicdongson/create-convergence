package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Weather in buildings: counts the weather's particles in the rooms of ten kinds of building, with the open field beside them as the control. */
final class Shelter {
    static final String[] KINDS = {"field", "house", "windows", "glass_roof", "framed_roof", "slab_roof", "leaf_roof", "porch", "hall", "cellar"};
    static final int HALF = 5, HIGH = 5, GAP = 40;
    /** Drops from leaves, breath and plants are no weather. */
    static final String WEATHER = "com\\.enzonic\\..*WeatherParticles\\$(?!Droplet).*|com\\.macatmovie\\..*|.*\\.(FlurryParticle|DriftParticle)";
    static BlockPos o;
    static BlockPos at(int kind) { return o.offset(kind * GAP, 0, 0); }

    static void build() {
        srv(p -> {
            var l = p.serverLevel(); BlockState wall = Blocks.SPRUCE_PLANKS.defaultBlockState(), glass = Blocks.GLASS.defaultBlockState();
            for (int k = 1; k < KINDS.length; k++) {
                BlockPos c = at(k); String kind = KINDS[k];
                for (int x = -HALF - 1; x <= HALF + 1; x++) for (int z = -HALF - 1; z <= HALF + 1; z++) {
                    boolean side = Math.abs(x) == HALF + 1 || Math.abs(z) == HALF + 1, corner = Math.abs(x) == HALF + 1 && Math.abs(z) == HALF + 1;
                    l.setBlock(c.offset(x, -1, z), wall, 2);
                    for (int y = 0; y < HIGH; y++) {
                        BlockState s = !side || corner && false ? Blocks.AIR.defaultBlockState() : switch (kind) {
                            case "hall" -> corner ? wall : Blocks.AIR.defaultBlockState();
                            case "porch" -> z == -HALF - 1 && !corner ? Blocks.AIR.defaultBlockState() : wall;
                            case "windows" -> corner || y == 0 ? wall : glass;
                            default -> wall;
                        };
                        l.setBlock(c.offset(x, y, z), s, 2);
                    }
                    l.setBlock(c.offset(x, HIGH, z), side ? wall : switch (kind) {
                        case "glass_roof" -> glass;
                        case "slab_roof" -> Blocks.SPRUCE_SLAB.defaultBlockState();
                        case "leaf_roof" -> Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
                        default -> wall;
                    }, 2);
                }
            }
        });
        // the cellar: a room with six blocks of earth on it (the flat world has none to dig in)
        srv(p -> { BlockPos c = at(9); for (int x = -HALF - 4; x <= HALF + 4; x++) for (int z = -HALF - 4; z <= HALF + 4; z++) for (int y = 0; y < HIGH + 7; y++)
            if (y > HIGH || Math.max(Math.abs(x), Math.abs(z)) > HALF + 1) p.serverLevel().setBlock(c.offset(x, y, z), Blocks.DIRT.defaultBlockState(), 2); });
        for (int x = -HALF; x <= HALF; x++) for (int z = -HALF; z <= HALF; z++) Hidden.framed(at(4).offset(x, HIGH, z), Hidden.one("framed_cube"), "minecraft:glass");
    }

    /** Particles in the room, by class: the mean number at once. */
    static TreeMap<String, Double> inside(int kind, int times) {
        var out = new TreeMap<String, Double>(); BlockPos c = at(kind);
        for (int i = 0; i < times; i++) {
            sleep(400); var now = Orbs.now();
            run(() -> now.forEach((q, w) -> { if (Math.abs(w[0] - c.getX() - .5) < HALF && Math.abs(w[2] - c.getZ() - .5) < HALF && w[1] > c.getY() + .05 && w[1] < c.getY() + HIGH - .1) if (q.getClass().getName().matches(WEATHER)) out.merge(Orbs.name(q), 1.0 / times, Double::sum); }));
        }
        return out;
    }

    static void begin() {
        create(); close();
        srv(p -> { p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); var r = p.serverLevel().getGameRules(); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT).set(1 << 24, p.server); p.serverLevel().setDayTime(4000); o = Hidden.o = p.blockPosition(); });
        run(() -> { mc.options.renderDistance().set(8); mc.options.hideGui = true; mc.getWindow().setWindowed(1280, 720); mc.options.particles().set(net.minecraft.client.ParticleStatus.ALL); });
    }

    static void main() {
        begin();
        Light.shaders(false);
        if (System.getProperty("nexustest.part", "").equals("old")) run(() -> { try { Class.forName("dev.convergence.shaderfixes.RainRoofs").getField("on").setBoolean(null, false); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        for (String[] w : new String[][] {{"minecraft:plains", "hurricane"}, {"minecraft:snowy_plains", "blizzard"}}) {
            for (int k = 0; k < KINDS.length; k++) { BlockPos c = at(k); Looks.cmd("tp @s %d %d %d 0 0".formatted(c.getX(), o.getY(), c.getZ())); sleep(700); Looks.cmd("fillbiome %d %d %d %d %d %d %s".formatted(c.getX() - 20, o.getY() - 16, -20 + c.getZ(), c.getX() + 19, o.getY() + 40, c.getZ() + 20, w[0])); }
            if (w[1].equals("hurricane")) build();
            Looks.cmd("atmospherics weather " + w[1] + " 1200 world"); sleep(6000);
            double field = 0;
            for (int k = 0; k < KINDS.length; k++) {
                BlockPos c = at(k); Looks.cmd("tp @s %d %d %d 180 0".formatted(c.getX(), c.getY(), c.getZ() + 3)); sleep(5000);
                var t = inside(k, 10); double n = t.values().stream().mapToDouble(d -> d).sum(); if (k == 0) field = n;
                log("SHELTER %s %s: %.1f of %.1f in the open %s".formatted(w[1], KINDS[k], n, field, t));
                check(w[1] + ": the player is there", client(() -> mc.player.isAlive() && mc.player.blockPosition().closerThan(c, 12)));
                shot("shelter_" + w[1] + "_" + KINDS[k]);
                if (k == 0) check(w[1] + ": weather in the open", n > 1);
                else if (k < 7 || k == 9) check(w[1] + ": none in " + KINDS[k] + " (" + "%.1f".formatted(n) + ")", n < .3);
            }
        }
    }
    private Shelter() {}
}
