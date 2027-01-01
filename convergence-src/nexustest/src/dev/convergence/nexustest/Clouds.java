package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;

/** Clouds: whether Living Horizons still changes them, and whether Create: Atmospherics' reach out over Voxy's far land, with what they cost the card.
 *  Without the shader pack of the run and with it. --part p or s: only one of them. */
final class Clouds {
    static void main() throws Exception {
        String part = System.getProperty("nexustest.part", "");
        Vista.world(); Looks.cmd("atmospherics weather set cloudy 1 1200 world");
        Looks.cmd("time set 5000");
        // a wall in the far land, high enough to stand before the far clouds
        Vista.at(1200.5, 250, 1720.5, 0, 0); sleep(4000);
        for (int y = 60; y < 280; y += 20) Looks.cmd("fill 1180 %d 1720 1260 %d 1723 red_concrete".formatted(y, y + 19));
        sleep(6000); Vista.at(1200.5, 130, 1200.5, 0, 0); sleep(25000);
        for (boolean on : part.equals("p") ? new boolean[] {false} : part.equals("s") ? new boolean[] {true} : new boolean[] {false, true}) {
            if (Vista.SHADERS) Light.shaders(on); else if (on) break;
            String n = on ? "pack_" : "plain_"; sleep(6000);
            for (String time : List.of("5000", "12600", "18000")) {
                Looks.cmd("time set " + time); sleep(4000);
                pair(n + "low_" + time, 130, -4);
                if (time.equals("5000")) { pair(n + "high_" + time, 300, 12); pair(n + "level_" + time, 194, 0); pair(n + "down_" + time, 420, 50); }
            }
            Looks.cmd("time set 5000"); sleep(3000); Vista.at(1200.5, 300, 1200.5, 0, 12); sleep(3000);
            band(false); double was = Vista.cost(n + "without far clouds"); band(true); sleep(3500); double is = Vista.cost(n + "with far clouds");
            check(n + "far clouds cost %.2f ms".formatted(is - was), is - was < 2);
            for (float pitch : new float[] {12, -20}) { // one odd frame is a flash
                Vista.at(1200.5, pitch > 0 ? 300 : 130, 1200.5, 0, pitch); sleep(3000); int worst = 0; int[] last = null;
                for (int i = 0; i < 24; i++) { int[] now = client(B5Sky::small); if (last != null) worst = Math.max(worst, B5Sky.changed(last, now)); last = now; sleep(7 * (i % 5)); }
                check(n + "no flicker looking %s: %d of 1000 at most from one picture to the next".formatted(pitch > 0 ? "down" : "up", worst), worst < 150);
            }
            horizons(n);
        }
    }
    private static void pair(String n, double y, float pitch) throws Exception {
        Vista.at(1200.5, y, 1200.5, 0, pitch); band(false); sleep(2500); shot(n + "_a"); int[] a = client(B5Sky::small);
        band(true); sleep(4500); shot(n + "_b"); int[] b = client(B5Sky::small);
        log("CLOUDS %-22s %d of 1000 changed, light %s, %s".formatted(n, B5Sky.changed(a, b), dev.convergence.shaderfixes.FarClouds.light(), client(com.enzonic.aeronauticswinds.client.FarCloudBand::describe)));
    }
    private static void band(boolean on) { run(() -> com.enzonic.aeronauticswinds.config.WindsConfig.CLIENT.farCloudBand.set(on)); }
    /** Every cloud setting of Living Horizons turned up: nothing may change but what the wind moves in the meantime. */
    private static void horizons(String n) throws Exception {
        Vista.at(1200.5, 150, 1200.5, 0, -35); sleep(3000);
        long hooks = java.util.Arrays.stream(net.minecraft.client.renderer.LevelRenderer.class.getDeclaredMethods()).filter(m -> m.getName().contains("horizons$") && m.getName().toLowerCase().contains("cloud")).count();
        check(n + "Living Horizons has nothing in the game's drawing of clouds", hooks == 0);
        Object c = Class.forName("dev.thekryzzz.livinghorizons.config.LivingHorizonsConfig").getMethod("get").invoke(null);
        int[] a = client(B5Sky::small); sleep(1500); int[] b = client(B5Sky::small); shot(n + "horizons_a");
        var old = new java.util.HashMap<String, Object>();
        for (var e : java.util.Map.<String, Object>of("cloudOpacity", .2, "cloudTint", true, "cloudShading", true, "cloudHeight", 20, "cloudFade", .9).entrySet()) {
            var f = c.getClass().getField(e.getKey()); old.put(e.getKey(), f.get(c)); Number v = e.getValue() instanceof Number x ? x : null;
            f.set(c, v == null ? e.getValue() : f.getType() == int.class ? (Object) v.intValue() : f.getType() == float.class ? (Object) v.floatValue() : (Object) v.doubleValue());
        }
        sleep(1500); int[] d = client(B5Sky::small); shot(n + "horizons_b");
        for (var e : old.entrySet()) c.getClass().getField(e.getKey()).set(c, e.getValue());
        int noise = B5Sky.changed(a, b), now = B5Sky.changed(b, d);
        check(n + "Living Horizons changes nothing in the clouds: %d, by themselves %d of 1000".formatted(now, noise), now <= noise + 60);
    }
}
