package dev.convergence.nexus.client;

import dev.convergence.nexus.client.adapter.Adapters;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.common.ModConfigSpec;

/** In-game settings. Every change is saved at once and shown right away, because this screen uses the chosen theme too. */
public final class SettingsScreen extends Screen {
    private static final int W = 300, NAV = 84, ROW = 20;
    private static final String[] PARTS = {"look", "layout", "tabs", "panels", "search", "behaviour"};
    private static int part;

    /** One line: a name, a value, and what a left (+1) or right (-1) click does. */
    private record Line(Component name, Supplier<Component> value, java.util.function.IntConsumer change, Component tip, String tab) {}

    private final Screen parent;
    private List<Line> lines = List.of();
    private int x, y, h, scroll;

    public SettingsScreen(Screen parent) {
        super(Component.translatable("nexus.settings"));
        this.parent = parent;
    }

    private static Component t(String k, Object... a) { return Component.translatable("nexus.cfg." + k, a); }

    @Override
    protected void init() {
        h = Math.min(height - 12, 226);
        x = (width - W) / 2;
        y = (height - h) / 2;
        build();
    }

    private void bool(List<Line> l, String key, ModConfigSpec.BooleanValue v) {
        l.add(new Line(t(key), () -> t(ClientConfig.get(v) ? "on" : "off"), d -> ClientConfig.set(v, !ClientConfig.get(v)), t(key + ".tip"), null));
    }

    private <E extends Enum<E>> void choice(List<Line> l, String key, ModConfigSpec.EnumValue<E> v) {
        l.add(new Line(t(key), () -> t(key + "." + ClientConfig.get(v).name().toLowerCase(java.util.Locale.ROOT)), d -> {
            E[] all = ClientConfig.get(v).getDeclaringClass().getEnumConstants();
            ClientConfig.set(v, all[Math.floorMod(ClientConfig.get(v).ordinal() + d, all.length)]);
        }, t(key + ".tip"), null));
    }

    private void number(List<Line> l, String key, ModConfigSpec.IntValue v, int min, int max, int step, boolean auto) {
        l.add(new Line(t(key), () -> auto && ClientConfig.get(v) == 0 ? t("auto") : Component.literal("" + ClientConfig.get(v)),
                d -> ClientConfig.set(v, Math.clamp(ClientConfig.get(v) + (long) d * step * (hasShiftDown() ? 5 : 1), min, max)), t(key + ".tip"), null));
    }

    private static final List<String> PANELS = List.of("model", "search", "craft", "accessories");

    /** One of the panels that are open when the inventory opens. The first one can also be "last"; the others can be empty. */
    private void landing(List<Line> l, int n) {
        List<String> now = new ArrayList<>(ClientConfig.get(ClientConfig.LANDING));
        if (n > 0 && (now.isEmpty() || now.get(0).equals("last") || now.size() < n)) return;
        List<String> all = new ArrayList<>(PANELS);
        all.removeAll(now.subList(0, Math.min(n, now.size())));
        all.add(n == 0 ? "last" : "none");
        String is = n < now.size() ? now.get(n) : n == 0 ? "model" : "none";
        l.add(new Line(t("landing." + n), () -> is.equals("last") ? t("start.last") : is.equals("none") ? t("landing.none") : Component.translatable("nexus.pane." + is), d -> {
            String to = all.get(Math.floorMod(all.indexOf(is) + d, all.size()));
            now.remove(to); // the same panel cannot be open twice
            while (now.size() > n) now.remove(now.size() - 1);
            if (!to.equals("none")) now.add(to);
            ClientConfig.set(ClientConfig.LANDING, List.copyOf(now));
        }, t("landing.tip"), null));
    }

    private void build() {
        List<Line> l = new ArrayList<>();
        switch (PARTS[part]) {
            case "look" -> {
                choice(l, "theme", ClientConfig.THEME);
                bool(l, "stations", ClientConfig.STATIONS);
                bool(l, "model", ClientConfig.MODEL);
                bool(l, "effects", ClientConfig.EFFECTS);
                choice(l, "preview", ClientConfig.PREVIEW);
                bool(l, "descriptions", ClientConfig.DESCRIPTIONS);
            }
            case "layout" -> {
                number(l, "scale", ClientConfig.SCALE, 0, 8, 1, true);
                number(l, "rows", ClientConfig.ROWS, 4, 9, 1, false);
                number(l, "offset_x", ClientConfig.OFFSET_X, -400, 400, 4, false);
                number(l, "offset_y", ClientConfig.OFFSET_Y, -200, 200, 4, false);
                for (int i = 0; i < 3; i++) landing(l, i);
                number(l, "panes", ClientConfig.PANES, 1, 3, 1, false);
                bool(l, "pane_adds", ClientConfig.PANE_ADDS);
                bool(l, "accessories_pane", ClientConfig.ACCESSORIES_PANE);
                bool(l, "pack_tabs", ClientConfig.PACK_TABS);
            }
            case "tabs" -> {
                List<String> starts = new ArrayList<>(ClientConfig.order());
                starts.add("last");
                l.add(new Line(t("start"), () -> ClientConfig.get(ClientConfig.START).equals("last") ? t("start.last") : Component.translatable("nexus.tab." + ClientConfig.get(ClientConfig.START)),
                        d -> ClientConfig.set(ClientConfig.START, starts.get(Math.floorMod(starts.indexOf(ClientConfig.get(ClientConfig.START)) + d, starts.size()))), t("start.tip"), null));
                for (String id : ClientConfig.order())
                    l.add(new Line(Component.translatable("nexus.tab." + id), () -> t(ClientConfig.has(ClientConfig.HIDDEN, id) ? "off" : "on"),
                            d -> ClientConfig.toggle(ClientConfig.HIDDEN, id), t("tab.tip"), id));
            }
            case "panels" -> {
                for (Adapters.Entry e : Adapters.ALL)
                    if (Adapters.installed(e)) l.add(new Line(Adapters.name(e),
                            () -> t(Adapters.failures().contains(e.id()) ? "failed" : ClientConfig.has(ClientConfig.OFF, e.id()) ? "off" : "on"),
                            d -> ClientConfig.toggle(ClientConfig.OFF, e.id()), t("panel.tip", Component.translatable("nexus.tab." + e.tab())), null));
            }
            case "search" -> {
                bool(l, "dim", ClientConfig.SEARCH_DIM);
                bool(l, "tooltips", ClientConfig.SEARCH_TOOLTIPS);
                bool(l, "focus", ClientConfig.SEARCH_FOCUS);
                bool(l, "clear_search", ClientConfig.SEARCH_CLEAR);
            }
            default -> {
                bool(l, "replace", ClientConfig.REPLACE);
                if (net.neoforged.fml.ModList.get().isLoaded("backpacked")) bool(l, "backpacks_here", ClientConfig.BACKPACKED);
                var mods = net.neoforged.fml.ModList.get();
                if (mods.isLoaded("tyzs_skills") || mods.isLoaded("legendarysurvivaloverhaul")) bool(l, "others_here", ClientConfig.OTHERS);
                bool(l, "mounts_here", ClientConfig.MOUNTS);
                bool(l, "storage_here", ClientConfig.STORAGE);
                bool(l, "stations_here", ClientConfig.STATIONS_HERE);
                if (mods.isLoaded("brassterminal")) { bool(l, "terminals_here", ClientConfig.TERMINALS); bool(l, "storage_capacity", ClientConfig.CAPACITY); }
                bool(l, "return", ClientConfig.RETURN);
                bool(l, "protect", ClientConfig.PROTECT_LOCKED);
                if (mods.isLoaded("tyzs_skills")) bool(l, "confirm_skills", ClientConfig.CONFIRM_SKILLS);
                if (mods.isLoaded("curios")) { bool(l, "belt_scroll", ClientConfig.BELT_SCROLL); bool(l, "belt_pick", ClientConfig.BELT_PICK); }
                if (mods.isLoaded("diorama")) bool(l, "tool_lines", ClientConfig.TOOL_LINES);
                if (mods.isLoaded("immersiveoverlays")) bool(l, "tool_overlays", ClientConfig.TOOL_OVERLAYS);
                l.add(new Line(t("server"), () -> t("open"), d -> minecraft.setScreen(new ConfigurationScreen(NexusClient.container, this)), t("server.tip"), null));
            }
        }
        lines = l;
        scroll = Math.clamp(scroll, 0, Math.max(0, lines.size() - visible()));
    }

    private int visible() { return (h - 36) / ROW; }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        if (Ui.glass() && minecraft.level != null) g.fill(0, 0, width, height, 0x40000000);
        else super.renderBackground(g, mx, my, partial);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        Ui.sprite(g, "pane", x, y, NAV, h);
        Ui.sprite(g, "panel", x + NAV + 4, y, W - NAV - 4, h);
        Ui.label(g, title, x + 9, y + 10, NAV - 16, Ui.accent());
        for (int i = 0; i < PARTS.length; i++) {
            int by = y + 26 + i * ROW;
            boolean hover = Ui.in(mx, my, x + 6, by, NAV - 12, 18);
            Ui.button(g, x + 6, by, NAV - 12, 18, i == part, hover);
            Ui.label(g, t("part." + PARTS[i]), x + 12, by + 5, NAV - 24, i == part ? Ui.accent() : Ui.text());
        }
        int by = y + h - 26;
        Ui.button(g, x + 6, by, NAV - 12, 18, false, Ui.in(mx, my, x + 6, by, NAV - 12, 18));
        Ui.label(g, Component.translatable("gui.done"), x + 12, by + 5, NAV - 24, Ui.text());

        int lx = x + NAV + 14, lw = W - NAV - 24;
        Ui.label(g, t("part." + PARTS[part]), lx, y + 10, lw, Ui.accent());
        Component tip = null;
        for (int i = scroll; i < Math.min(lines.size(), scroll + visible()); i++) {
            Line n = lines.get(i);
            int ly = y + 26 + (i - scroll) * ROW, bx = lx + lw - 76;
            boolean hover = Ui.in(mx, my, bx, ly, 76, 18);
            Ui.label(g, n.name, lx, ly + 5, lw - 80 - (n.tab == null ? 0 : 34), Ui.text());
            Ui.button(g, bx, ly, 76, 18, false, hover);
            Component v = n.value.get();
            Ui.label(g, v, bx + 38 - Math.min(66, font.width(v)) / 2, ly + 5, 68, Ui.text());
            if (n.tab != null) {
                Ui.button(g, bx - 34, ly, 16, 18, false, Ui.in(mx, my, bx - 34, ly, 16, 18));
                Ui.button(g, bx - 17, ly, 16, 18, false, Ui.in(mx, my, bx - 17, ly, 16, 18));
                g.drawString(font, "\u2191", bx - 29, ly + 5, Ui.text(), false);
                g.drawString(font, "\u2193", bx - 12, ly + 5, Ui.text(), false);
            }
            if (Ui.in(mx, my, lx, ly, lw, 18)) tip = n.tip;
        }
        if (scroll > 0) g.drawString(font, "\u25B2", lx + lw - 6, y + 10, Ui.dim(), false);
        if (scroll + visible() < lines.size()) g.drawString(font, "\u25BC", lx + lw - 6, y + h - 11, Ui.dim(), false);
        if (tip != null) g.renderTooltip(font, font.split(tip, 200), mx, my);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button > 1) return false;
        for (int i = 0; i < PARTS.length; i++)
            if (Ui.in(mx, my, x + 6, y + 26 + i * ROW, NAV - 12, 18)) { part = i; scroll = 0; Ui.click(); build(); return true; }
        if (Ui.in(mx, my, x + 6, y + h - 26, NAV - 12, 18)) { Ui.click(); onClose(); return true; }
        int lx = x + NAV + 14, lw = W - NAV - 24;
        for (int i = scroll; i < Math.min(lines.size(), scroll + visible()); i++) {
            Line n = lines.get(i);
            int ly = y + 26 + (i - scroll) * ROW, bx = lx + lw - 76;
            if (n.tab != null && Ui.in(mx, my, bx - 34, ly, 16, 18)) { move(n.tab, -1); return true; }
            if (n.tab != null && Ui.in(mx, my, bx - 17, ly, 16, 18)) { move(n.tab, 1); return true; }
            if (Ui.in(mx, my, bx, ly, 76, 18)) { Ui.click(); n.change.accept(button == 0 ? 1 : -1); if (minecraft.screen == this) build(); return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void move(String tab, int by) {
        List<String> l = ClientConfig.order();
        int i = l.indexOf(tab), to = i + by;
        if (to < 0 || to >= l.size()) return;
        java.util.Collections.swap(l, i, to);
        ClientConfig.set(ClientConfig.ORDER, l);
        Ui.click();
        build();
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        scroll = Math.clamp(scroll - (long) Math.signum(dy), 0, Math.max(0, lines.size() - visible()));
        return true;
    }

    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
