package dev.convergence.nexus.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Create Atmospherics' cards share the left upper corner. */
public final class HudCards {
    public static final int EDGE = 6;
    /** The key itself is asked, not the game's memory of it: that one misses a release while a screen or another window is open. Tests put their own answer here. */
    public static BooleanSupplier key = HudCards::pressed;
    private static int infoBottom;
    private static long infoAt;

    private HudCards() {}

    private static boolean pressed() {
        Minecraft mc = Minecraft.getInstance();
        KeyMapping k = mc.options.keyPlayerList;
        if (!mc.isWindowActive() || k.isUnbound()) return false;
        long w = mc.getWindow().getWindow();
        return switch (k.getKey().getType()) {
            case KEYSYM -> InputConstants.isKeyDown(w, k.getKey().getValue());
            case MOUSE -> GLFW.glfwGetMouseButton(w, k.getKey().getValue()) == GLFW.GLFW_PRESS;
            default -> k.isDown();
        };
    }

    /** Tab, or whatever key shows the player list, is held in the world. It is only looked at, so everything else on the key works as before. */
    public static boolean held() { return Minecraft.getInstance().screen == null && key.getAsBoolean(); }

    /** The info card is drawn this frame and ends there. */
    public static void info(int bottom) { infoBottom = bottom; infoAt = net.minecraft.Util.getMillis(); }

    /** Where the greenhouse card starts: below the info card while that is up. */
    public static int greenhouseY() { return net.minecraft.Util.getMillis() - infoAt < 250 ? infoBottom + 4 : EDGE; }

    private static final int ICON = 25, PAIR = 52;
    private static int down;

    /**
     * Where an effect icon goes: {@code x} is the game's own place for it, {@code moved} the one Diorama wants, {@code dy} how far down.
     * With a boss bar Diorama puts them below the map, over the lines written there; here they stay beside it. {@code map}: its box, {@code bars}: where the boss bars end, or 0.
     */
    public static int effectX(int moved, int x, int dy, int[] map, int bars) {
        int width = Minecraft.getInstance().getWindow().getGuiScaledWidth(), nth = Math.max(0, (width - x) / ICON - 1);
        down = 0;
        if (dy > 0 && map != null && map[2] > width - 40 && map[1] < 40) {
            moved = x - (width - map[0]);
            down = -dy;
        }
        int end = width / 2 + (bars > 0 ? 92 : 56), first = moved + nth * ICON; // half a boss bar, or half a usual block information box
        if (bars > 0 && first < end + ICON) { // no room beside the bar: below it
            down += bars + 2;
            end = width / 2 + 56;
        }
        int fit = first < end ? 1 : (first - end) / ICON + 1;
        if (nth < fit) return moved;
        down += PAIR; // good effects are in the first row and bad ones in the second: skip both
        return moved + fit * ICON;
    }

    public static int effectY(int y) { return y + down; }
}
