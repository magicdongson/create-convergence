package dev.convergence.nexus.client.page;

import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.adapter.Adapters;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** A page made of the information panels of one tab. The content is collected again four times a second. */
public final class InfoPage extends Page {
    private PageBuilder rows = new PageBuilder();
    private int age;

    public InfoPage(String id) { super(id); }

    @Override protected int contentHeight(NexusScreen s) { return rows.height(); }
    @Override protected int step() { return 12; }

    @Override public void place(NexusScreen s) { collect(s); }
    @Override public void tick(NexusScreen s) { if (++age % 5 == 0) collect(s); }

    private void collect(NexusScreen s) {
        PageBuilder b = new PageBuilder();
        Adapters.build(id, b, s);
        if (b.isEmpty()) b.text(Component.translatable("nexus.empty"));
        rows = b;
        scroll = Math.min(scroll, (maxScroll(s) + step() - 1) / step() * step());
    }

    @Override
    public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
        g.enableScissor(x, y, x + w, y + h);
        rows.draw(g, x + 2, y - scroll, y, y + h, mx, my, tip);
        g.disableScissor();
    }

    @Override
    public boolean click(NexusScreen s, double mx, double my, int button) {
        if (button > 2 || !Ui.in(mx, my, x, y, w, h) || !rows.click(x + 2, y - scroll, mx, my, button)) return false;
        if (net.minecraft.client.Minecraft.getInstance().screen == s) collect(s); // show the result at once
        return true;
    }
}
