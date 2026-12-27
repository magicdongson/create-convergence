package dev.convergence.terminal;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Many changes to a vault at once. A vault tells every comparator around it after each single place that changes, which means a look at all
 * the blocks around the whole vault, every time. While a batch runs it is only noted down, and done once per vault at the end.
 */
public final class Batch {
    private static Thread running;
    private static final Map<Object, Runnable> LATER = new LinkedHashMap<>();

    private Batch() {}

    /** @return true if this will be done when the batch ends; false if there is none, so it has to be done now */
    public static boolean later(Object which, Runnable what) {
        if (running != Thread.currentThread()) return false;
        LATER.putIfAbsent(which, what);
        return true;
    }

    /** Server thread. A batch inside another one is part of it. */
    static void run(Runnable moves) {
        if (running != null) { moves.run(); return; }
        running = Thread.currentThread();
        try { moves.run(); } finally {
            running = null;
            var all = java.util.List.copyOf(LATER.values());
            LATER.clear();
            all.forEach(Runnable::run);
        }
    }
}
