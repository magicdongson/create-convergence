package dev.convergence.craftingtree;

import dev.convergence.craftingtree.Tree.Box;
import dev.convergence.craftingtree.Tree.Branch;
import dev.convergence.craftingtree.Tree.Card;
import dev.convergence.craftingtree.Tree.Cell;
import dev.convergence.nexus.client.Ui;
import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.runtime.EmiHistory;
import dev.emi.emi.runtime.EmiReloadManager;
import dev.emi.emi.screen.RecipeScreen;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;

/** Draws the tree and takes the clicks. Boxes are drawn in tree coordinates; `zoom` and `panX/panY` bring them to the screen. */
public final class TreeScreen extends Screen {
    private static final int BAR = 24, COLS = 9, ROWS = 6;
    /** Something to click, noted while drawing. In tree coordinates, or on the screen for the bar. */
    private record Hit(boolean fixed, float x, float y, float w, float h, Click click, EmiIngredient what, List<Component> tip) { }
    private interface Click { void at(int button, boolean shift); }

    private static boolean showMade = true, showUsed = true;
    private final Screen parent;
    private final Deque<EmiStack> before = new ArrayDeque<>();
    private Tree tree;
    private EmiStack wanted;
    private double panX, panY, goX, goY;
    private boolean going;
    private float zoom = 1;
    private long last;
    private List<Hit> hits = new ArrayList<>(), drawn = new ArrayList<>();
    private Hit over;
    private Box flash;
    private long flashUntil;
    private boolean dragging;
    /** What was just opened: brought into view once it is read. */
    private Box follow;
    private boolean fit;
    private EditBox search;
    private List<EmiStack> index = List.of(), found = new ArrayList<>();
    private int indexAt, scroll;
    private String query = "";

    TreeScreen(Screen parent, EmiStack item) {
        super(Component.translatable("craftingtree.title"));
        this.parent = parent;
        wanted = item == null || item.isEmpty() ? null : item.copy().setAmount(1);
    }

    private static Component t(String k, Object... a) { return Component.translatable("craftingtree." + k, a); }

    @Override
    protected void init() {
        String was = search == null ? "" : search.getValue();
        boolean first = search == null;
        search = new EditBox(font, 32, 8, searchW() - 26, 10, t("search"));
        search.setBordered(false);
        search.setMaxLength(80);
        search.setHint(t("search").copy().withStyle(ChatFormatting.DARK_GRAY));
        search.setValue(was);
        search.setResponder(this::look);
        addWidget(search);
        if (first) { center(); if (wanted == null) focusSearch(true); }
    }

    private int searchW() { return Math.min(172, width / 3); }
    private void focusSearch(boolean on) { setFocused(on ? search : null); search.setFocused(on); if (on) look(search.getValue()); }
    private void center() { panX = goX = width / 2.0; panY = goY = (height + BAR) / 2.0; going = false; }

    /** Makes this item the middle of the tree. */
    void root(EmiStack s) {
        if (tree != null && !tree.item.isEqual(s)) before.push(tree.item);
        show(s);
    }

    private void show(EmiStack s) {
        wanted = s.copy().setAmount(1);
        tree = null;
        focusSearch(false);
        center();
    }

    private void back() { if (!before.isEmpty()) { Ui.click(); show(before.pop()); } }

    // ---- search ----

    private void look(String s) {
        query = s.strip().toLowerCase(Locale.ROOT);
        scroll = 0;
        found = new ArrayList<>();
        indexAt = 0;
        if (query.isEmpty()) {
            index = List.of();
            for (var i : minecraft.player.getInventory().items) {
                EmiStack e = EmiStack.of(i).setAmount(1);
                if (!i.isEmpty() && found.stream().noneMatch(f -> f.isEqual(e))) found.add(e);
            }
        } else index = EmiApi.getIndexStacks();
    }

    @Override
    public void tick() {
        long until = System.nanoTime() + 4_000_000;
        String[] words = query.split("\\s+");
        while (indexAt < index.size()) {
            EmiStack s = index.get(indexAt++);
            String name = s.getName().getString().toLowerCase(Locale.ROOT);
            boolean ok = true;
            for (String w : words) ok &= w.startsWith("@") ? s.getId().getNamespace().contains(w.substring(1)) : name.contains(w);
            if (ok) found.add(s);
            if ((indexAt & 63) == 0 && System.nanoTime() > until) break;
        }
        if (indexAt >= index.size() && !query.isEmpty() && index.size() > 0) { // whole names first, then short ones
            found.sort(java.util.Comparator.comparingInt(s -> { String n = s.getName().getString().toLowerCase(Locale.ROOT); return n.equals(query) ? 0 : n.startsWith(query) ? n.length() : 1000 + n.length(); }));
            index = List.of();
        }
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g, mx, my, partial);
        g.fill(0, BAR, width, height, Ui.dark() ? 0xB0060608 : 0xB0C6C6C6);
        long now = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(.1f, (now - last) / 1e9f), ease = 1 - (float) Math.exp(-14 * dt);
        last = now;
        drawn = new ArrayList<>();
        boolean ready = EmiReloadManager.isLoaded();
        if (ready && tree != null && tree.manager != EmiApi.getRecipeManager()) { wanted = tree.item; tree = null; } // recipes were reloaded
        if (ready && tree == null && wanted != null) tree = new Tree(wanted, showMade, showUsed);
        if (tree != null) {
            tree.work();
            if (follow != null && !tree.busy()) show();
            tree.boxes(b -> b.move(ease));
            if (going) {
                panX += (goX - panX) * ease;
                panY += (goY - panY) * ease;
                going = Math.abs(goX - panX) + Math.abs(goY - panY) > .5;
            }
            drawTree(g, partial);
        } else {
            Component c = t(wanted != null ? "loading" : "pick");
            Ui.label(g, c, width / 2 - Math.min(width - 20, font.width(c)) / 2, height / 2, width - 20, Ui.text());
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        drawBar(g, mx, my, partial);
        g.pose().popPose();
        hits = drawn;
        over = dragging ? null : at(mx, my);
        if (over != null) drawTip(g, mx, my);
    }

    private Hit at(double mx, double my) {
        double wx = (mx - panX) / zoom, wy = (my - panY) / zoom;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!h.fixed && my < BAR) continue;
            double x = h.fixed ? mx : wx, y = h.fixed ? my : wy;
            if (x >= h.x && y >= h.y && x < h.x + h.w && y < h.y + h.h) return h;
        }
        return null;
    }

    private void drawTip(GuiGraphics g, int mx, int my) {
        List<ClientTooltipComponent> l = new ArrayList<>();
        if (over.what != null) l.addAll(over.what.getTooltip());
        for (Component c : over.tip) l.add(ClientTooltipComponent.create(c.getVisualOrderText()));
        if (l.isEmpty()) return;
        g.pose().pushPose();
        g.pose().translate(0, 0, 500);
        EmiRenderHelper.drawTooltip(this, EmiDrawContext.wrap(g), l, mx, my);
        g.pose().popPose();
    }

    private boolean visible(float x, float y, float w, float h) {
        return panX + (x + w) * zoom > 0 && panX + x * zoom < width && panY + (y + h) * zoom > BAR && panY + y * zoom < height;
    }

    private void drawTree(GuiGraphics g, float partial) {
        g.enableScissor(0, BAR, width, height);
        g.pose().pushPose();
        g.pose().translate(panX, panY, 0);
        g.pose().scale(zoom, zoom, 1);
        List<Runnable> above = new ArrayList<>();
        tree.boxes(b -> {
            if (b instanceof Branch n) {
                Box from = n.owner == null ? tree.root : n.owner;
                float fy = from.y + from.h / 2f;
                if (n.owner != null) for (var e : n.owner.open.entrySet()) if (e.getValue() == n) fy = n.owner.y + n.owner.cells.get(e.getKey()).dy() + 9;
                line(g, from, fy, n, n.uses);
                for (Card c : n.cards) line(g, n, n.y + n.h / 2f, c, n.uses);
            }
            if (visible(b.x, b.y, b.w, b.h)) above.add(() -> {
                if (b instanceof Branch n) drawBranch(g, n, partial);
                else if (b instanceof Card c) drawCard(g, c, partial);
                else drawRoot(g, partial);
                if (b == flash && System.currentTimeMillis() < flashUntil) g.renderOutline((int) b.x - 2, (int) b.y - 2, b.w + 4, b.h + 4, Ui.accent());
            });
        });
        above.forEach(Runnable::run);
        g.pose().popPose();
        g.disableScissor();
    }

    private void line(GuiGraphics g, Box a, float ay, Box b, boolean right) {
        float ax = right ? a.x + a.w : a.x, bx = right ? b.x : b.x + b.w, by = b.y + b.h / 2f;
        if (!visible(Math.min(ax, bx), Math.min(ay, by), Math.abs(ax - bx) + 1, Math.abs(ay - by) + 1)) return;
        int th = Math.max(1, (int) Math.ceil(1 / zoom)), mid = Math.round((ax + bx) / 2), c = (Ui.dim() & 0xFFFFFF) | 0xB0000000;
        g.fill(Math.min(Math.round(ax), mid), Math.round(ay), Math.max(Math.round(ax), mid) + th, Math.round(ay) + th, c);
        g.fill(mid, Math.round(Math.min(ay, by)), mid + th, Math.round(Math.max(ay, by)) + th, c);
        g.fill(Math.min(mid, Math.round(bx)), Math.round(by), Math.max(mid, Math.round(bx)), Math.round(by) + th, c);
    }

    /** One line that always fits: long text gets smaller. */
    private void fit(GuiGraphics g, Component c, float x, float y, int max, float size, int color) {
        float s = Math.min(size, (float) max / Math.max(1, font.width(c)));
        g.pose().pushPose();
        g.pose().translate(x, y + (1 - s) * 4, 0);
        g.pose().scale(s, s, 1);
        g.drawString(font, c, 0, 0, color, Ui.glass());
        g.pose().popPose();
    }

    private void hit(float x, float y, float w, float h, Click c, EmiIngredient what, Component... tip) { drawn.add(new Hit(false, x, y, w, h, c, what, List.of(tip))); }

    private void drawRoot(GuiGraphics g, float partial) {
        Box r = tree.root;
        int x = Math.round(r.x), y = Math.round(r.y);
        Ui.sprite(g, "panel", x, y, r.w, r.h);
        g.pose().pushPose();
        g.pose().translate(x + r.w / 2f - 16, y + 7, 0);
        g.pose().scale(2, 2, 1);
        tree.item.render(g, 0, 0, partial, EmiIngredient.RENDER_ICON);
        g.pose().popPose();
        Component n = tree.item.getName();
        int w = Math.min(r.w - 12, font.width(n));
        fit(g, n, x + (r.w - w) / 2f, y + 43, r.w - 12, 1, Ui.text());
        hit(x + r.w / 2f - 16, y + 7, 32, 32, null, tree.item);
    }

    private void drawBranch(GuiGraphics g, Branch b, float partial) {
        int x = Math.round(b.x), y = Math.round(b.y), n = b.shown().size();
        Ui.sprite(g, "panel", x, y, b.w, b.h);
        b.stack().render(g, x + 5, y + 5, partial, EmiIngredient.RENDER_ICON);
        hit(x + 4, y + 4, 18, 18, (k, s) -> { if (k == 1) { Ui.click(); root(b.stack()); } }, b.stack(), t("root").copy().withStyle(ChatFormatting.GRAY));
        fit(g, b.stack().getName(), x + 25, y + 5, b.w - 31, 1, Ui.text());
        Component count = !b.loaded ? t("counting") : n == 0 ? t(b.uses ? "nouse" : "nomake") : n == 1 ? t(b.uses ? "use" : "way") : t(b.uses ? "uses" : "ways", n);
        boolean pages = b.loaded && b.pages(n) > 1;
        fit(g, count, x + 25, y + 15, pages ? 44 : b.w - 31, .8f, Ui.dim());
        if (pages) pager(g, x + b.w - 56, y + 14, b.page + 1, b.pages(n), k -> { b.turn(k); tree.layout(b); });
        int cy = y + 26;
        if (b.options.size() > 1) {
            fit(g, t("anyof", b.options.size()), x + 6, cy, 62, .8f, Ui.dim());
            pager(g, x + b.w - 56, cy - 1, b.pick + 1, b.options.size(), k -> { b.option(k); tree.layout(b); });
            cy += 11;
        }
        if (b.kinds.size() > 1) for (int i = 0; i < b.kinds.size(); i++) {
            var kind = b.kinds.get(i);
            int kx = x + 5 + i % Tree.CHIPS * 17, ky = cy + i / Tree.CHIPS * 17;
            if (b.only == kind) g.fill(kx - 1, ky - 1, kx + 17, ky + 17, Ui.accent());
            if (b.only == kind) g.fill(kx, ky, kx + 16, ky + 16, Ui.dark() ? 0xFF101012 : 0xFFC6C6C6);
            kind.renderSimplified(g, kx, ky, partial);
            if (b.only != null && b.only != kind) { g.pose().pushPose(); g.pose().translate(0, 0, 200); g.fill(kx, ky, kx + 16, ky + 16, Ui.dark() ? 0x90101012 : 0x90C6C6C6); g.pose().popPose(); }
            hit(kx, ky, 17, 17, (k, s) -> { Ui.click(); b.kind(kind); tree.layout(b); }, null, b.only == kind ? t("allkinds") : t("kind", kind.getName()));
        }
    }

    private interface Turn { void by(int k); }

    private void pager(GuiGraphics g, int x, int y, int at, int of, Turn turn) {
        for (int k = -1; k <= 1; k += 2) {
            int bx = k < 0 ? x : x + 41, d = k;
            boolean hover = over != null && !over.fixed && over.x == bx && over.y == y;
            g.drawString(font, k < 0 ? "<" : ">", bx + 2, y + 1, hover ? Ui.accent() : Ui.icon(), Ui.glass());
            hit(bx, y, 10, 10, (b, s) -> { Ui.click(); turn.by(d); }, null);
        }
        Component c = Component.literal(at + "/" + of);
        float s = Math.min(.8f, 30f / font.width(c));
        fit(g, c, x + 25.5f - font.width(c) * s / 2, y + 1, 30, .8f, Ui.dim());
    }

    private void drawCard(GuiGraphics g, Card c, float partial) {
        int x = Math.round(c.x), y = Math.round(c.y);
        Ui.sprite(g, "panel", x, y, c.w, c.h);
        boolean title = over != null && !over.fixed && over.x == x + 4 && over.y == y + 3;
        g.pose().pushPose();
        g.pose().translate(x + 5, y + 4, 0);
        g.pose().scale(.75f, .75f, 1);
        c.recipe.getCategory().renderSimplified(g, 0, 0, partial);
        g.pose().popPose();
        fit(g, c.recipe.getCategory().getName(), x + 20, y + 6, c.w - 26, .8f, title ? Ui.accent() : Ui.dim());
        hit(x + 4, y + 3, c.w - 8, 14, (k, s) -> page(c.recipe), null, c.recipe.getCategory().getName(), t("recipe").copy().withStyle(ChatFormatting.GRAY));
        g.drawString(font, ">", x + c.arrowX + 2, y + 18 + (c.h - 24) / 2 - 4, Ui.dim(), Ui.glass());
        for (int i = 0; i < c.cells.size(); i++) {
            Cell e = c.cells.get(i);
            int sx = x + e.dx(), sy = y + e.dy(), at = i;
            boolean mine = e.output() == c.in.uses, open = c.open.containsKey(i), more = mine && c.more(i);
            Box loop = mine ? c.loop(i) : null;
            Ui.slot(g, sx, sy);
            if (open || more && over != null && !over.fixed && over.x == sx && over.y == sy) g.renderOutline(sx, sy, 18, 18, Ui.accent());
            e.what().render(g, sx + 1, sy + 1, partial, EmiIngredient.RENDER_ICON | EmiIngredient.RENDER_AMOUNT | EmiIngredient.RENDER_INGREDIENT);
            g.pose().pushPose();
            g.pose().translate(0, 0, 250);
            if (loop != null) {
                g.pose().translate(sx + 1, sy + 1, 0);
                g.pose().scale(.5f, .5f, 1);
                Ui.icon(g, "rotate", 0, 0, Ui.accent());
            } else if (more && !open) { // a small corner on the side it grows to
                int cx = c.in.uses ? sx + 16 : sx + 1;
                g.fill(cx, sy + 7, cx + 1, sy + 11, Ui.accent());
            }
            g.pose().popPose();
            List<Component> tip = new ArrayList<>();
            if (e.kept()) tip.add(t("kept").copy().withStyle(ChatFormatting.BLUE));
            if (e.what().getChance() != 1) tip.add(t("chance", Math.round(e.what().getChance() * 1000) / 10f).copy().withStyle(ChatFormatting.BLUE));
            if (loop != null) tip.add(t("loop").copy().withStyle(ChatFormatting.GOLD));
            else if (more) { tip.add(t(open ? "close" : c.in.uses ? "openuse" : "open").copy().withStyle(ChatFormatting.GOLD)); if (!c.in.uses) tip.add(t("all").copy().withStyle(ChatFormatting.GOLD)); }
            else if (mine) tip.add(t(c.in.uses ? "enduse" : "raw").copy().withStyle(ChatFormatting.DARK_GRAY));
            tip.add(t("root").copy().withStyle(ChatFormatting.GRAY));
            drawn.add(new Hit(false, sx, sy, 18, 18, (k, shift) -> {
                if (k == 1) { Ui.click(); root(e.what().getEmiStacks().get(0)); return; }
                if (loop != null) { Ui.click(); go(loop); } else if (more) {
                    Ui.click();
                    fit = shift && !c.in.uses;
                    tree.toggle(c, at, fit);
                    follow = c.open.get(at);
                }
            }, e.what(), tip));
        }
    }

    /** Slides, and zooms out if it has to, until the opened branch is on the screen. */
    private void show() {
        int[] r = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        java.util.function.Consumer<Box> add = b -> { r[0] = Math.min(r[0], b.tx); r[1] = Math.min(r[1], b.ty); r[2] = Math.max(r[2], b.tx + b.w); r[3] = Math.max(r[3], b.ty + b.h); };
        if (fit) { tree.boxes(add); }
        else if (follow instanceof Branch n) { add.accept(n); n.cards.forEach(add); add.accept(n.owner); }
        follow = null;
        int m = 12, high = height - BAR;
        float z = Math.clamp(Math.min(zoom, Math.min((width - 2f * m) / (r[2] - r[0]), (high - 2f * m) / (r[3] - r[1]))), .3f, 3f);
        double cx = width / 2.0, cy = BAR + high / 2.0;
        goX = cx - (cx - panX) * z / zoom;
        goY = cy - (cy - panY) * z / zoom;
        panX = goX;
        panY = goY;
        zoom = z;
        if (goX + r[0] * z < m) goX = m - r[0] * z; else if (goX + r[2] * z > width - m) goX = width - m - r[2] * z;
        if (goY + r[1] * z < BAR + m) goY = BAR + m - r[1] * z; else if (goY + r[3] * z > height - m) goY = height - m - r[3] * z;
        going = true;
    }

    private void go(Box b) {
        goX = width / 2.0 - (b.tx + b.w / 2.0) * zoom;
        goY = (height + BAR) / 2.0 - (b.ty + b.h / 2.0) * zoom;
        going = true;
        flash = b;
        flashUntil = System.currentTimeMillis() + 1500;
    }

    /** EMI's page of one recipe; its back button leads here again. */
    private void page(EmiRecipe r) {
        Ui.click();
        AbstractContainerScreen<?> old = parent instanceof AbstractContainerScreen<?> a ? a : parent instanceof RecipeScreen p ? p.old : null;
        if (old == null) old = new InventoryScreen(minecraft.player);
        if (!(parent instanceof RecipeScreen)) EmiHistory.clear();
        EmiHistory.push(this);
        minecraft.setScreen(new RecipeScreen(old, Map.of(r.getCategory(), List.of(r))));
    }

    private int button(GuiGraphics g, int mx, int my, int x, int w, String icon, Component text, boolean on, Component tip, Runnable r) {
        boolean hover = Ui.in(mx, my, x, 3, w, 18);
        Ui.button(g, x, 3, w, 18, on, hover);
        if (icon != null) Ui.icon(g, icon, x + 1, 4, hover ? Ui.accent() : Ui.icon());
        if (text != null) fit(g, text, x + (w - Math.min(w - 6, font.width(text))) / 2f, 8, w - 6, 1, hover || on ? Ui.accent() : Ui.text());
        drawn.add(new Hit(true, x, 3, w, 18, (k, s) -> r.run(), null, List.of(tip)));
        return x + w + 3;
    }

    private void drawBar(GuiGraphics g, int mx, int my, float partial) {
        Ui.sprite(g, "panel", 0, 0, width, BAR);
        drawn.add(new Hit(true, 0, 0, width, BAR, null, null, List.of()));
        int x = button(g, mx, my, 4, 18, "back", null, false, before.isEmpty() ? net.minecraft.network.chat.CommonComponents.GUI_BACK : t("back"), this::backOrClose), sw = searchW();
        g.fill(x, 4, x + sw, 20, Ui.dark() ? 0xFF050506 : 0xFF8B8B8B);
        g.renderOutline(x, 4, sw, 16, search.isFocused() ? Ui.accent() : Ui.dim());
        search.setX(x + 5);
        search.render(g, mx, my, partial);
        x += sw + 6;
        int w = Math.min(70, (width - x - 60) / 2);
        x = button(g, mx, my, x, w, null, t("made"), showMade, t("made.tip"), () -> side(true));
        x = button(g, mx, my, x, w, null, t("used"), showUsed, t("used.tip"), () -> side(false));
        x = button(g, mx, my, x, 18, "search", null, false, t("center"), () -> { Ui.click(); zoom = 1; if (tree != null) go(tree.root); });
        Component help = t("help");
        if (width - x > 120) fit(g, help, x + 6, 8, width - x - 14, .8f, Ui.dim());
        if (!search.isFocused()) return;
        int px = 25, py = BAR, rows = Math.max(1, Math.min(ROWS, (found.size() + COLS - 1) / COLS)), pw = COLS * 18 + 14, ph = rows * 18 + 24;
        Ui.sprite(g, "panel", px, py, pw, ph);
        if (!Ui.dark() || Ui.glass()) g.fill(px + 3, py + 3, px + pw - 3, py + ph - 3, Ui.dark() ? 0xD0101012 : 0xFFC6C6C6);
        drawn.add(new Hit(true, px, py, pw, ph, null, null, List.of()));
        Component head = found.isEmpty() ? t(indexAt < index.size() ? "counting" : "none") : query.isEmpty() ? t("carried") : Component.literal(Integer.toString(found.size()));
        fit(g, head, px + 7, py + 6, pw - 14, 1, Ui.dim());
        for (int i = scroll * COLS; i < Math.min(found.size(), (scroll + rows) * COLS); i++) {
            int k = i - scroll * COLS, sx = px + 6 + k % COLS * 18, sy = py + 17 + k / COLS * 18;
            EmiStack s = found.get(i);
            Ui.slot(g, sx, sy);
            s.render(g, sx + 1, sy + 1, partial, EmiIngredient.RENDER_ICON);
            if (Ui.in(mx, my, sx, sy, 18, 18)) g.renderOutline(sx, sy, 18, 18, Ui.accent());
            drawn.add(new Hit(true, sx, sy, 18, 18, (b, shift) -> { Ui.click(); root(s); }, s, List.of()));
        }
        int more = Math.max(0, (found.size() + COLS - 1) / COLS - rows);
        if (more > 0) {
            int hh = rows * 18, len = Math.max(8, hh * rows / (rows + more));
            Ui.sprite(g, "thumb", px + pw - 7, py + 17 + (hh - len) * scroll / more, 4, len);
        }
    }

    private void backOrClose() { if (before.isEmpty()) onClose(); else back(); }

    private void side(boolean made) {
        Ui.click();
        if (made) { showMade = !showMade; if (!showMade) showUsed = true; } else { showUsed = !showUsed; if (!showUsed) showMade = true; }
        if (tree == null) return;
        tree.showMade = showMade;
        tree.showUsed = showUsed;
        tree.layout(tree.root);
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        dragging = false;
        if (Ui.in(mx, my, 25, 3, searchW(), 18)) {
            focusSearch(true);
            if (button == 1) search.setValue("");
            return search.mouseClicked(mx, my, button);
        }
        Hit h = at(mx, my);
        if (h != null && h.click != null) { h.click.at(button, hasShiftDown()); return true; }
        if (h == null || !h.fixed) { if (search.isFocused()) focusSearch(false); dragging = true; going = false; }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!dragging) return false;
        panX += dx;
        panY += dy;
        return true;
    }

    @Override public boolean mouseReleased(double mx, double my, int button) { dragging = false; return true; }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (search.isFocused() && Ui.in(mx, my, 25, BAR, COLS * 18 + 14, ROWS * 18 + 24)) {
            scroll = (int) Math.clamp(scroll - (long) Math.signum(dy), 0, Math.max(0, (found.size() + COLS - 1) / COLS - ROWS));
            return true;
        }
        float z = Math.clamp(zoom * (float) Math.pow(1.15, dy), .25f, 3f);
        panX = mx - (mx - panX) * z / zoom;
        panY = my - (my - panY) * z / zoom;
        zoom = z;
        going = false;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (search.isFocused()) {
            if (key == 256 && (tree != null || wanted != null)) { focusSearch(false); return true; }
            if ((key == 257 || key == 335) && !found.isEmpty()) { root(found.get(0)); return true; }
            if (key != 256) return search.keyPressed(key, scan, mods) || true;
        }
        if (key == 259) { back(); return true; }
        if (key == 268 && tree != null) { go(tree.root); return true; }
        if (CraftingTree.HOVERED.matches(key, scan) && over != null && over.what != null) { root(over.what.getEmiStacks().get(0)); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        boolean gone = parent instanceof AbstractContainerScreen<?> a && minecraft.player.containerMenu != a.getMenu();
        minecraft.setScreen(gone ? null : parent);
    }

    // ---- for the tests ----
    public Tree tree() { return tree; }
    /** Search results, or -1 while still looking. */
    public int found() { return indexAt < index.size() ? -1 : found.size(); }
    /** Where a point of the tree is on the screen. */
    public double[] onScreen(double x, double y) { return new double[]{panX + x * zoom, panY + y * zoom}; }
}
