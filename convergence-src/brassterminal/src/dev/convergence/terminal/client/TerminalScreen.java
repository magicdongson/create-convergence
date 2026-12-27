package dev.convergence.terminal.client;

import dev.convergence.terminal.Payloads;
import dev.convergence.terminal.TerminalMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;


/** Brass-themed storage grid with search, sorting and scrolling, drawn from textures/gui/terminal.png. */
public class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("brassterminal", "textures/gui/terminal.png");
    private static final int TEXT = 0xFFE6D2A0, LABEL = 0xFF2A1C0C;

    private EditBox search;
    private IconButton sortBtn, linkBtn;
    private int scrollRow;
    private boolean dragging;
    private final TerminalView view;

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
        view = new TerminalView(menu);
        imageWidth = 194;
        imageHeight = menu.height;
        inventoryLabelY = menu.invLabelY;
        titleLabelY = 6;
    }

    @Override
    protected void init() {
        super.init();
        search = new EditBox(font, leftPos + 9, topPos + 21, 110, 10, Component.translatable("brassterminal.search"));
        search.setBordered(false);
        search.setTextColor(TEXT);
        search.setMaxLength(256);
        search.setHint(Component.translatable("brassterminal.search.hint").withStyle(ChatFormatting.DARK_GRAY));
        search.setValue(TerminalView.query());
        search.setResponder(TerminalView::query);
        addRenderableWidget(search);

        int right = leftPos + imageWidth - 18;
        sortBtn = addRenderableWidget(new IconButton(right, topPos + 4, 0, b -> { view.nextSort(b == 1); names(); clampScroll(); }));
        sortBtn.pip = () -> TerminalView.sortDown() ? 1 : 0;
        if (TerminalView.canLink()) linkBtn = addRenderableWidget(new IconButton(right - 14, topPos + 4, 104, b -> { TerminalView.toggleLink(); search.setValue(TerminalView.query()); names(); }));
        names();

        int y = topPos + menu.invLabelY - 3;
        button(right - 42, y, 120, "store_all", b -> view.bulk(Payloads.STORE_ALL));
        button(right - 28, y, 88, "store_matching", b -> view.bulk(Payloads.STORE_MATCHING));
        button(right - 14, y, 96, "restock", b -> view.bulk(Payloads.RESTOCK));
        button(right, y, 80, "tidy", b -> view.bulk(Payloads.TIDY));
        if (menu.crafting) button(leftPos + 12, topPos + menu.craftY, 32, "clear", b -> menu.sendClick(ItemStack.EMPTY, Payloads.CLEAR_GRID)).active = true;
    }

    private IconButton button(int x, int y, int icon, String key, java.util.function.IntConsumer action) {
        IconButton b = addRenderableWidget(new IconButton(x, y, icon, action));
        b.setTooltip(tip(Component.translatable("brassterminal." + key), "brassterminal." + key + ".hint"));
        b.active = TerminalMenu.serverIsNew();
        return b;
    }

    private static Tooltip tip(Component name, String hint) {
        return Tooltip.create(name.copy().append("\n").append(Component.translatable(hint).withStyle(ChatFormatting.GRAY)));
    }

    private void names() {
        sortBtn.iconU = TerminalView.sortMode() * 8;
        sortBtn.setTooltip(tip(TerminalView.sortName(), "brassterminal.sort.hint"));
        if (linkBtn == null) return;
        linkBtn.iconU = TerminalView.linked() ? 104 : 112;
        linkBtn.setTooltip(tip(Component.translatable(TerminalView.linked() ? "brassterminal.link.on" : "brassterminal.link.off"), "brassterminal.link.hint"));
    }

    private int maxScroll() {
        return Math.max(0, (view.list().size() + TerminalMenu.COLS - 1) / TerminalMenu.COLS - menu.rows);
    }
    private void clampScroll() { scrollRow = Math.clamp(scrollRow, 0, maxScroll()); }

    /** The stored item under the mouse. */
    ItemStack stackAt(double mx, double my) {
        int i = cellAt(mx, my);
        i = i < 0 ? -1 : scrollRow * TerminalMenu.COLS + i;
        return i >= 0 && i < view.list().size() ? view.list().get(i).stack() : ItemStack.EMPTY;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (view.tick()) clampScroll();
        if (!search.getValue().equals(TerminalView.query())) search.setValue(TerminalView.query()); // typed in EMI's own box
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
        nine(g, x + 4, y + TerminalMenu.GRID_Y - 3, imageWidth - 8, menu.rows * 18 + 4, 16, 0, 16, 16, 2); // storage well
        nine(g, x + 4, y + 18, imageWidth - 8, 13, 0, 16, 16, 16, 2);                                    // search inset
        for (int r = 0; r < menu.rows; r++)
            for (int c = 0; c < TerminalMenu.COLS; c++) slot(g, x + TerminalMenu.GRID_X + c * 18, y + TerminalMenu.GRID_Y + r * 18);
        if (bar()) CapacityBar.draw(g, menu.stats, x + 8, y + 15, imageWidth - 50, 2);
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

    private boolean bar() { return menu.stats != null && menu.stats.places() > 0 && CapacityBar.on(); }
    private boolean overBar(int mx, int my) { return bar() && mx >= leftPos + 8 && mx < leftPos + imageWidth - 42 && my >= topPos + 4 && my < topPos + 18; }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, titleLabelX, titleLabelY, LABEL, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL, false);
        // how much is shown, at the right end of the search row
        String info = Component.translatable("brassterminal.info", TerminalView.shortCount(view.total()), String.format("%,d", view.list().size())).getString();
        float w = font.width(info) * 0.75f;
        search.setWidth((int) (imageWidth - 22 - w));
        g.pose().pushPose();
        g.pose().translate(imageWidth - 9 - w, 22, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.drawString(font, info, 0, 0, 0xFF8F7A5A, false);
        g.pose().popPose();
        if (view.list().isEmpty() && view.loaded()) {
            int cx = TerminalMenu.GRID_X + TerminalMenu.COLS * 9, cy = TerminalMenu.GRID_Y + menu.rows * 9 - 8;
            boolean none = view.noStorage();
            Component msg = Component.translatable(none ? "brassterminal.none" : "brassterminal.nothing");
            g.drawString(font, msg, cx - font.width(msg) / 2, cy, 0xFF8F7A5A, false);
            Component sub = Component.translatable(none ? "brassterminal.none.hint" : "brassterminal.nothing.hint");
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
            if (idx >= view.list().size()) break;
            var e = view.list().get(idx);
            int ix = leftPos + TerminalMenu.GRID_X + (i % TerminalMenu.COLS) * 18;
            int iy = topPos + TerminalMenu.GRID_Y + (i / TerminalMenu.COLS) * 18;
            g.renderItem(e.stack(), ix, iy);
            String c = TerminalView.shortCount(e.count());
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
        if (hovered >= 0 && start + hovered < view.list().size() && menu.getCarried().isEmpty()) {
            var e = view.list().get(start + hovered);
            g.renderTooltip(font, TerminalView.tooltip(e), e.stack().getTooltipImage(), e.stack(), mx, my);
        } else if (overBar(mx, my) && menu.getCarried().isEmpty()) g.renderComponentTooltip(font, CapacityBar.tip(menu.stats), mx, my);
        else renderTooltip(g, mx, my);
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
        if (cellAt(mx, my) >= 0) {
            search.setFocused(false);
            setFocused(null);
            view.click(stackAt(mx, my), button, hasShiftDown());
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
        fromSlot = button == 0 && menu.getCarried().isEmpty() && hoveredSlot != null && hoveredSlot.hasItem() && !hasShiftDown();
        return super.mouseClicked(mx, my, button);
    }

    /** The left button went down on an item in a slot: letting go over the list stores it. */
    private boolean fromSlot;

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
        if (fromSlot && button == 0 && cellAt(mx, my) >= 0) view.click(ItemStack.EMPTY, 0, false);
        if (button == 0) fromSlot = false;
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
