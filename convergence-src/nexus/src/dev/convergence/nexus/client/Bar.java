package dev.convergence.nexus.client;

import java.util.function.DoubleConsumer;

/** The bar beside a list, as it can be taken with the mouse: where its handle runs (x, y, height), how long the handle is, how far down it is from 0 to 1, and what moves the list there. */
public record Bar(int x, int y, int height, int length, double at, DoubleConsumer to) {
    /** One pixel wider on each side than it looks, and a little more to the right: four pixels are hard to hit. */
    public boolean over(double mx, double my) { return Ui.in(mx, my, x - 1, y, 7, height); }
    private int room() { return Math.max(1, height - length); }
    public double handle() { return y + room() * at; }
    /** How far below the top of the handle it was taken. Beside the handle it jumps to the mouse, which then holds its middle. */
    public double grip(double my) { double d = my - handle(); return d >= 0 && d < length ? d : length / 2.0; }
    public void move(double my, double grip) { to.accept(Math.clamp((my - grip - y) / room(), 0.0, 1.0)); }
}
