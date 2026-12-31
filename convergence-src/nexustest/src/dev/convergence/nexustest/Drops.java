package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.opengl.GL11;

/** Rain with the shader and Voxy, with a wall 14 blocks away on the right: does it fall in front of the sky too, or only before the wall? Then storms at dusk and midnight. */
final class Drops {
    private static volatile int func;
    private static void on(boolean b) { run(() -> { try { Class.forName("dev.convergence.shaderfixes.RainRoofs").getField("on").setBoolean(null, b); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }

    /** How much of the picture changes from one moment to the next: left the sky, right the wall. Clouds move too slowly to count. */
    private static float[] moves() {
        float[] r = new float[2];
        for (int i = 0; i < 6; i++) {
            float[] a = Skies.tiles(); sleep(120); float[] b = Skies.tiles();
            for (int y = 3; y < 9; y++) for (int x = 0; x < 32; x++) for (int k = 0; k < 3; k++) { int t = (y * 32 + x) * 3 + k; if (x < 12) r[0] += Math.abs(a[t] - b[t]) / (6 * 6 * 12 * 3); else if (x >= 21 && x < 28) r[1] += Math.abs(a[t] - b[t]) / (6 * 6 * 7 * 3); }
            sleep(200);
        }
        return r;
    }

    static void main() {
        Shelter.begin(); BlockPos o = Shelter.o;
        srv(p -> { for (int x = 3; x <= 13; x++) for (int y = 0; y < 14; y++) p.serverLevel().setBlock(o.offset(x, y, -14), Blocks.DEEPSLATE.defaultBlockState(), 2); });
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, e -> { if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) func = GL11.glGetInteger(GL11.GL_DEPTH_FUNC); });
        run(() -> mc.options.renderDistance().set(4)); Light.shaders(true); Looks.cmd("tp @s %d %d %d 180 -8".formatted(o.getX(), o.getY(), o.getZ())); sleep(4000);
        for (String w : new String[] {"rain", "thunderstorm"}) {
            srv(p -> p.serverLevel().setDayTime(4000)); Looks.cmd("atmospherics weather reset world"); Looks.cmd("atmospherics weather " + w + " 900 world"); sleep(12000);
            on(false); sleep(1500); float[] off = moves(); int was = func; shot("drops_" + w + "_off");
            on(true); sleep(1500); float[] now = moves(); int is = func; shot("drops_" + w + "_on");
            log("DROPS %s: depth test %d then %d (515 is right); the sky moves %.2f then %.2f, the wall %.2f then %.2f".formatted(w, was, is, off[0], now[0], off[1], now[1]));
            check(w + " is drawn with the right depth test (%d)".formatted(is), is == GL11.GL_LEQUAL);
            for (int t : new int[] {12600, 18000}) {
                srv(p -> p.serverLevel().setDayTime(t)); sleep(9000); shot("drops_" + w + "_" + t); float[] m = Skies.tiles(); float sum = 0; for (float f : m) sum += f / m.length;
                log("DROPS %s at %d: mean light %.1f of 255".formatted(w, t, sum)); if (t == 18000) check(w + " at midnight is not black (%.1f)".formatted(sum), sum > 6);
            }
        }
        srv(p -> p.serverLevel().setDayTime(12600)); Looks.cmd("atmospherics weather fog 900 world"); sleep(12000); shot("drops_fog_12600");
    }
    private Drops() {}
}
