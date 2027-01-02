package dev.convergence.nexus.client.page;

import dev.convergence.nexus.client.NexusScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The upper right part of the screen, chosen by a tab. x, y, w, h are the inside of its panel in screen pixels. */
public abstract class Page {
    public final String id;
    protected int x, y, w, h, scroll;

    protected Page(String id) { this.id = id; }

    public Component title() { return Component.translatable("nexus.tab." + id); }
    /** Icon sprite name. Ignored if {@link #label()} is set. */
    public String icon() { return id; }
    /** Short text drawn instead of an icon, for numbered backpacks. */
    public String label() { return null; }
    /** Item used as the tab's tooltip title icon and by the settings; empty if none. */
    public ItemStack stack() { return ItemStack.EMPTY; }
    /** Slot group that shift-clicks go to while this page is open. */
    public String view() { return ""; }

    public final void bounds(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }

    protected int contentHeight(NexusScreen s) { return 0; }
    protected int step() { return 18; }
    public final int maxScroll(NexusScreen s) { return Math.max(0, contentHeight(s) - h); }

    public void place(NexusScreen s) {}
    public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {}
    public boolean click(NexusScreen s, double mx, double my, int button) { return false; }
    public void tick(NexusScreen s) {}

    public boolean scroll(NexusScreen s, double delta) {
        int max = maxScroll(s);
        max = (max + step() - 1) / step() * step();
        int to = Math.clamp(scroll - (long) Math.signum(delta) * step(), 0, max);
        if (to == scroll) return false;
        scroll = to;
        return true;
    }

    /** Moved by a drag, pixel by pixel. Gives back the part of a pixel that is left over. */
    public double pull(NexusScreen s, double dy) {
        int whole = (int) dy;
        scroll = Math.clamp((long) scroll - whole, 0, maxScroll(s));
        return dy - whole;
    }

    /** The bar on the right, or null when everything is in view. Pages with slots stop at whole rows, as with the wheel. */
    public dev.convergence.nexus.client.Bar bar(NexusScreen s) {
        int max = maxScroll(s);
        if (max <= 0) return null;
        int most = this instanceof InfoPage ? max : (max + step() - 1) / step() * step(), row = this instanceof InfoPage ? 1 : step();
        return new dev.convergence.nexus.client.Bar(x + w + 1, y, h, Math.max(10, h * h / (h + max)), Math.min(1.0, (double) scroll / max), f -> scroll = (int) Math.round(f * most / row) * row);
    }

    public void drawScrollbar(NexusScreen s, GuiGraphics g) {
        int max = maxScroll(s);
        if (max <= 0) return;
        int len = Math.max(10, h * h / (h + max));
        dev.convergence.nexus.client.Ui.sprite(g, "thumb", x + w + 1, y + Math.min(h - len, (h - len) * scroll / max), 4, len);
    }
}
