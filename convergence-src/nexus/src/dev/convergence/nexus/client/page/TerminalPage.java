package dev.convergence.nexus.client.page;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.client.NexusClient;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.terminal.Payloads;
import dev.convergence.terminal.StorageNetwork;
import dev.convergence.terminal.TerminalMenu;
import dev.convergence.terminal.client.CapacityBar;
import dev.convergence.terminal.client.TerminalView;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Everything a Storage or Crafting Terminal reaches. The items are no slots: the server has them in many places and is asked for them. */
public final class TerminalPage extends Page {
    public static final int HEAD = 19, COLS = 9;
    private static final int BTN = 16;
    private final TerminalMenu menu = TerminalMenu.shownHere;
    private final TerminalView view = new TerminalView(menu);
    /** Rows that are scrolled past. */
    private int first;

    public TerminalPage() { super(NexusMenu.G_TERMINAL); }

    public static String query() { return TerminalView.query(); }
    public static void query(String q) { TerminalView.query(q); }

    @Override public String view() { return id; }
    @Override public String icon() { return "storage"; }
    @Override public Component title() { return NexusClient.storageTitle(); }

    public int searchWidth() { return w - buttons() * (BTN + 2) - 2; }
    public int left() { return x; }
    public int top() { return y; }
    private int buttons() { return TerminalView.canLink() ? 2 : 1; }

    private int rows() { return Math.max(1, (h - HEAD) / 18); }
    private int total() { return (view.list().size() + COLS - 1) / COLS; }

    @Override public void tick(NexusScreen s) { view.tick(); first = Math.clamp(first, 0, Math.max(0, total() - rows())); }

    @Override
    public boolean scroll(NexusScreen s, double delta) {
        first = Math.clamp(first - (long) Math.signum(delta), 0, Math.max(0, total() - rows()));
        return true; // a list that is at its end must not hand the wheel on to the slots
    }

    @Override
    public dev.convergence.nexus.client.Bar bar(NexusScreen s) {
        int max = total() - rows(), hh = rows() * 18;
        return max <= 0 ? null : new dev.convergence.nexus.client.Bar(x + w + 1, y + HEAD, hh, Math.max(10, hh * rows() / total()), (double) first / max, f -> first = (int) Math.round(f * max));
    }

    @Override
    public void drawScrollbar(NexusScreen s, GuiGraphics g) {
        int max = total() - rows(), hh = rows() * 18;
        if (max <= 0) return;
        int len = Math.max(10, hh * rows() / total());
        Ui.sprite(g, "thumb", x + w + 1, y + HEAD + (hh - len) * first / max, 4, len);
    }

    private int cell(double mx, double my) {
        if (!Ui.in(mx, my, x, y + HEAD, COLS * 18, rows() * 18)) return -1;
        return ((int) (my - y - HEAD) / 18 + first) * COLS + (int) (mx - x) / 18;
    }

    private StorageNetwork.Entry at(double mx, double my) {
        int i = cell(mx, my);
        return i >= 0 && i < view.list().size() ? view.list().get(i) : null;
    }

    private int bx(int i) { return x + w - (i + 1) * (BTN + 2) + 2; }

    @Override
    public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
        for (int i = 0; i < buttons(); i++) {
            boolean hover = Ui.in(mx, my, bx(i), y, BTN, BTN), on = i == 1 && TerminalView.linked();
            Ui.button(g, bx(i), y, BTN, BTN, on, hover);
            g.pose().pushPose();
            g.pose().translate(bx(i) + 3, y + 3, 0);
            g.pose().scale(0.625f, 0.625f, 1f);
            Ui.icon(g, i == 0 ? "sort" : "search", 0, 0, on || hover ? Ui.accent() : Ui.icon());
            g.pose().popPose();
            if (hover) tip.lines = i == 0 ? tip(TerminalView.sortName(), "brassterminal.sort.hint")
                    : tip(Component.translatable(on ? "brassterminal.link.on" : "brassterminal.link.off"), "brassterminal.link.hint");
        }
        if (bar()) {
            CapacityBar.draw(g, menu.stats, x, y + HEAD - 2, COLS * 18, 2);
            if (Ui.in(mx, my, x, y + HEAD - 3, COLS * 18, 4)) tip.lines = CapacityBar.tip(menu.stats);
        }
        var font = Minecraft.getInstance().font;
        for (int r = 0; r < rows(); r++) for (int c = 0; c < COLS; c++) {
            int sx = x + c * 18, sy = y + HEAD + r * 18, i = (first + r) * COLS + c;
            Ui.slot(g, sx, sy);
            if (i >= view.list().size()) continue;
            var e = view.list().get(i);
            g.renderItem(e.stack(), sx + 1, sy + 1);
            g.renderItemDecorations(font, e.stack(), sx + 1, sy + 1, "");
            Ui.corner(g, TerminalView.shortCount(e.count()), sx + 17, sy + 17, 0xFFFFFFFF);
        }
        int over = cell(mx, my);
        if (over >= 0) {
            int sx = x + over % COLS * 18, sy = y + HEAD + (over / COLS - first) * 18;
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x60FFFFFF);
            g.pose().popPose();
            var e = at(mx, my);
            if (e != null) {
                tip.item = e.stack();
                tip.lines = List.of(Component.translatable("brassterminal.stored", String.format("%,d", e.count())).withStyle(ChatFormatting.GOLD));
            }
        }
        if (view.list().isEmpty() && view.loaded()) {
            boolean none = view.noStorage();
            Ui.label(g, Component.translatable(none ? "brassterminal.none" : "brassterminal.nothing"), x + 6, y + HEAD + 8, w - 12, Ui.text());
            Ui.label(g, Component.translatable(none ? "brassterminal.none.hint" : "brassterminal.nothing.hint"), x + 6, y + HEAD + 20, w - 12, Ui.dim());
        }
    }

    private boolean bar() { return menu.stats != null && menu.stats.places() > 0 && ClientConfig.get(ClientConfig.CAPACITY); }

    private static List<Component> tip(Component name, String hint) { return List.of(name, Component.translatable(hint).withStyle(ChatFormatting.GRAY)); }

    public Component info() { return Component.translatable("brassterminal.info", String.format("%,d", view.total()), String.format("%,d", view.list().size())); }

    @Override
    public boolean click(NexusScreen s, double mx, double my, int button) {
        for (int i = 0; i < buttons(); i++) {
            if (button > 1 || !Ui.in(mx, my, bx(i), y, BTN, BTN)) continue;
            Ui.click();
            if (i == 0) view.nextSort(button == 1); else TerminalView.toggleLink();
            return true;
        }
        if (cell(mx, my) < 0) return false;
        var e = at(mx, my);
        view.click(e == null ? ItemStack.EMPTY : e.stack(), button, Screen.hasShiftDown());
        return true;
    }

    /** An item was dragged from a slot and let go here. @return whether this is the list */
    public boolean dropped(double mx, double my) {
        if (cell(mx, my) < 0) return false;
        view.click(ItemStack.EMPTY, 0, false); // names no item, so nothing can come out
        return true;
    }

    /** What the buttons below the page do; the names are those of the terminal's own screen. */
    public static final List<String> BULK = List.of("store_all", "store_matching", "restock", "tidy");
    public static String bulkIcon(String name) {
        return switch (name) { case "store_all" -> "deposit_all"; case "store_matching" -> "deposit"; case "restock" -> "take"; default -> "sort"; };
    }
    public void bulk(String name) {
        view.bulk(switch (name) { case "store_all" -> Payloads.STORE_ALL; case "store_matching" -> Payloads.STORE_MATCHING; case "restock" -> Payloads.RESTOCK; default -> Payloads.TIDY; });
    }
}
