package dev.convergence.nexus.client.tools;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.Tools;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.page.Page;
import dev.convergence.nexus.client.page.PageBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The tool slots, and below them what the equipped or carried tools show. */
public final class ToolsPage extends Page {
    private static final int TOP = 22;
    private PageBuilder rows = new PageBuilder();

    public ToolsPage() { super("tools"); }

    @Override protected int contentHeight(NexusScreen s) { return TOP + rows.height(); }
    @Override protected int step() { return 10; }

    @Override public void place(NexusScreen s) {
        collect();
        // one row: the slots stay while the readings scroll
        s.grid(NexusMenu.G_TOOLS, 9, x, y, y, y + 18);
    }

    @Override public void tick(NexusScreen s) { collect(); }

    private void collect() {
        var p = Minecraft.getInstance().player;
        PageBuilder b = new PageBuilder();
        if (p != null) {
            if (Tools.has(p, Tools.Tool.THERMOMETER)) Readings.addTo(b, p, Tools.Tool.THERMOMETER); // the meter first
            for (Tools.Tool t : Tools.Tool.values()) if (t != Tools.Tool.THERMOMETER && Tools.has(p, t)) Readings.addTo(b, p, t);
        }
        if (b.isEmpty()) b.text(Component.translatable("nexus.tool.none"));
        rows = b;
        scroll = Math.min(scroll, Math.max(0, TOP + rows.height() - h + step() - 1) / step() * step());
    }

    @Override
    public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
        g.enableScissor(x, y + TOP, x + w, y + h);
        rows.draw(g, x + 2, y + TOP - scroll, y + TOP, y + h, mx, my, tip);
        g.disableScissor();
    }
}
