package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.io.File;

/** Faintly glowing ores in a dark room: does their light stay the same from frame to frame, with a still and with a turning camera? */
final class OreStill {
    private static final String[] ORES = {"iron_ore", "gold_ore", "copper_ore", "redstone_ore", "lapis_ore", "diamond_ore", "emerald_ore", "deepslate_iron_ore", "deepslate_diamond_ore", "coal_ore"};
    private static final int FRAMES = 40;
    private static BlockPos o;

    /** Mean red, green and blue of the middle of the ore's face. */
    private static double[] mean(NativeImage i, int k) {
        var c = mc.gameRenderer.getMainCamera();
        var v = new org.joml.Vector3f((float) (o.getX() + k % 5 - 1.5 - c.getPosition().x), (float) (o.getY() + 1.5 + k / 5 - c.getPosition().y), (float) (o.getZ() + 3 - c.getPosition().z));
        v.rotate(c.rotation().conjugate(new org.joml.Quaternionf()));
        double f = i.getHeight() / 2.0 / Math.tan(Math.toRadians(mc.options.fov().get()) / 2);
        int px = (int) (i.getWidth() / 2.0 + v.x / -v.z * f), py = (int) (i.getHeight() / 2.0 - v.y / -v.z * f), r = (int) (f / -v.z * .4), n = 0;
        double[] out = new double[3];
        for (int x = px - r; x < px + r; x++) for (int y = py - r; y < py + r; y++) if (x >= 0 && y >= 0 && x < i.getWidth() && y < i.getHeight()) { int q = i.getPixelRGBA(x, y); for (int a = 0; a < 3; a++) out[a] += q >> 8 * a & 255; n++; }
        for (int a = 0; a < 3; a++) out[a] /= Math.max(n, 1);
        return out;
    }

    /** The largest step of an ore's mean colour between two pictures, 0 to 255. */
    private static double steps(String name, float turn) {
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + 1, o.getY() + .2, o.getZ() - 1.5, turn == 0 ? 0 : -12, 0));
        sleep(6000);
        double[][] last = new double[ORES.length][]; double[] most = new double[ORES.length];
        for (int f = 0; f < FRAMES; f++) {
            int n = f;
            run(() -> {
                try (NativeImage i = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
                    for (int k = 0; k < ORES.length; k++) {
                        double[] m = mean(i, k);
                        if (last[k] != null) for (int a = 0; a < 3; a++) most[k] = Math.max(most[k], Math.abs(m[a] - last[k][a]));
                        last[k] = m;
                    }
                    if (n == FRAMES / 2 || n == FRAMES / 2 + 1) i.writeToFile(new File(mc.gameDirectory, "screenshots/" + name + "_" + n % 2 + ".png"));
                } catch (java.io.IOException e) { throw new RuntimeException(e); }
                if (turn != 0) { mc.player.setYRot(mc.player.getYRot() + turn); mc.player.yRotO = mc.player.getYRot(); }
            });
            sleep(40);
        }
        double all = 0;
        StringBuilder s = new StringBuilder();
        for (int k = 0; k < ORES.length; k++) { all = Math.max(all, most[k]); s.append(" %s %.1f (%.0f %.0f %.0f)".formatted(ORES[k], most[k], last[k][0], last[k][1], last[k][2])); }
        log(name + ": largest step" + s);
        return all;
    }

    static void main() throws Exception {
        new File(mc.gameDirectory, "screenshots").mkdirs();
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent();
            p.getAbilities().flying = true; p.onUpdateAbilities();
            var l = p.serverLevel(); l.setDayTime(18000); l.setWeatherParameters(24000, 0, false, false);
            var r = l.getGameRules(); r.getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-6, -1, -5), o.offset(8, 5, 4))) {
                BlockPos d = b.subtract(o);
                l.setBlock(b, (d.getX() == -6 || d.getX() == 8 || d.getY() == -1 || d.getY() == 5 || d.getZ() == -5 || d.getZ() >= 3 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            }
        });
        for (int k = 0; k < ORES.length; k++) { var b = Light.state("minecraft:" + ORES[k]); int n = k; srv(p -> p.serverLevel().setBlock(o.offset(n % 5 - 2, 1 + n / 5, 3), b, 3)); }
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); mc.options.fov().set(70); });
        double still = steps("ore_still", 0), turning = steps("ore_turning", .5F);
        check("ores do not flicker for a still camera: %.1f".formatted(still), still < 4);
        check("ores do not flicker while the camera turns: %.1f".formatted(turning), turning < 8);
        run(() -> mc.options.hideGui = false);
    }
}
