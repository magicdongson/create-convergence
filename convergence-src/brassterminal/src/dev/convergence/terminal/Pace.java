package dev.convergence.terminal;

import java.util.Map;
import java.util.WeakHashMap;

/** How often one player may ask for the same thing. A hand on a mouse stays far below it; only a program that floods the server is held back. */
final class Pace {
    private final int most;
    private final long ticks;
    private final Map<Object, long[]> asked = new WeakHashMap<>();   // the last {@code most} times of each player, and where the next one goes. A player who respawns goes on with the old ones

    Pace(int most, long ticks) { this.most = most; this.ticks = ticks; }

    /** @return false if this player already asked {@code most} times within the last {@code ticks} ticks. A refused request does not count. */
    boolean allows(Object player, long now) {
        long[] t = asked.computeIfAbsent(player, k -> { long[] n = new long[most + 1]; java.util.Arrays.fill(n, 0, most, Long.MIN_VALUE); return n; });
        int next = (int) t[most];
        if (t[next] != Long.MIN_VALUE && now - t[next] < ticks && now >= t[next]) return false;
        t[next] = now;
        t[most] = (next + 1) % most;
        return true;
    }
}
