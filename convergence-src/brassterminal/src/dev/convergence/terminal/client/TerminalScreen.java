package dev.convergence.terminal.client;

import dev.convergence.terminal.TerminalMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Brass-themed storage grid with search, sorting and scrolling, drawn from textures/gui/terminal.png. */
public class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("brassterminal", "textures/gui/terminal.png");
    private static final int TEXT = 0xFFE6D2A0, LABEL = 0xFF2A1C0C, MUTED = 0xFF5A4326;
    private static final String[] SORT_NAME = {"Amount", "Name", "Mod"};

    // Remembered for the session (static survives closing and reopening the screen).
    private static int sortMode;
    private static boolean sortReverse;
    private static String savedSearch = "";

    private EditBox search;
    private IconButton sortBtn;
    private int scrollRow, seenRevision = -1;
    private boolean dragging;
    private String lastQuery = "";
    private final List<TerminalMenuEntry> view = new ArrayList<>();

    private record TerminalMenuEntry(ItemStack stack, long count) {}

    /** 12x12 sprite button with an 8x8 icon from the atlas; accepts left and right clicks. */
    private static final class IconButton extends AbstractWidget {
        final java.util.function.IntConsumer action;
        int iconU, iconV = 52;
        java.util.function.IntSupplier pip = () -> -1; // 0 = up, 1 = down, -1 = none

        IconButton(int x, int y, int iconU, java.util.function.IntConsumer action) {
            super(x, y, 12, 12, Component.empty());
            this.iconU = iconU;
            this.action = action;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
            int u = !active ? 36 : isHoveredOrFocused() ? 12 : 0;
            g.blit(TEX, getX(), getY(), u, 40, 12, 12);
            int off = active && isHoveredOrFocused() ? 0 : 0;
            g.blit(TEX, getX() + 2, getY() + 2 + off, iconU, iconV, 8, 8);
            int p = pip.getAsInt();
            if (p >= 0) g.blit(TEX, getX() + 7, getY() + 8, 56 + p * 6, 52, 5, 3);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (active && visible && (button == 0 || button == 1) && clicked(mx, my)) {
                playDownSound(Minecraft.getInstance().getSoundManager());
                action.accept(button);
                return true;
            }
            return false;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    public TerminalScreen(TerminalMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 194;
        imageHeight = menu.height;
        inventoryLabelY = menu.invLabelY;
        titleLabelY = 6;
    }

    @Override
    protected void init() {
        super.init();
        search = new EditBox(font, leftPos + 84, topPos + 6, 86, 10, Component.literal("Search"));
        search.setBordered(false);
        search.setTextColor(TEXT);
        search.setMaxLength(64);
        search.setHint(Component.literal("Search…  (@mod)").withStyle(ChatFormatting.DARK_GRAY));
        search.setValue(savedSearch);
        search.setResponder(v -> savedSearch = v);
        addRenderableWidget(search);

        sortBtn = new IconButton(leftPos + 176, topPos + 4, 0, b -> {
            if (b == 1) sortReverse = !sortReverse;
            else sortMode = (sortMode + 1) % 3;
            updateSortButton();
            rebuild();
        });
        sortBtn.pip = () -> ((sortMode == 0) == sortReverse) ? 0 : 1;
        addRenderableWidget(sortBtn);
        updateSortButton();

        IconButton store = new IconButton(leftPos + 158, topPos + menu.invLabelY - 2, 24, b -> menu.sendClick(ItemStack.EMPTY, 3));
        store.setTooltip(Tooltip.create(Component.literal("Store inventory\nMoves everything except your hotbar into the network.")));
        addRenderableWidget(store);
        if (menu.crafting) {
            IconButton clear = new IconButton(leftPos + 12, topPos + menu.craftY, 32, b -> menu.sendClick(ItemStack.EMPTY, 4));
            clear.setTooltip(Tooltip.create(Component.literal("Clear grid\nReturns the crafting grid to storage.")));
            addRenderableWidget(clear);
        }
    }

    private void updateSortButton() {
        sortBtn.iconU = sortMode * 8;
        String order = switch (sortMode) {
            case 0 -> sortReverse ? "lowest first" : "highest first";
            default -> sortReverse ? "Z to A" : "A to Z";
        };
        sortBtn.setTooltip(Tooltip.create(Component.literal("Sort: " + SORT_NAME[sortMode] + " (" + order + ")\n"
                + "Left-click: Amount / Name / Mod\nRight-click: reverse order")));
    }

    // ------------------------------------------------------------------ data
    private void rebuild() {
        view.clear();
        String q = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        boolean byMod = q.startsWith("@");
        String needle = byMod ? q.substring(1) : q;
        for (var e : menu.entries) {
            if (!needle.isEmpty()) {
                String hay = byMod ? BuiltInRegistries.ITEM.getKey(e.stack().getItem()).getNamespace()
                        : e.stack().getHoverName().getString().toLowerCase(Locale.ROOT);
                if (!hay.contains(needle)) continue;
            }
            view.add(new TerminalMenuEntry(e.stack(), e.count()));
        }
        Comparator<TerminalMenuEntry> name = Comparator.comparing(e -> e.stack().getHoverName().getString());
        view.sort(switch (sortMode) {
            case 1 -> name;
            case 2 -> Comparator.<TerminalMenuEntry, String>comparing(e -> BuiltInRegistries.ITEM.getKey(e.stack().getItem()).toString());
            default -> Comparator.<TerminalMenuEntry>comparingLong(e -> -e.count()).thenComparing(name);
        });
        if (sortReverse) java.util.Collections.reverse(view);
        scrollRow = Math.min(scrollRow, maxScroll());
    }

    private int totalRows() {
        return (view.size() + TerminalMenu.COLS - 1) / TerminalMenu.COLS;
    }

    private int maxScroll() {
        return Math.max(0, totalRows() - menu.rows);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (menu.revision != seenRevision || !search.getValue().equals(lastQuery)) {
            seenRevision = menu.revision;
            lastQuery = search.getValue();
            rebuild();
        }
    }

    // ------------------------------------------------------------------ drawing
    private static void tex(GuiGraphics g, int x, int y, int w, int h, int u, int v, int uw, int vh) {
        g.blit(TEX, x, y, w, h, u, v, uw, vh, 256, 256);
    }

    /** Stretch a 16x16-ish sprite as a 9-slice with the given border. */
    private static void nine(GuiGraphics g, int x, int y, int w, int h, int u, int v, int sw, int sh, int b) {
        int mw = w - 2 * b, mh = h - 2 * b, smw = sw - 2 * b, smh = sh - 2 * b;
        tex(g, x, y, b, b, u, v, b, b);
        tex(g, x + w - b, y, b, b, u + sw - b, v, b, b);
        tex(g, x, y + h - b, b, b, u, v + sh - b, b, b);
        tex(g, x + w - b, y + h - b, b, b, u + sw - b, v + sh - b, b, b);
        tex(g, x + b, y, mw, b, u + b, v, smw, b);
        tex(g, x + b, y + h - b, mw, b, u + b, v + sh - b, smw, b);
        tex(g, x, y + b, b, mh, u, v + b, b, smh);
        tex(g, x + w - b, y + b, b, mh, u + sw - b, v + b, b, smh);
        tex(g, x + b, y + b, mw, mh, u + b, v + b, smw, smh);
    }

    private static void slot(GuiGraphics g, int x, int y) {
        g.blit(TEX, x - 1, y - 1, 32, 0, 18, 18);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        int x = leftPos, y = topPos;
        nine(g, x, y, imageWidth, imageHeight, 0, 0, 16, 16, 5);
        nine(g, x + 4, y + 18, imageWidth - 8, menu.rows * 18 + 4, 16, 0, 16, 16, 2);       // storage well
        nine(g, x + 80, y + 4, 92, 13, 0, 16, 16, 16, 2);                                    // search inset
        for (int r = 0; r < menu.rows; r++)
            for (int c = 0; c < TerminalMenu.COLS; c++) slot(g, x + TerminalMenu.GRID_X + c * 18, y + TerminalMenu.GRID_Y + r * 18);
        // scrollbar
        int sx = x + 174, sy = y + TerminalMenu.GRID_Y - 1, sh = menu.rows * 18;
        nine(g, sx, sy, 12, sh, 16, 16, 12, 16, 2);
        int knobH = 15, max = maxScroll();
        int ky = sy + (max == 0 ? 0 : (int) ((sh - knobH) * (scrollRow / (float) max)));
        boolean overBar = mx >= sx && mx < sx + 12 && my >= sy && my < sy + sh;
        g.blit(TEX, sx + 1, max == 0 ? sy : ky, max == 0 ? 52 : (dragging || overBar) ? 42 : 32, 18, 10, 15);
        if (menu.crafting) {
            nine(g, x + 4, y + menu.craftY - 1, imageWidth - 8, 57, 16, 0, 16, 16, 2);
            for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) slot(g, x + 30 + c * 18, y + menu.craftY + r * 18);
            g.blit(TEX, x + 96, y + menu.craftY + 20, 0, 64, 22, 14);
            g.blit(TEX, x + 119, y + menu.craftY + 13, 24, 64, 26, 26);
            slot(g, x + 124, y + menu.craftY + 18);
        }
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) slot(g, x + 8 + c * 18, y + menu.invY + r * 18);
        for (int c = 0; c < 9; c++) slot(g, x + 8 + c * 18, y + menu.invY + 58);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, titleLabelX, titleLabelY, LABEL, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL, false);
        // item / type readout, right-aligned before the store button
        long total = 0;
        for (var e : view) total += e.count();
        String info = String.format("%,d items · %,d types", total, view.size());
        if (font.width(info) * 0.75f > 92) info = shortCount(total) + " items · " + view.size() + " types";
        float w = font.width(info) * 0.75f;
        g.pose().pushPose();
        g.pose().translate(154 - w, inventoryLabelY + 1, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.drawString(font, info, 0, 0, MUTED, false);
        g.pose().popPose();
        if (view.isEmpty() && menu.revision > 0) {
            int cx = TerminalMenu.GRID_X + TerminalMenu.COLS * 9, cy = TerminalMenu.GRID_Y + menu.rows * 9 - 8;
            boolean none = menu.entries.isEmpty();
            String msg = none ? "No storage connected" : "No matching items";
            g.drawString(font, msg, cx - font.width(msg) / 2, cy, 0xFF8F7A5A, false);
            String sub = none ? "Link inventories with Storage Links" : "Try a different search";
            g.drawString(font, sub, cx - font.width(sub) / 2, cy + 11, 0xFF5E4E38, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        int hovered = cellAt(mx, my);
        int start = scrollRow * TerminalMenu.COLS;
        for (int i = 0; i < menu.rows * TerminalMenu.COLS; i++) {
            int idx = start + i;
            if (idx >= view.size()) break;
            var e = view.get(idx);
            int ix = leftPos + TerminalMenu.GRID_X + (i % TerminalMenu.COLS) * 18;
            int iy = topPos + TerminalMenu.GRID_Y + (i / TerminalMenu.COLS) * 18;
            g.renderItem(e.stack(), ix, iy);
            String c = shortCount(e.count());
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.pose().scale(0.5f, 0.5f, 1);
            g.drawString(font, c, (ix + 16) * 2 - font.width(c) - 1, (iy + 12) * 2, 0xFFFFFFFF, true);
            g.pose().popPose();
            if (i == hovered) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 250);
                g.blit(TEX, ix - 1, iy - 1, 50, 0, 18, 18);
                g.pose().popPose();
            }
        }
        if (hovered >= 0 && start + hovered < view.size() && menu.getCarried().isEmpty()) {
            var e = view.get(start + hovered);
            List<Component> tip = new ArrayList<>(Screen.getTooltipFromItem(minecraft, e.stack()));
            tip.add(1, Component.literal(String.format("Stored: %,d", e.count())).withStyle(ChatFormatting.GOLD));
            g.renderComponentTooltip(font, tip, mx, my);
        } else renderTooltip(g, mx, my);
    }

    static String shortCount(long n) {
        if (n < 1000) return Long.toString(n);
        if (n < 10_000) return String.format("%.1fk", n / 1000.0);
        if (n < 1_000_000) return (n / 1000) + "k";
        if (n < 10_000_000) return String.format("%.1fM", n / 1_000_000.0);
        if (n < 1_000_000_000) return (n / 1_000_000) + "M";
        return (n / 1_000_000_000) + "B";
    }

    // ------------------------------------------------------------------ input
    /** Index (0..rows*cols-1) of the grid cell under the mouse, or -1. */
    private int cellAt(double mx, double my) {
        int gx = (int) mx - leftPos - TerminalMenu.GRID_X, gy = (int) my - topPos - TerminalMenu.GRID_Y;
        if (gx < 0 || gy < 0 || gx >= TerminalMenu.COLS * 18 || gy >= menu.rows * 18) return -1;
        return (gy / 18) * TerminalMenu.COLS + gx / 18;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int cell = cellAt(mx, my);
        if (cell >= 0) {
            int idx = scrollRow * TerminalMenu.COLS + cell;
            ItemStack proto = idx < view.size() ? view.get(idx).stack() : ItemStack.EMPTY;
            boolean carrying = !menu.getCarried().isEmpty();
            int action;
            if (carrying) action = button == 1 ? 5 : 0;              // insert one / insert all
            else if (hasShiftDown()) action = 2;                      // straight to inventory
            else action = button == 1 ? 1 : button == 2 ? 5 : 0;      // half / one / stack
            if (carrying || !proto.isEmpty()) menu.sendClick(proto, action);
            return true;
        }
        int sx = leftPos + 174, sy = topPos + TerminalMenu.GRID_Y - 1;
        if (mx >= sx && mx < sx + 12 && my >= sy && my < sy + menu.rows * 18) {
            dragging = true;
            scrollTo(my);
            return true;
        }
        if (button == 1 && search.isMouseOver(mx, my)) {
            search.setValue("");
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            scrollTo(my);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    private void scrollTo(double my) {
        int sy = topPos + TerminalMenu.GRID_Y - 1, sh = menu.rows * 18;
        float f = (float) ((my - sy - 7) / (sh - 15));
        scrollRow = Math.round(Math.max(0, Math.min(1, f)) * maxScroll());
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (mx >= leftPos && mx < leftPos + imageWidth && my >= topPos && my < topPos + TerminalMenu.GRID_Y + menu.rows * 18) {
            scrollRow = Math.max(0, Math.min(maxScroll(), scrollRow - (int) Math.signum(sy)));
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (search.isFocused() && key != 256) return search.keyPressed(key, scan, mods) || true;
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (search.isFocused()) return search.charTyped(c, mods);
        return super.charTyped(c, mods);
    }
}
