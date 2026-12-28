package dev.convergence.worldtiers;

/** The beat of an elite's special move: rest, a wind-up the player can read, then the move. No Minecraft class, see test/TierRulesTest.java. */
public final class MoveClock {
    /** One second. A shorter wind-up in the data is lengthened to this. */
    public static final int SHORTEST = 20;

    public enum Phase { REST, WINDUP, ACTIVE }

    private final int windup, active, rest;
    private Phase phase = Phase.REST;
    private int tick;

    public MoveClock(int windup, int active, int rest) {
        this.windup = Math.max(SHORTEST, windup);
        this.active = Math.max(1, active);
        this.rest = Math.max(0, rest);
        tick = Math.max(0, this.rest - 40);  // the first move comes soon, so a short fight shows it too
    }

    public Phase phase() { return phase; }

    /** Ticks since the phase began, 0 in its first. */
    public int tick() { return tick; }

    /** One game tick. ready: the move could start now. */
    public Phase step(boolean ready) {
        tick++;
        switch (phase) {
            case REST -> { if (tick >= rest && ready) go(Phase.WINDUP); }
            case WINDUP -> { if (tick >= windup) go(Phase.ACTIVE); }
            case ACTIVE -> { if (tick >= active) go(Phase.REST); }
        }
        return phase;
    }

    /** Something broke the move off. */
    public void stop() { go(Phase.REST); }

    private void go(Phase next) { phase = next; tick = 0; }

    /** Whether something at dx, dz stands before a body turned to yaw. 0 looks to positive z, 90 to negative x. */
    public static boolean front(float yaw, double dx, double dz) {
        double r = Math.toRadians(yaw);
        return -Math.sin(r) * dx + Math.cos(r) * dz > 0;
    }
}
