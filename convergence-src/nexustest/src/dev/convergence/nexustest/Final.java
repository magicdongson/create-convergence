package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;

/** Every area of the third brief one after the other in one game, each in a new world: for the whole pack with its shader, where starting takes longest. -Dnexustest.part=a+b runs only those. */
final class Final {
    private interface Area { void main() throws Throwable; }
    private static final List<String> SUMS = new ArrayList<>();

    private static void run(String name, String part, Area a) {
        String only = PART; if (!only.isEmpty() && !List.of(only.split("\\+")).contains(name)) return;
        int p = passed, f = failed; System.setProperty("nexustest.part", part); long t = System.currentTimeMillis();
        log("AREA " + name); WORLD = "nexustest_" + name; // Voxy keeps the files of the last world open for a while, so none is deleted
        try { if (net.neoforged.fml.ModList.get().isLoaded("iris") && !shader()) Light.shaders(true); } catch (Throwable x) { log("shader: " + x); } // an area may leave it off
        try { a.main(); } catch (Throwable x) { check(name + " ran to its end: " + x, false); x.printStackTrace(); }
        SUMS.add(name + " " + (passed - p) + " passed, " + (failed - f) + " failed, " + (System.currentTimeMillis() - t) / 1000 + " s"); log("SUM " + SUMS.getLast());
        try {
            NexusTest.run(() -> { mc.options.keyUse.setDown(false); mc.options.keyAttack.setDown(false); if (mc.screen != null) mc.screen.onClose(); mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); });
            if (client(() -> mc.level != null)) Lan.disconnect();
        } catch (Throwable x) { log("leaving the world: " + x); }
    }
    private static boolean shader() { return client(() -> { try { Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi"); return (Boolean) api.getMethod("isShaderPackInUse").invoke(api.getMethod("getInstance").invoke(null)); } catch (ReflectiveOperationException e) { return true; } }); }
    private static final String PART = System.getProperty("nexustest.part", "");

    /** Chunk work for a world that has closed, handed in by the next world's thread, must not end the game. */
    private static void closedWorld() {
        create(); var old = server(p -> p.serverLevel()); Lan.disconnect(); sleep(1500);
        NexusTest.run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {})); inWorld("the world opens again");
        check("the first world has closed", old.getServer().isStopped() && server(p -> p.serverLevel()) != old);
        String got = server(p -> { try { var m = net.minecraft.server.level.ServerChunkCache.class.getDeclaredMethod("runDistanceManagerUpdates"); m.setAccessible(true); return String.valueOf(m.invoke(old.getChunkSource())); }
            catch (java.lang.reflect.InvocationTargetException x) { return x.getCause().toString(); } catch (ReflectiveOperationException x) { return x.toString(); } });
        check("late chunk work for it does nothing: " + got, got.equals("false"));
    }

    static void main() {
        run("closed", "", Final::closedWorld);
        run("pipes", "", StoragePipes::main);
        run("furniture", "", Furnished::main);
        run("shoulder", "", OverShoulder::main);
        run("tomesshoulder", "before", () -> { Tomebooks.main(); overShoulder(); });
        run("tomes", "full", Tomebooks::main);
        run("lasting", "", DotKills::main);
        run("cycles", "", Cycles::main);
        run("hud", "", HudLayout::main);
        SUMS.forEach(s -> log("SUM " + s));
    }

    /** Both tomes from the view over the shoulder. */
    private static void overShoulder() {
        close(); sleep(500); // the area before may have left a page open
        for (int i = 0; i < 4 && !OverShoulder.view().equals("SHOULDER_SURFING"); i++) OverShoulder.f5();
        check("the view over the shoulder is on for the tomes: " + OverShoulder.view(), OverShoulder.view().equals("SHOULDER_SURFING"));
        OverShoulder.look(0, 8); Tomebooks.stream("throwback:soul_tome", 4); OverShoulder.look(0, 8); Tomebooks.stream("throwback:tidal_tome", 9);
        Tomebooks.hold("throwback:tidal_tome", 100); OverShoulder.look(0, 8); Tomebooks.use(true); sleep(1200); shot("tome_over_shoulder"); Tomebooks.use(false); sleep(800);
    }
}
