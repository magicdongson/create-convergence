package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordedFrame;
import jdk.jfr.consumer.RecordingFile;
import net.minecraft.world.level.GameType;

/** Where the time goes in the whole pack: samples the render and the server thread in a few everyday scenes and names the mods' methods
 *  that take the most. Writes hot.txt. Numbers are for comparing two runs, the test game runs at idle priority. */
final class Hot {
    private static final List<String> OUT = new ArrayList<>();
    private static void say(String s) { OUT.add(s); log(s); }

    private static boolean plain(String c) {
        for (String p : new String[] {"java.", "jdk.", "sun.", "net.minecraft.", "com.mojang.", "org.lwjgl.", "it.unimi.", "net.neoforged.", "com.google.", "org.joml.", "io.netty.", "cpw.", "org.spongepowered.", "com.llamalad7.", "org.apache.", "org.slf4j.", "dev.convergence.nexustest."}) if (c.startsWith(p)) return true;
        return false;
    }
    /** A mixin's method merged into another class carries $ and the mod's name; it counts as the mod's. */
    private static boolean merged(String m) { return m.indexOf('$') > 0 && !m.startsWith("lambda$") && !m.startsWith("access$"); }
    private static String name(RecordedFrame f) { String c = f.getMethod().getType().getName(); return (merged(f.getMethod().getName()) && plain(c) ? c.substring(c.lastIndexOf('.') + 1) : c) + "." + f.getMethod().getName(); }

    private static void top(String title, Map<String, Long> m, long all, int n) {
        say("  " + title);
        m.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue(), a.getValue())).limit(n).forEach(e -> say("    %5.1f%%  %s".formatted(100.0 * e.getValue() / Math.max(1, all), e.getKey())));
    }

    private static void scene(String name, int seconds, Runnable during) throws Exception {
        List<Integer> fps = new ArrayList<>();
        Recording r = begin();
        for (int i = 0; i < seconds; i++) { if (during != null) during.run(); sleep(1000); fps.add(client(() -> mc.getFps())); }
        end(name, seconds, r, fps);
    }

    private static Recording begin() {
        Recording r = new Recording();
        r.enable("jdk.ExecutionSample").withPeriod(Duration.ofMillis(10));
        r.enable("jdk.ObjectAllocationSample").withStackTrace();
        r.enable("jdk.GarbageCollection");
        r.start();
        return r;
    }

    private static void end(String name, int seconds, Recording r, List<Integer> fps) throws Exception {
        Path file = mc.gameDirectory.toPath().resolve("hot-" + name + ".jfr");
        r.stop(); r.dump(file); r.close();
        if (fps.isEmpty()) fps.add(0);
        fps.sort(null);
        double tick = server(p -> p.server.getAverageTickTimeNanos() / 1e6);
        say("SCENE " + name + ": fps middle " + fps.get(fps.size() / 2) + ", lowest " + fps.get(0) + "; server tick %.1f ms".formatted(tick));
        Map<String, Map<String, Long>> first = new HashMap<>(), any = new HashMap<>(), self = new HashMap<>();
        Map<String, Long> total = new HashMap<>(), alloc = new HashMap<>();
        long bytes = 0, pause = 0; int gcs = 0;
        Set<Long> started = new HashSet<>();   // a thread's first sample stands for all it ever made
        List<RecordedEvent> all = RecordingFile.readAllEvents(file);
        all.sort(java.util.Comparator.comparing(RecordedEvent::getStartTime));   // the file is not in order, and "first" has to be the first in time
        {
            for (RecordedEvent e : all) {
                if (e.getEventType().getName().equals("jdk.GarbageCollection")) { gcs++; pause += e.getDuration("sumOfPauses").toMillis(); continue; }
                if (e.getStackTrace() == null) continue;
                boolean a = e.getEventType().getName().equals("jdk.ObjectAllocationSample");
                var thread = a ? e.getThread() : e.getThread("sampledThread");
                String t = thread == null ? null : thread.getJavaName();
                if (t == null || !a && !t.equals("Render thread") && !t.equals("Server thread")) continue;
                if (a && started.add(thread.getId())) continue;
                long w = a ? e.getLong("weight") : 1;
                String own = null; Set<String> seen = new HashSet<>();
                for (RecordedFrame fr : e.getStackTrace().getFrames()) {
                    if (!fr.isJavaFrame()) continue;
                    if (plain(fr.getMethod().getType().getName()) && !merged(fr.getMethod().getName())) continue;
                    String n = name(fr);
                    if (own == null) own = n;
                    seen.add(n);
                }
                if (own == null) own = "(Minecraft itself)";
                if (a) { bytes += w; alloc.merge(own, w, Long::sum); continue; }
                total.merge(t, w, Long::sum);
                first.computeIfAbsent(t, k -> new HashMap<>()).merge(own, w, Long::sum);
                for (String n : seen) any.computeIfAbsent(t, k -> new HashMap<>()).merge(n, w, Long::sum);
                if (!e.getStackTrace().getFrames().isEmpty()) self.computeIfAbsent(t, k -> new HashMap<>()).merge(name(e.getStackTrace().getFrames().get(0)), w, Long::sum);
            }
        }
        for (String t : new String[] {"Render thread", "Server thread"}) {
            long n = total.getOrDefault(t, 0L);
            say(" " + t + ", " + n + " samples in " + seconds + " s");
            if (n == 0) continue;
            top("nearest mod method", first.get(t), n, 30);
            top("mod methods with all they call", any.get(t), n, 30);
            top("methods themselves", self.get(t), n, 12);
        }
        say(" memory: %.0f MB/s made, %d collections, %d ms of pauses".formatted(bytes / 1048576.0 / seconds, gcs, pause));
        top("who makes it", alloc, bytes, 20);
        Files.write(mc.gameDirectory.toPath().resolve("hot.txt"), OUT);
    }

    static void main() throws Exception {
        if (mc.player == null) {
            Recording r = begin();
            long t = System.nanoTime();
            create();
            say("into the world: %.1f s".formatted((System.nanoTime() - t) / 1e9));
            sleep(20000);
            end("join", (int) ((System.nanoTime() - t) / 1000000000L), r, new ArrayList<>());
        }
        close();
        run(() -> { mc.options.framerateLimit().set(260); mc.options.enableVsync().set(false); mc.options.renderDistance().set(8); });
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.serverLevel().setDayTime(5000); p.setInvulnerable(true); });
        sleep(45000);
        shot("hot_start");
        scene("still", 40, null);
        float[] yaw = {0};
        scene("turning", 40, () -> run(() -> { mc.player.setYRot(yaw[0] += 40); mc.player.setXRot(10); }));
        srv(p -> { for (int i = 0; i < 40; i++) p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "summon minecraft:" + List.of("cow", "sheep", "villager", "zombie").get(i % 4) + " ~" + (i % 8 - 4) + " ~1 ~" + (4 + i / 8)); });
        sleep(4000);
        scene("animals", 40, null);
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        sleep(3000); shot("hot_inventory");
        scene("inventory", 30, null);
        close();
        check("profile written", true);
        Copies.main();   // the whole pack is loaded, so it can look here too
    }
}
