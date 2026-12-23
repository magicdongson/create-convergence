package dev.convergence.nexus.client.page;

import dev.convergence.nexus.client.Ui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Collects the rows of an information page. Adapters only say what to show; this class draws it and finds what was clicked. */
public final class PageBuilder {
    public static final int WIDTH = 158;

    /** A square with an item or a texture. {@code texture} is drawn 16x16 from a file of texW x texH. */
    public record Cell(ItemStack item, ResourceLocation texture, String corner, List<Component> tip, boolean lit, boolean dim, Runnable click, ItemStack drawn, java.util.function.IntConsumer press) {
        public Cell(ItemStack item, ResourceLocation texture, String corner, List<Component> tip, boolean lit, boolean dim, Runnable click) {
            this(item, texture, corner, tip, lit, dim, click, item, null);
        }
        /** Draws this item but keeps its own tooltip out. */
        public Cell icon(ItemStack s) { return new Cell(item, texture, corner, tip, lit, dim, click, s, press); }
        public static Cell item(ItemStack s, String corner, List<Component> tip, Runnable click) { return new Cell(s, null, corner, tip, false, false, click); }
        public static Cell texture(ResourceLocation t, String corner, List<Component> tip, boolean dim) { return new Cell(ItemStack.EMPTY, t, corner, tip, false, dim, null); }
        public Cell lit(boolean on) { return new Cell(item, texture, corner, tip, on, dim, click, drawn, press); }
        /** Gets the mouse button: 0 left, 1 right, 2 middle. */
        public Cell press(java.util.function.IntConsumer p) { return new Cell(item, texture, corner, tip, lit, dim, click, drawn, p); }
    }

    public record Button(Component label, boolean enabled, Component tip, Runnable click) {
        public static Button of(String key, Runnable click) { return new Button(Component.translatable(key), true, null, click); }
        public Button when(boolean ok, String whyNotKey) { return ok ? this : new Button(label, false, Component.translatable(whyNotKey), click); }
        public Button tip(String key) { return new Button(label, enabled, tip == null ? Component.translatable(key) : tip, click); }
    }

    public static final class Tip {
        public List<Component> lines;
        public ItemStack item = ItemStack.EMPTY;
    }

    public interface Row {
        int height();
        void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip);
        default boolean click(int x, int y, double mx, double my, int button) { return false; }
    }

    private final List<Row> rows = new ArrayList<>();
    private final List<Button> allButtons = new ArrayList<>();
    private int height;

    public void add(Row r) { rows.add(r); height += r.height(); }

    public int height() { return height; }
    public boolean isEmpty() { return rows.isEmpty(); }
    public void addAll(PageBuilder other) { other.rows.forEach(this::add); allButtons.addAll(other.allButtons); }
    /** Used by the test driver. */
    public List<Button> allButtons() { return List.copyOf(allButtons); }

    public PageBuilder header(ItemStack icon, Component title) {
        int top = rows.isEmpty() ? 0 : 5;
        add(new Row() {
            @Override public int height() { return 19 + top; }
            @Override public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
                int ty = y + top, tx = x;
                if (!icon.isEmpty()) { g.renderItem(icon, x, ty); tx += 20; }
                Ui.label(g, title, tx, ty + 5, x + WIDTH - tx, Ui.accent());
                g.fill(x, ty + 17, x + WIDTH, ty + 18, Ui.dark() ? 0xFF4D4943 : 0xFF8B8B8B);
            }
        });
        return this;
    }

    public PageBuilder text(Component c) { return text(c, Ui.dim()); }

    public PageBuilder text(Component c, int color) {
        List<FormattedCharSequence> lines = Minecraft.getInstance().font.split(c, WIDTH);
        add(new Row() {
            @Override public int height() { return lines.size() * 10 + 1; }
            @Override public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
                for (int i = 0; i < lines.size(); i++) g.drawString(f, lines.get(i), x, y + 1 + i * 10, color, Ui.glass());
            }
        });
        return this;
    }

    /** Room the name keeps when a long value is squeezed next to it. */
    private static final int NAME = 36;

    /** Two texts on one line: a name on the left and a value on the right. A value that is too long goes on its own lines below. */
    public PageBuilder pair(Component name, Component value) { return pair(name, value, Ui.text()); }

    public PageBuilder pair(Component name, Component value, int color) {
        Font font = Minecraft.getInstance().font;
        int w = font.width(value);
        if (w > WIDTH - 6 - Math.min(font.width(name), NAME)) {
            List<FormattedCharSequence> lines = font.split(value, WIDTH - 8);
            add(new Row() {
                @Override public int height() { return 11 + lines.size() * 10; }
                @Override public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
                    Ui.label(g, name, x, y + 1, WIDTH, Ui.dim());
                    for (int i = 0; i < lines.size(); i++) g.drawString(f, lines.get(i), x + 8, y + 11 + i * 10, color, Ui.glass());
                }
            });
            return this;
        }
        add(new Row() {
            @Override public int height() { return 10; }
            @Override public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
                Ui.label(g, name, x, y + 1, WIDTH - w - 6, Ui.dim());
                g.drawString(f, value, x + WIDTH - w, y + 1, color, Ui.glass());
            }
        });
        return this;
    }

    public PageBuilder bar(Component name, Component value, float fraction, int argb, Component... tips) {
        return meter(name, value, tips, (g, x, y) -> Ui.bar(g, x, y, WIDTH, 6, fraction, argb));
    }

    /** A scale from cold to hot with a marker at the value and a small notch at the value it moves towards (below 0: none). */
    public PageBuilder gauge(Component name, Component value, float at, float target, Component... tips) {
        return meter(name, value, tips, (g, x, y) -> Ui.gauge(g, x, y, WIDTH, at, target));
    }

    private interface Meter { void draw(GuiGraphics g, int x, int y); }

    private PageBuilder meter(Component name, Component value, Component[] tips, Meter m) {
        add(new Row() {
            @Override public int height() { return 18; }
            @Override public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
                int w = Math.min(f.width(value), WIDTH - 6 - Math.min(f.width(name), NAME));
                Ui.label(g, name, x, y + 1, WIDTH - w - 6, Ui.dim());
                Ui.label(g, value, x + WIDTH - w, y + 1, w, Ui.text());
                m.draw(g, x, y + 10);
                if (tips.length > 0 && Ui.in(mx, my, x, y, WIDTH, 17)) tip.lines = List.of(tips);
            }
        });
        return this;
    }

    public PageBuilder cells(List<Cell> cells) {
        if (cells.isEmpty()) return this;
        final int cols = 8, step = 19;
        List<Cell> list = List.copyOf(cells);
        add(new Row() {
            @Override public int height() { return (list.size() + cols - 1) / cols * step + 3; }
            @Override public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
                for (int i = 0; i < list.size(); i++) {
                    int cx = x + i % cols * step, cy = y + 1 + i / cols * step;
                    Cell c = list.get(i);
                    Ui.slot(g, cx, cy);
                    if (c.lit) g.renderOutline(cx, cy, 18, 18, Ui.accent());
                    if (c.dim) g.setColor(0.45f, 0.45f, 0.45f, 1f);
                    if (c.texture != null) g.blit(c.texture, cx + 1, cy + 1, 0f, 0f, 16, 16, 16, 16);
                    else if (!c.drawn.isEmpty()) g.renderItem(c.drawn, cx + 1, cy + 1);
                    g.setColor(1f, 1f, 1f, 1f);
                    if (c.corner != null && !c.corner.isEmpty()) Ui.corner(g, c.corner, cx + 17, cy + 17, 0xFFFFFFFF);
                    if (Ui.in(mx, my, cx, cy, 18, 18)) {
                        g.fill(cx + 1, cy + 1, cx + 17, cy + 17, 0x40FFFFFF);
                        tip.lines = c.tip == null ? List.of() : c.tip;
                        tip.item = c.item;
                    }
                }
            }
            @Override public boolean click(int x, int y, double mx, double my, int button) {
                for (int i = 0; i < list.size(); i++) {
                    if (!Ui.in(mx, my, x + i % cols * step, y + 1 + i / cols * step, 18, 18)) continue;
                    if (list.get(i).press != null) { list.get(i).press.accept(button); return true; }
                    if (list.get(i).click == null || button != 0) return false;
                    list.get(i).click.run();
                    return true;
                }
                return false;
            }
        });
        return this;
    }

    public PageBuilder buttons(Button... bs) {
        allButtons.addAll(List.of(bs));
        for (int from = 0; from < bs.length; from += 2) {
            Button[] pair = java.util.Arrays.copyOfRange(bs, from, Math.min(bs.length, from + 2));
            int w = pair.length == 1 ? WIDTH : (WIDTH - 4) / 2;
            add(new Row() {
                @Override public int height() { return 21; }
                @Override public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
                    for (int i = 0; i < pair.length; i++) {
                        int bx = x + i * (w + 4);
                        boolean hover = Ui.in(mx, my, bx, y + 1, w, 18);
                        Ui.button(g, bx, y + 1, w, 18, false, hover && pair[i].enabled);
                        int tw = Math.min(f.width(pair[i].label), w - 10);
                        Ui.label(g, pair[i].label, bx + (w - tw) / 2, y + 6, w - 9, pair[i].enabled ? Ui.text() : Ui.dim() & 0x90FFFFFF);
                        if (hover && (pair[i].tip != null || f.width(pair[i].label) > w - 9))
                            tip.lines = pair[i].tip == null ? List.of(pair[i].label) : List.of(pair[i].label, pair[i].tip.copy().withStyle(net.minecraft.ChatFormatting.GRAY));
                    }
                }
                @Override public boolean click(int x, int y, double mx, double my, int button) {
                    if (button != 0) return false;
                    for (int i = 0; i < pair.length; i++) {
                        if (!Ui.in(mx, my, x + i * (w + 4), y + 1, w, 18) || !pair[i].enabled) continue;
                        Ui.click();
                        pair[i].click.run();
                        return true;
                    }
                    return false;
                }
            });
        }
        return this;
    }

    public void draw(GuiGraphics g, int x, int y, int top, int bottom, int mx, int my, Tip tip) {
        Font f = Minecraft.getInstance().font;
        boolean inside = my >= top && my < bottom;
        for (Row r : rows) {
            if (y + r.height() > top && y < bottom) r.draw(g, f, x, y, inside ? mx : -1000, inside ? my : -1000, tip);
            y += r.height();
        }
    }

    boolean click(int x, int y, double mx, double my, int button) {
        for (Row r : rows) {
            if (my >= y && my < y + r.height()) return r.click(x, y, mx, my, button);
            y += r.height();
        }
        return false;
    }
}
