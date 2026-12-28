package dev.convergence.combine;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

/** Small tasks that run on later server ticks. They are gone when the server stops. */
final class Later {
    private static final class Task { int wait, every, turn; IntPredicate work; }
    private static final List<Task> TASKS = new ArrayList<>(), NEW = new ArrayList<>();

    static void in(ServerLevel level, int ticks, Runnable work) { repeat(level, ticks, 1, n -> { work.run(); return false; }); }
    /** Runs the work after "first" ticks and then every "every" ticks, until it says false. It gets the number of the turn, from 0. */
    static void repeat(ServerLevel level, int first, int every, IntPredicate work) {
        Task t = new Task();
        t.wait = Math.max(0, first); t.every = Math.max(1, every); t.work = work;
        NEW.add(t);
    }

    static void tick(ServerTickEvent.Post e) {
        TASKS.addAll(NEW);
        NEW.clear();
        TASKS.removeIf(t -> {
            if (t.wait-- > 0) return false;
            t.wait = t.every - 1;
            try { return !t.work.test(t.turn++); }
            catch (RuntimeException x) { Combine.LOG.error("A combined item's effect stopped", x); return true; }
        });
    }
    static void stopped(ServerStoppedEvent e) { TASKS.clear(); NEW.clear(); }

    private Later() {}
}
