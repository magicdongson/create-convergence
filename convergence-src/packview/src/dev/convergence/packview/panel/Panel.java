package dev.convergence.packview.panel;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** One side panel. Subclasses touch their mod's classes only inside methods, and are created by reflection
 *  only when that mod is loaded, so a missing mod never loads them. */
public abstract class Panel {
    public static final int SLOT = 18;
    public static final int COLS = 4;
    public static final int WIDTH = COLS * SLOT + 6;
    // Ashen-like palette: dark warm greys
    public static final int BG = 0xF01B1A19, EDGE_HI = 0xFF3C3936, EDGE_LO = 0xFF0C0B0B, HEADER = 0xFF262422;
    public static final int SLOT_BG = 0xFF131211, SLOT_HI = 0xFF34312E, SLOT_LO = 0xFF080807;
    public static final int TEXT = 0xFFC9C2B6, TEXT_DIM = 0xFF8A847A, ACCENT = 0xFFE0C98A;

    public final String id;

    protected Panel(String id) { this.id = id; }

    public Component title() { return Component.translatable("packview.panel." + id); }

    /** Pull fresh client data. Return false to hide the panel this frame. */
    public abstract boolean refresh(Player p);

    /** Height of the body (below the header) for width WIDTH. */
    public abstract int bodyHeight();

    public abstract void renderBody(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip);

    /** Click in the body; return true if handled. */
    public boolean click(int x, int y, double mx, double my) { return false; }

    // ---- helpers ----
    public static void slot(GuiGraphics g, int x, int y, boolean lit) {
        g.fill(x, y, x + 18, y + 18, lit ? ACCENT : SLOT_LO);
        g.fill(x + 1, y + 1, x + 17, y + 17, SLOT_HI);
        g.fill(x + 1, y + 1, x + 16, y + 16, SLOT_LO);
        g.fill(x + 2, y + 2, x + 16, y + 16, SLOT_BG);
    }

    public static void bar(GuiGraphics g, int x, int y, int w, float frac, int color) {
        frac = Math.max(0f, Math.min(1f, frac));
        g.fill(x, y, x + w, y + 4, SLOT_LO);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, 0xFF2A2725);
        int fw = Math.round((w - 2) * frac);
        if (fw > 0) g.fill(x + 1, y + 1, x + 1 + fw, y + 3, color);
    }

    public static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    public static int rows(int n) { return Math.max(1, (n + COLS - 1) / COLS); }

    /** Small text (75%) for level numbers drawn over icons. */
    public static void tiny(GuiGraphics g, Font f, String s, int rightX, int bottomY, int color) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);
        g.pose().scale(0.75f, 0.75f, 1f);
        float sx = rightX / 0.75f - f.width(s), sy = bottomY / 0.75f - 7;
        g.drawString(f, s, (int) sx, (int) sy, color, true);
        g.pose().popPose();
    }

    /** Tooltip collected while rendering, drawn last by the overlay. */
    public static final class Tip {
        public List<Component> lines;
        public ItemStack stack = ItemStack.EMPTY;
        public void set(List<Component> l) { lines = l; stack = ItemStack.EMPTY; }
        public void item(ItemStack s, List<Component> extra) { stack = s; lines = extra == null ? new ArrayList<>() : extra; }
    }
}
