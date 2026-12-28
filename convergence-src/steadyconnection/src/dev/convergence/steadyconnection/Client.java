package dev.convergence.steadyconnection;

import java.lang.management.ManagementFactory;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Fewer frames in the background, and a note in the log about every long standstill. */
public final class Client {
    private static final Logger LOG = LoggerFactory.getLogger("steadyconnection");
    private static final ModConfigSpec.IntValue UNFOCUSED, MINIMIZED, FREEZE;
    private static final ModConfigSpec SPEC;
    /** The test game never has the focus, and some tests measure frames. */
    private static final boolean TEST = ModList.get().isLoaded("nexustest") && !"steady".equals(System.getProperty("nexustest.part"));

    private static volatile long frame;
    private static volatile boolean playing, focused, minimized;

    static {
        var b = new ModConfigSpec.Builder();
        UNFOCUSED = b.comment("Most frames per second while another window has the focus. 0: no limit.").defineInRange("unfocusedFps", 30, 0, 260);
        MINIMIZED = b.comment("Most frames per second while the game is minimized. 0: no limit. The game ticks 20 times a second either way.").defineInRange("minimizedFps", 10, 0, 260);
        FREEZE = b.comment("When the game stands still for this many seconds in a world, what it is doing is written to the log. 0: never.").defineInRange("logFreezeSeconds", 8, 0, 600);
        SPEC = b.build();
    }

    private Client() {}

    static void start(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        Thread t = new Thread(Client::watch, "Steady Connection watch");
        t.setDaemon(true);
        t.start();
    }

    /** Render thread, once a frame. */
    public static void frame(Minecraft mc) {
        focused = mc.isWindowActive();
        minimized = !focused && GLFW.glfwGetWindowAttrib(mc.getWindow().getWindow(), GLFW.GLFW_ICONIFIED) != 0;
        playing = mc.level != null && mc.getOverlay() == null;
        frame = System.nanoTime();
    }

    public static int limit(int limit) {
        if (TEST || focused || !playing || !SPEC.isLoaded()) return limit;
        int most = minimized ? MINIMIZED.get() : UNFOCUSED.get();
        return most == 0 ? limit : Math.min(limit, most);
    }

    private static long collecting() {
        long ms = 0;
        for (var gc : ManagementFactory.getGarbageCollectorMXBeans()) ms += Math.max(0, gc.getCollectionTime());
        return ms;
    }

    private static void watch() {
        long gc = collecting(), seen = 0;
        int told = 0;
        while (true) {
            try { Thread.sleep(1000); } catch (InterruptedException e) { return; }
            long last = frame, still = (System.nanoTime() - last) / 1_000_000_000L;
            if (last != seen) {
                if (told > 0) LOG.warn("The game runs again");
                seen = last; told = 0; gc = collecting();
            }
            int after = SPEC.isLoaded() ? FREEZE.get() : 0;
            // told at 1, 3, 9, 27 times the limit
            if (after == 0 || !playing || last == 0 || told > 3 || still < after * (long) Math.pow(3, told)) continue;
            told++;
            var memory = Runtime.getRuntime();
            var text = new StringBuilder();
            for (var t : Thread.getAllStackTraces().entrySet()) if (t.getKey().getName().equals("Render thread"))
                for (var line : t.getValue()) text.append("\n\tat ").append(line);
            LOG.warn("The game has stood still for {} s ({}). Memory {} of {} MB, {} ms of it spent collecting garbage. Render thread:{}", still,
                minimized ? "minimized" : focused ? "in front" : "in the background", (memory.totalMemory() - memory.freeMemory()) >> 20, memory.maxMemory() >> 20, collecting() - gc, text);
        }
    }
}
