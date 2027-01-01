package dev.convergence.nexus.client;

import net.minecraft.Util;
import net.minecraft.util.Mth;

/**
 * How far a list is scrolled, in pixels. The wheel goes row by row and the list slides there; a drag moves the list with the mouse, and when it is let go the list runs on a
 * little. Times are real time, so it is as smooth as the picture and the same at every GUI scale.
 */
public final class Glide {
    private final int row;
    private double at, to, speed;
    private long last;
    private boolean held;

    public Glide(int row) { this.row = row; }

    /** Where the list is right now. Called once for every picture. */
    public double now(int max) {
        long t = Util.getMillis();
        double dt = Math.min(0.1, (t - last) / 1000.0);
        last = t;
        if (!held) {
            if (Math.abs(speed) > 12) {
                at += speed * dt;
                speed *= Math.exp(-6 * dt);
                to = at;
            } else {
                speed = 0;
                at += (to - at) * (1 - Math.exp(-22 * dt));
                if (Math.abs(to - at) < 0.3) at = to;
            }
        }
        if (at < 0 || at > max) speed = 0;
        at = Mth.clamp(at, 0, max);
        to = Mth.clamp(to, 0, max);
        return at;
    }

    public void wheel(double dy, int max) {
        speed = 0;
        // from between two rows it goes to the next whole one
        double next = dy < 0 ? Math.floor(to / row + 1.001) : Math.ceil(to / row - 1.001);
        to = Mth.clamp(next * row, 0, max);
    }

    public void drag(double dy, int max) {
        long t = Util.getMillis();
        double dt = Math.max(0.004, (t - moved) / 1000.0);
        moved = t;
        held = true;
        at = to = Mth.clamp(at - dy, 0, max);
        speed = speed * 0.6 + -dy / dt * 0.4;
    }
    private long moved;

    /** The mouse was held still at the end: then the list stays where it is. */
    public void release() { held = false; if (Util.getMillis() - moved > 80) speed = 0; speed = Mth.clamp(speed, -1500, 1500); }
    public void jump(double y) { at = to = y; speed = 0; }
    public double target() { return to; }
}
