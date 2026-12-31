package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.TreeMap;
import net.minecraft.core.BlockPos;

/** The weather work in one go, short enough for the whole pack: kinds of weather in the open and from a room with a roof of framed glass, and a trip to the Nether and back. */
final class Weathers {
    static void main() {
        Shelter.begin(); Shelter.build(); BlockPos field = Shelter.at(0), room = Shelter.at(4), windows = Shelter.at(2);
        Looks.cmd("tp @s %d %d %d".formatted(field.getX(), field.getY() + 20, field.getZ() + 900)); sleep(5000);  // what lies there comes from the server again
        Light.shaders(Light.SHADERS); sleep(4000);
        for (String[] w : new String[][] {{"minecraft:plains", "clear"}, {"minecraft:plains", "thunderstorm"}, {"minecraft:plains", "fog"}, {"minecraft:snowy_plains", "blizzard"}, {"minecraft:desert", "sandstorm"}}) {
            for (int k : new int[] {0, 2, 4}) { BlockPos c = Shelter.at(k); Looks.cmd("tp @s %d %d %d 180 0".formatted(c.getX(), c.getY(), c.getZ() + 3)); sleep(700); Looks.cmd("fillbiome %d %d %d %d %d %d %s".formatted(c.getX() - 20, c.getY() - 4, c.getZ() - 20, c.getX() + 19, c.getY() + 40, c.getZ() + 20, w[0])); }
            srv(p -> p.serverLevel().setDayTime(4000));
            Looks.cmd("atmospherics weather reset world"); Looks.cmd("atmospherics weather " + w[1] + " 900 world"); sleep(2000);
            for (int k : new int[] {0, 2, 4}) {
                BlockPos c = Shelter.at(k); Looks.cmd("tp @s %d %d %d 180 0".formatted(c.getX(), c.getY(), c.getZ() + 3)); sleep(6000);
                TreeMap<String, Double> in = Shelter.inside(k, 6); double n = in.values().stream().mapToDouble(d -> d).sum();
                shot("whole_" + w[1] + "_" + Shelter.KINDS[k]); log("WHOLE %s %s: %.1f %s, %d frames a second".formatted(w[1], Shelter.KINDS[k], n, in, client(mc::getFps)));
                if (k > 0) { float air = Lands.air(); check(w[1] + ": %.1f blocks without haze in ".formatted(air) + Shelter.KINDS[k], air > 12); }
                if (k > 0) check(w[1] + ": none in " + Shelter.KINDS[k] + " (%.1f)".formatted(n), n < .3);
            }
        }
        Looks.cmd("execute in minecraft:the_nether run tp @s 0 100 0"); sleep(8000); Lands.arrive();
        check("in the Nether", client(() -> mc.level.dimension() == net.minecraft.world.level.Level.NETHER)); shot("whole_nether");
        Looks.cmd("execute in minecraft:overworld run tp @s %d %d %d 180 0".formatted(field.getX(), field.getY(), field.getZ())); sleep(12000);
        shot("whole_back"); var back = Shelter.inside(0, 6);
        check("back in the sandstorm: " + back, client(() -> mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD) && !back.isEmpty());
    }
    private Weathers() {}
}
