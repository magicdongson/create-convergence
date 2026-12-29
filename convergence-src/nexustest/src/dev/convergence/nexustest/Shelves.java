package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Small furniture beside full blocks of the same wood, in sun, in shade and in a lit room, with and without shaders.
 *  A thing that is far darker than the wood beside it only with shaders has a wrong shadow. */
final class Shelves {
    private static BlockPos o;
    private static void put(int x, int y, int z, String s) { var b = Light.state(s); srv(p -> p.serverLevel().setBlock(o.offset(x, y, z), b, 2 | 16)); }
    private static void look(double x, double y, double z, float yaw, float pitch) {
        srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch); });
        sleep(5000);
    }
    /** Mean brightness, 0 to 255, of a square of 14 pixels around a point of the world. */
    private static double bright(NativeImage i, double x, double y, double z) {
        var c = mc.gameRenderer.getMainCamera();
        var v = new org.joml.Vector3f((float) (o.getX() + x - c.getPosition().x), (float) (o.getY() + y - c.getPosition().y), (float) (o.getZ() + z - c.getPosition().z));
        v.rotate(c.rotation().conjugate(new org.joml.Quaternionf()));
        double f = i.getHeight() / 2.0 / Math.tan(Math.toRadians(mc.options.fov().get()) / 2);
        int px = (int) (i.getWidth() / 2.0 + v.x / -v.z * f), py = (int) (i.getHeight() / 2.0 - v.y / -v.z * f);
        long n = 0; int k = 0;
        for (int a = -7; a < 7; a++) for (int b = -7; b < 7; b++) if (px + a >= 0 && py + b >= 0 && px + a < i.getWidth() && py + b < i.getHeight()) { int q = i.getPixelRGBA(px + a, py + b); n += (q & 255) + (q >> 8 & 255) + (q >> 16 & 255); k += 3; }
        return k == 0 ? -1 : n / (double) k;
    }
    private static double[] measure(String name, double[]... at) {
        shot(name);
        double[] out = new double[at.length];
        run(() -> { try (NativeImage i = Screenshot.takeScreenshot(mc.getMainRenderTarget())) { for (int k = 0; k < at.length; k++) out[k] = bright(i, at[k][0], at[k][1], at[k][2]); } });
        log(name + " " + java.util.Arrays.toString(out));
        return out;
    }

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent();
            var l = p.serverLevel(); l.setDayTime(3500); l.setWeatherParameters(24000, 0, false, false);
            var r = l.getGameRules(); r.getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 12, 14))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, -1, 14))) l.setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-6, 0, 0), o.offset(6, 4, 0))) l.setBlock(b, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
            // a room on the far side of the wall, open to the north end only through a door
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-6, 0, 0), o.offset(6, 4, 7))) if (b.getX() == o.getX() - 6 || b.getX() == o.getX() + 6 || b.getZ() == o.getZ() + 7 || b.getY() == o.getY() + 4) l.setBlock(b, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
        });
        // north side of the wall (z = -1) and the inside (z = 1): shelf, slab, board on a block, stripped log
        for (int side : new int[]{-1, 1}) {
            String f = side < 0 ? "north" : "south";
            put(-3, 1, side, "backpacked:spruce_backpack_shelf[facing=" + f + "]");
            put(-1, 1, side, "minecraft:spruce_trapdoor[half=top,facing=" + f + "]");
            put(1, 0, side, "minecraft:spruce_planks"); put(1, 1, side, "kaleidoscope_cookery:chopping_board");
            put(3, 0, side, "minecraft:spruce_planks"); put(3, 1, side, "farmersdelight:cutting_board");
            put(4, 0, side, "minecraft:spruce_planks"); put(4, 1, side, "minecraft:oak_pressure_plate");
            put(5, 1, side, "minecraft:spruce_log[axis=z]");
        }
        put(0, 2, 3, "minecraft:lantern");
        // the east wall outside is in the sun
        put(7, 1, 2, "backpacked:spruce_backpack_shelf[facing=east]"); put(7, 1, 4, "minecraft:spruce_log[axis=x]");
        run(() -> { mc.options.hideGui = true; mc.options.fov().set(70); mc.options.bobView().set(false); mc.getToasts().clear(); });
        String[] names = {"shelf", "trapdoor", "chopping board", "cutting board"};
        double[][] room = new double[2][];
        for (boolean on : new boolean[]{false, true}) {
            Light.shaders(on);
            String e = on ? "_shader" : "_plain";
            look(1, .4, -3.6, 0, 12);
            measure("shelves_shade" + e, new double[]{-2.5, 1.3, -.4}, new double[]{-.5, 1.9, -.4}, new double[]{1.5, 1.1, -.5}, new double[]{3.5, 1.05, -.5}, new double[]{4.5, 1.05, -.5}, new double[]{5.5, 1.5, -1});
            look(0, .4, 5.2, 180, 12);
            room[on ? 1 : 0] = measure("shelves_room" + e, new double[]{-2.5, 1.3, 1.4}, new double[]{-.5, 1.9, 1.4}, new double[]{1.5, 1.1, 1.5}, new double[]{3.5, 1.05, 1.5}, new double[]{4.5, 1.05, 1.5}, new double[]{5.5, 1.5, 2});
            look(10.5, .6, 3, 90, 12);
            measure("shelves_sun" + e, new double[]{7.5, 1.3, 2.5}, new double[]{8, 1.5, 4.5});
            look(-2.5, .2, -2.2, 0, 10);
            shot("shelf_near" + e);
            look(1.5, .8, -1.9, 0, 40);
            shot("board_near" + e);
        }
        // shaders make the lantern room brighter; a thing that stays as dark as without them sits in its own black shadow
        for (int k = 0; k < names.length; k++) check(names[k] + " in the lantern room: %.0f plain, %.0f with shaders".formatted(room[0][k], room[1][k]), room[1][k] > room[0][k] * 1.2);
    }
}
