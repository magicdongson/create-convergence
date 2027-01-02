package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.List;
import net.minecraft.client.Screenshot;
import net.minecraft.world.level.GameType;

/** Brief 5: which events and weathers of Create: Atmospherics can be seen, measured: how far the picture changes from the same sky without them. Start it once per shader pack. */
final class B5Sky {
    static final float[][] VIEWS = {{-90, -30}, {90, -30}, {0, -12}, {180, -12}, {-90, 4}, {90, 4}, {0, -75}};
    static final int W = 96, H = 54;

    static void main() {
        create(); close();
        srv(p -> p.setGameMode(GameType.SPECTATOR));
        for (String c : new String[]{"gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback true", "tp @s ~ ~25 ~"}) cmd(c);
        run(() -> { mc.options.hideGui = true; }); sleep(4000);
        home = client(() -> mc.player.position());
        String part = System.getProperty("nexustest.part", "");
        if (part.equals("ph")) { phases(); check("B5Sky ran", true); return; }
        if (part.equals("e")) { set(2500, List.of("solar_eclipse")); check("B5Sky ran", true); return; }
        if (part.equals("x")) { set(2500, List.of("rainbow", "sun_halo", "solar_eclipse")); set(17000, List.of("geomagnetic_storm", "noctilucent_clouds", "red_sprites")); check("B5Sky ran", true); return; }
        if (part.equals("w")) { weathers(); check("B5Sky ran", true); return; }
        if (!part.equals("b")) {
            set(2500, List.of("rainbow", "sun_halo", "crepuscular_rays", "solar_eclipse", "fire_rainbow", "circumzenithal_arc", "brocken_spectre", "morning_glory", "lenticular_clouds", "mammatus", "fallstreak_hole", "billow_clouds",
                "haboob", "derecho", "supercell", "tornado", "white_squall", "fog_bank", "downburst", "fata_morgana", "sea_of_clouds", "red_dust_storm", "ice_fog"));
            set(23300, List.of("red_sky_morning", "green_flash"));
        }
        if (!part.equals("a")) {
            set(17000, List.of("meteor_shower", "red_sprites", "geomagnetic_storm", "moonbow", "noctilucent_clouds", "heat_lightning", "great_comet", "light_pillars", "gigantic_jet", "foo_fighters", "will_o_the_wisp",
                "catatumbo_lightning", "st_elmos_fire", "ball_lightning", "hy_brasil"));
            set(13200, List.of("nacreous_clouds"));
            weathers();
        }
        check("B5Sky ran", true);
    }

    static void cmd(String c) { srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), c)); }

    static int[][] look() {
        int[][] all = new int[VIEWS.length][];
        for (int i = 0; i < VIEWS.length; i++) { int n = i; run(() -> { mc.player.setYRot(VIEWS[n][0]); mc.player.setXRot(VIEWS[n][1]); mc.player.yRotO = VIEWS[n][0]; mc.player.xRotO = VIEWS[n][1]; }); sleep(260); all[i] = client(B5Sky::small); }
        return all;
    }

    static int[] small() {
        int[] out = new int[W * H];
        try (NativeImage im = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            int bx = im.getWidth() / W, by = im.getHeight() / H;
            for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
                int r = 0, g = 0, b = 0, n = 0;
                for (int j = 0; j < by; j += 4) for (int i = 0; i < bx; i += 4) { int c = im.getPixelRGBA(x * bx + i, y * by + j); r += c & 255; g += c >> 8 & 255; b += c >> 16 & 255; n++; }
                out[y * W + x] = r / n << 16 | g / n << 8 | b / n;
            }
        }
        return out;
    }

    /** Part of the picture, in thousandths, that is clearly another colour than it was. */
    static int changed(int[] a, int[] b) {
        int n = 0;
        for (int i = 0; i < a.length; i++) {
            int d = Math.abs((a[i] >> 16) - (b[i] >> 16)) + Math.abs((a[i] >> 8 & 255) - (b[i] >> 8 & 255)) + Math.abs((a[i] & 255) - (b[i] & 255));
            if (d > 18) n++;
        }
        return n * 1000 / a.length;
    }

    /** Brief 6: the moon before the sun, close up, at several moments of the eclipse; first the sun alone. The pictures have to be looked at. */
    static void phases() {
        cmd("time set 2500"); cmd("atmospherics weather set clear 1 1200 world"); sleep(3000);
        int fov = client(() -> mc.options.fov().get()); run(() -> mc.options.fov().set(30));
        float[] to = client(() -> { try { var m = Class.forName("com.enzonic.aeronauticswinds.client.RareEventRenderer").getDeclaredMethod("sun", net.minecraft.client.multiplayer.ClientLevel.class, float.class); m.setAccessible(true); var v = (org.joml.Vector3f) m.invoke(null, mc.level, 1F);
            return new float[]{(float) Math.toDegrees(Math.atan2(-v.x, v.z)), (float) -Math.toDegrees(Math.asin(v.y / v.length()))}; } catch (ReflectiveOperationException x) { log("sun: " + x); return new float[]{-90, -30}; } });
        run(() -> { mc.player.setYRot(to[0]); mc.player.setXRot(to[1]); mc.player.yRotO = to[0]; mc.player.xRotO = to[1]; }); sleep(2500); shot("eclipse_none");
        for (int k : new int[]{300, 380, 430, 462, 480, 500, 530, 600}) {
            cmd("atmospherics event clear"); sleep(300); cmd("atmospherics event start solar_eclipse");
            srv(p -> { var level = p.serverLevel(); var sim = com.enzonic.aeronauticswinds.WindsSim.forLevel(level);
                for (var a : List.copyOf(sim.events.active())) if (a.type().id().equals("solar_eclipse")) { long age = a.duration() * k / 1000 - 30; sim.events.replace(a, new com.enzonic.aeronauticswinds.weather.event.RareEvent(a.id(), a.type(), home.x, home.z, level.getGameTime() - age, a.duration(), a.radius(), 1, 1, 0, 7L)); if (k == 300) log("an eclipse lasts " + a.duration() + " ticks"); }
                com.enzonic.aeronauticswinds.weather.event.RareEventManager.sync(level, sim); });
            sleep(1500); shot("eclipse_" + k);
        }
        cmd("atmospherics event clear"); run(() -> mc.options.fov().set(fov));
    }

    private static net.minecraft.world.phys.Vec3 home;
    /** The event as it is at its height, the same one in every run: an event comes slowly, over an eighth of its time, and at random strength and place. */
    static void full(String e) {
        srv(p -> {
            var level = p.serverLevel(); var sim = com.enzonic.aeronauticswinds.WindsSim.forLevel(level);
            for (var a : List.copyOf(sim.events.active())) if (a.type().id().equals(e)) {
                boolean sky = a.type().place == com.enzonic.aeronauticswinds.weather.event.RareEventType.Place.SKY; long age = e.equals("solar_eclipse") ? a.duration() / 2 - 60 : a.duration() * 2L / 5;
                double run = a.type().ownSpeed() * age / 20.0, far = sky ? 0 : Math.min(90, a.radius() * 0.8);
                sim.events.replace(a, new com.enzonic.aeronauticswinds.weather.event.RareEvent(a.id(), a.type(), home.x - run, home.z - far, level.getGameTime() - age, a.duration(), a.radius(), 1, 1, 0, 0x5DEECE66DL * e.hashCode()));
            }
            com.enzonic.aeronauticswinds.weather.event.RareEventManager.sync(level, sim);
        });
    }
    static void back() { srv(p -> p.teleportTo(p.serverLevel(), home.x, home.y, home.z, p.getYRot(), p.getXRot())); }

    static void set(int time, List<String> events) {
        cmd("time set " + time); cmd("atmospherics weather set clear 1 1200 world"); sleep(5000); look();
        for (String e : events) {
            cmd("atmospherics event clear"); cmd("time set " + time); back(); sleep(1500);
            int[][] was = look(), again = look(); int[] noise = new int[VIEWS.length]; for (int i = 0; i < noise.length; i++) noise[i] = changed(was[i], again[i]);
            cmd("atmospherics event start " + e); full(e); sleep(2500);
            measure(e, was, look(), noise);
        }
        cmd("atmospherics event clear");
    }

    static void measure(String e, int[][] was, int[][] now, int[] noise) {
        int best = 0, view = 0; StringBuilder s = new StringBuilder();
        for (int i = 0; i < VIEWS.length; i++) { int c = Math.max(0, changed(was[i], now[i]) - noise[i]); s.append(c).append(' '); if (c > best) { best = c; view = i; } }
        int n = e.equals("solar_eclipse") ? 0 : view; run(() -> { mc.player.setYRot(VIEWS[n][0]); mc.player.setXRot(VIEWS[n][1]); }); sleep(200);
        shot("sky_" + e);
        log("SEEN " + e + " " + best + " view " + view + " all " + s);
    }

    static void weathers() {
        cmd("time set 5000"); cmd("atmospherics weather set clear 1 1200 world"); sleep(4000);
        look(); int[][] was = look(), again = look();
        int[] noise = new int[VIEWS.length]; for (int i = 0; i < noise.length; i++) noise[i] = changed(was[i], again[i]);
        for (String w : new String[]{"fog", "sandstorm", "heatwave", "deep_freeze", "blizzard", "monsoon", "thunderstorm"}) {
            cmd("atmospherics weather set " + w + " 1 1200 world"); sleep(8000);
            measure("w_" + w, was, look(), noise);
        }
    }
}
