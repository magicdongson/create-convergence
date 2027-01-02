package dev.convergence.nexus.client;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.RecipeFill;
import dev.convergence.nexus.ServerConfig;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.compat.TerminalCompat;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Every crafting recipe, below the crafting grid. One cell per result; the ones that can be made now come first, or alone.
 * A click asks the server to fill the grid. What can be made is worked out in small steps, a few milliseconds each tick.
 */
final class RecipeBook {
    static final int TOP = 82, COLS = 5;
    private static final long BUDGET = 3_000_000; // nanoseconds per tick

    /** A result and the recipes for it. */
    private static final class Entry {
        final ItemStack out;
        final List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>(1);
        /** The first that can be made; what the player chose with the recipe button goes before the others. */
        RecipeHolder<CraftingRecipe> ready, next, chosen;
        Entry(ItemStack out) { this.out = out; }
    }

    private static List<Entry> all = List.of();
    private static RecipeManager builtFrom;
    private static int builtCount = -1, builds;
    private static String query = "";
    private static boolean onlyReady = true;

    private final NexusMenu menu;
    private EditBox box;
    private List<Entry> shown = List.of();
    private final Glide glide = new Glide(18);
    private int x, y, h, at = -1, signature, built;
    private boolean large, scanned;
    private RecipeHolder<CraftingRecipe> ghost;
    /** The grid is being emptied for the ghost: until then its items do not end it. */
    private long ghostWaits;
    /** The entry that was clicked: the recipe button goes through all of its recipes. */
    private Entry picked;

    RecipeBook(NexusMenu menu) { this.menu = menu; }

    private static Component t(String k, Object... a) { return Component.translatable(k, a); }

    EditBox init(int x, int y, int w, int h) {
        this.x = x; this.y = y; this.h = h;
        var font = Minecraft.getInstance().font;
        box = new SearchBox(font, x + 8, y + TOP, w - 16 - 17, 14, t("nexus.book.search"));
        box.setMaxLength(80);
        box.setHint(t("nexus.search").copy().withStyle(ChatFormatting.DARK_GRAY));
        box.setValue(query);
        box.setResponder(q -> { query = q; glide.jump(0); list(); });
        return box;
    }

    /** The panes were moved. */
    void move(int x) { box.setX(box.getX() + x - this.x); this.x = x; }

    /** A Crafting Terminal is open: its grid is shown, and recipes use everything it stores. */
    private boolean terminal() { return menu.group(NexusMenu.G_TERMINAL_CRAFT) != null; }
    private boolean large() { return terminal() || menu.largeGrid(); }
    private List<Slot> grid() {
        if (!terminal()) return menu.slotsOf(NexusMenu.G_CRAFT);
        List<Slot> l = menu.slotsOf(NexusMenu.G_TERMINAL_CRAFT);
        return l.subList(1, l.size());
    }

    private RecipeFill.Pool stored, bare;
    private int storedAt = -1;
    /** With a terminal it can hold thousands of kinds, so it is put together only when something moved. */
    private RecipeFill.Pool pool(boolean grid) {
        if (!terminal()) return RecipeFill.Pool.of(menu, grid);
        int h = TerminalCompat.revision(menu);
        for (List<Slot> l : List.of(menu.slotsOf(NexusMenu.G_MAIN), menu.slotsOf(NexusMenu.G_HOTBAR), grid()))
            for (Slot s : l) h = 31 * (31 * h + ItemStack.hashItemAndComponents(s.getItem())) + s.getItem().getCount();
        if (h != storedAt || stored == null) { stored = TerminalCompat.pool(menu, true); bare = TerminalCompat.pool(menu, false); storedAt = h; }
        return grid ? stored : bare;
    }

    private int rows() { return Math.max(1, (h - TOP - 18 - 6) / 18); }
    private int maxScroll() { return Math.max(0, (shown.size() + COLS - 1) / COLS - rows()) * 18; }
    /** Whether this is a place of the grid: from there it can be dragged. */
    /** Also when all of them fit: there too a recipe is chosen by a click and not by a pull. */
    boolean over(double mx, double my) { return Ui.in(mx, my, x + 5, y + TOP + 18, COLS * 18 + 10, rows() * 18); }
    void drag(double dy) { glide.drag(dy, maxScroll()); }
    void release() { glide.release(); }
    /** The bar on the right, or null when everything is in view. */
    Bar bar() {
        int max = maxScroll(), hh = rows() * 18;
        return shown.isEmpty() || max <= 0 ? null : new Bar(x + 96, y + TOP + 18, hh, Math.max(10, hh * hh / (hh + max)), glide.now(max) / max, f -> glide.jump(f * max));
    }
    private int toggleX() { return box.getX() + box.getWidth() + 3; }

    // ---- contents ----

    /** The server sent its recipes: after /reload they are in the same manager, and often there are just as many. */
    static void reloaded() { builtFrom = null; }

    static void forgetSearch() { query = ""; }

    private static void build() {
        Minecraft mc = Minecraft.getInstance();
        RecipeManager m = mc.level.getRecipeManager();
        var recipes = m.getAllRecipesFor(RecipeType.CRAFTING);
        if (m == builtFrom && recipes.size() == builtCount) return;
        builtFrom = m;
        builtCount = recipes.size();
        Map<ItemStack, Entry> by = new it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenCustomHashMap<>(new it.unimi.dsi.fastutil.Hash.Strategy<>() {
            @Override public int hashCode(ItemStack s) { return ItemStack.hashItemAndComponents(s); }
            @Override public boolean equals(ItemStack a, ItemStack b) { return a == b || a != null && b != null && ItemStack.isSameItemSameComponents(a, b); }
        });
        for (RecipeHolder<CraftingRecipe> r : recipes) {
            try {
                ItemStack out = r.value().getResultItem(mc.level.registryAccess());
                if (out.isEmpty() || RecipeFill.plan(r.value(), true) == null) continue;
                by.computeIfAbsent(out, k -> new Entry(out)).recipes.add(r);
            } catch (RuntimeException e) {
                dev.convergence.nexus.Nexus.LOG.debug("Nexus: recipe {} cannot be shown", r.id());
            }
        }
        List<Entry> l = new ArrayList<>(by.values());
        l.sort((a, b) -> ItemOrder.BY_TYPE.compare(a.out, b.out));
        all = l;
        builds++;
    }

    /** One step of the search for what can be made. */
    void tick() {
        build();
        RecipeFill.Pool pool = pool(true);
        if (built != builds) picked = null;
        cycle = findCycle(pool);
        int sig = pool.signature() * 2 + (large() ? 1 : 0);
        if (built != builds) { built = builds; scanned = false; at = -1; } // other entries, so none of them was looked at
        if (sig != signature || at < 0 && !scanned) { signature = sig; at = 0; }
        if (at < 0) return;
        large = large();
        long end = Util.getNanos() + BUDGET;
        while (at < all.size() && Util.getNanos() < end) {
            Entry e = all.get(at++);
            e.next = null;
            if (e.chosen != null && canMake(e.chosen, pool)) { e.next = e.chosen; continue; }
            for (RecipeHolder<CraftingRecipe> r : e.recipes) if (canMake(r, pool)) { e.next = r; break; }
        }
        if (at < all.size()) return;
        boolean changed = !scanned;
        for (Entry e : all) { changed |= (e.ready == null) != (e.next == null); e.ready = e.next; }
        at = -1;
        scanned = true;
        if (changed) list();
    }

    private boolean canMake(RecipeHolder<CraftingRecipe> r, RecipeFill.Pool pool) {
        RecipeFill.Plan p = RecipeFill.plan(r.value(), large);
        return p != null && RecipeFill.assign(p, pool, 1) != null;
    }

    private void list() {
        List<Entry> l = new ArrayList<>(), rest = new ArrayList<>();
        for (Entry e : all) {
            if (e.ready == null && onlyReady || !NexusScreen.matches(e.out, query)) continue;
            (e.ready != null ? l : rest).add(e);
        }
        l.addAll(rest);
        shown = l;
    }

    // ---- drawing ----

    void draw(GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
        int bx = toggleX(), by = y + TOP - 1;
        boolean ht = Ui.in(mx, my, bx, by, 16, 16);
        Ui.button(g, bx, by, 16, 16, onlyReady, ht);
        g.pose().pushPose();
        g.pose().translate(bx + 3, by + 3, 0);
        g.pose().scale(0.625f, 0.625f, 1f);
        Ui.icon(g, "craft", 0, 0, onlyReady ? Ui.accent() : ht ? Ui.text() : Ui.icon());
        g.pose().popPose();
        if (ht) tip.lines = List.of(t(onlyReady ? "nexus.book.ready" : "nexus.book.all"), t("nexus.book.toggle").copy().withStyle(ChatFormatting.GRAY));
        ghost(g, mx, my, tip);
        drawCycle(g, mx, my, tip);
        int top = y + TOP + 18;
        if (shown.isEmpty()) {
            if (scanned) g.drawWordWrap(Minecraft.getInstance().font, t(query.isBlank() ? "nexus.book.none" : "nexus.search.none"), x + 8, top + 3, 86, Ui.dim());
            return;
        }
        int max = maxScroll(), off = (int) Math.round(glide.now(max)), first = off / 18, low = top + rows() * 18;
        boolean inside = my >= top && my < low;
        g.enableScissor(x, top, x + 5 + COLS * 18 + 1, low);
        for (int i = first * COLS; i < Math.min(shown.size(), (first + rows() + 1) * COLS); i++) {
            int n = i - first * COLS, sx = x + 5 + n % COLS * 18, sy = top + n / COLS * 18 - off % 18;
            Entry e = shown.get(i);
            Ui.sprite(g, e.ready == null ? "slot_closed" : "slot", sx, sy, 18, 18);
            g.renderItem(e.out, sx + 1, sy + 1);
            if (e.ready == null) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x90101010);
                g.pose().popPose();
            }
            if (e.out.getCount() > 1) Ui.corner(g, Integer.toString(e.out.getCount()), sx + 17, sy + 17, 0xFFFFFFFF);
            if (!inside || !Ui.in(mx, my, sx, sy, 18, 18)) continue;
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x40FFFFFF);
            g.pose().popPose();
            tip.item = e.out;
            List<Component> l = new ArrayList<>();
            if (e.ready != null) {
                l.add(t("nexus.book.fill").copy().withStyle(ChatFormatting.GOLD));
                l.add(t("nexus.book.fill_most").copy().withStyle(ChatFormatting.GOLD));
            } else {
                l.add(t(needsTable(e) ? "nexus.craft.hint" : "nexus.book.missing").copy().withStyle(ChatFormatting.RED));
                l.add(t("nexus.book.preview").copy().withStyle(ChatFormatting.GOLD));
            }
            if (ModList.get().isLoaded("emi")) l.add(t(e.recipes.size() > 1 ? "nexus.book.recipes" : "nexus.book.recipe", e.recipes.size()).copy().withStyle(ChatFormatting.GRAY));
            tip.lines = l;
        }
        g.disableScissor();
        if (max > 0) {
            int hh = rows() * 18, len = Math.max(10, hh * hh / (hh + max));
            Ui.sprite(g, "thumb", x + 96, top + (hh - len) * off / max, 4, len);
        }
    }

    private boolean needsTable(Entry e) {
        if (large() || ServerConfig.crafting() != ServerConfig.CraftingGrid.NEEDS_CRAFTING_TABLE) return false;
        for (var r : e.recipes) if (RecipeFill.plan(r.value(), false) != null) return false;
        return true;
    }

    /** The recipe that was clicked without having the items, drawn faintly in the empty grid. */
    private void ghost(GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
        if (ghost == null) return;
        for (Slot s : grid()) if (s.hasItem()) { if (Util.getMillis() > ghostWaits) ghost = null; return; }
        RecipeFill.Plan p = RecipeFill.plan(ghost.value(), true);
        RecipeFill.Pool pool = pool(false);
        for (int i = 0; i < p.cell().length; i++) {
            int gx = x + NexusScreen.GRID_X + p.cell()[i] % 3 * 18 + 1, gy = y + NexusScreen.GRID_Y + p.cell()[i] / 3 * 18 + 1;
            Ingredient in = p.need().get(i);
            ItemStack[] any = in.getItems();
            if (any.length == 0) continue;
            ItemStack s = any[(int) (Util.getMillis() / 1200 % any.length)];
            boolean have = pool.fitting(in).length > 0;
            g.fill(gx, gy, gx + 16, gy + 16, have ? 0x30FFFFFF : 0x50D04030);
            g.renderFakeItem(s, gx, gy);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(gx, gy, gx + 16, gy + 16, 0x70202020);
            g.pose().popPose();
            if (Ui.in(mx, my, gx, gy, 16, 16)) { tip.item = s; tip.lines = List.of(); }
        }
    }

    // ---- input ----

    boolean click(double mx, double my, int button) {
        if (clickCycle(mx, my, button)) return true;
        if (button == 0 && Ui.in(mx, my, toggleX(), y + TOP - 1, 16, 16)) {
            onlyReady = !onlyReady;
            glide.jump(0);
            list();
            Ui.click();
            return true;
        }
        int top = y + TOP + 18, col = (int) Math.floor((mx - x - 5) / 18), row = (int) Math.floor((my - top + Math.round(glide.now(maxScroll()))) / 18);
        if (col < 0 || col >= COLS || my < top || my >= top + rows() * 18 || button > 1) return false;
        int i = row * COLS + col;
        if (i >= shown.size() || !menu.getCarried().isEmpty()) return false;
        Entry e = shown.get(i);
        Ui.click();
        if (button == 1) {
            if (ModList.get().isLoaded("emi")) Emi.show(e.out);
        } else if (e.ready == null) {
            picked = e;
            ghost = e.chosen != null ? e.chosen : e.recipes.get(0);
        } else {
            picked = e;
            fill(e.ready.id(), net.minecraft.client.gui.screens.Screen.hasShiftDown());
        }
        return true;
    }

    private void fill(ResourceLocation id, boolean most) {
        ghost = null;
        if (terminal()) { choose(id); TerminalCompat.fill(id, most); return; }
        CompoundTag d = new CompoundTag();
        d.putString("id", id.toString());
        d.putBoolean("most", most);
        PacketDistributor.sendToServer(new Net.Data(menu.containerId, "recipe", NexusMenu.G_CRAFT, d));
    }

    // ---- the recipe button ----

    private void choose(ResourceLocation id) {
        var con = Minecraft.getInstance().getConnection();
        if (con != null && con.hasChannel(Net.Choose.TYPE)) PacketDistributor.sendToServer(new Net.Choose(menu.containerId, id));
    }

    /** What the button goes through. results: other things from the same items; else other recipes for the same thing. */
    private record Cycle(boolean results, List<RecipeHolder<CraftingRecipe>> recipes, List<Component> names, List<Boolean> can, int at, Entry entry) {}

    private Cycle cycle;
    private RecipeHolder<CraftingRecipe> want;
    private long wantUntil;

    private ItemStack result() {
        List<Slot> l = terminal() ? menu.slotsOf(NexusMenu.G_TERMINAL_CRAFT) : List.of(menu.slots.get(NexusMenu.RESULT));
        return l.isEmpty() ? ItemStack.EMPTY : l.get(0).getItem();
    }

    private Entry entry(ItemStack out) {
        if (picked != null && ItemStack.isSameItemSameComponents(picked.out, out)) return picked;
        if (last != null && ItemStack.isSameItemSameComponents(lastOf, out)) return last;
        lastOf = out.copy();
        last = null;
        for (Entry e : all) if (ItemStack.isSameItemSameComponents(e.out, out)) { last = e; break; }
        return last;
    }
    private Entry last;
    private ItemStack lastOf = ItemStack.EMPTY;

    /** Null when there is nothing to choose: then there is no button. */
    private Cycle findCycle(RecipeFill.Pool pool) {
        large = large();
        if (Util.getMillis() > wantUntil) want = null;
        List<ItemStack> cells = grid().stream().map(Slot::getItem).toList();
        boolean waiting = ghost != null && Util.getMillis() <= ghostWaits;
        if (ghost != null && (waiting || cells.stream().allMatch(ItemStack::isEmpty))) return picked == null ? null : recipes(picked, ghost, null, pool, true);
        if (cells.size() < 9 || cells.stream().allMatch(ItemStack::isEmpty)) return null;
        ItemStack out = result();
        List<RecipeCycle.Option> l = RecipeCycle.results(cells, 3, 3);
        int at = RecipeCycle.at(l, out);
        if (at < 0) return null;
        if (l.size() > 1) {
            var all = l.stream().map(RecipeCycle.Option::recipe).toList();
            if (want != null && all.contains(want) && all.indexOf(want) != at) at = all.indexOf(want); else want = null;
            return new Cycle(true, all, l.stream().map(o -> RecipeCycle.name(o.out())).toList(), null, at, null);
        }
        Entry e = entry(out);
        if (e == null || e.recipes.size() < 2) return null;
        var in = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, cells);
        var level = Minecraft.getInstance().level;
        RecipeHolder<CraftingRecipe> now = want != null && e.recipes.contains(want) ? want : e.chosen != null && e.chosen.value().matches(in, level) ? e.chosen : null;
        if (now == null) for (var r : e.recipes) if (r.value().matches(in, level)) { now = r; break; }
        return now == null ? null : recipes(e, now, in, pool, picked == e);
    }

    /** @param every also those there are no items for: the player asked for this result in the book. Else only what the button could lay out at once */
    private Cycle recipes(Entry e, RecipeHolder<CraftingRecipe> now, net.minecraft.world.item.crafting.CraftingInput in, RecipeFill.Pool pool, boolean every) {
        List<RecipeHolder<CraftingRecipe>> l = new ArrayList<>();
        List<Component> names = new ArrayList<>();
        List<Boolean> can = new ArrayList<>();
        for (var r : e.recipes) {
            boolean ok = canMake(r, pool);
            if (r != now && (!ok && !every || RecipeFill.plan(r.value(), true) == null || in != null && r.value().matches(in, Minecraft.getInstance().level))) continue;
            l.add(r);
            names.add(ingredients(r.value()));
            can.add(ok);
        }
        return l.size() < 2 ? null : new Cycle(false, l, names, can, l.indexOf(now), e);
    }

    /** "Bamboo", or "Iron Ingot, Stick" */
    private static Component ingredients(CraftingRecipe r) {
        List<String> l = new ArrayList<>();
        for (Ingredient i : r.getIngredients()) {
            ItemStack[] any = i.getItems();
            if (any.length == 0) continue;
            String s = any[0].getHoverName().getString() + (any.length > 1 ? " +" + (any.length - 1) : "");
            if (!l.contains(s)) l.add(s);
        }
        return Component.literal(String.join(", ", l.size() > 3 ? l.subList(0, 3) : l) + (l.size() > 3 ? ", ..." : ""));
    }

    private static final int CYCLE_W = 30;
    private int cycleX() { return x + 85 - CYCLE_W / 2; }
    private int cycleY() { return y + NexusScreen.GRID_Y + 24; }

    private void drawCycle(GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
        if (cycle == null) return;
        boolean over = Ui.in(mx, my, cycleX(), cycleY(), CYCLE_W, RecipeCycle.H);
        Ui.button(g, cycleX(), cycleY(), CYCLE_W, RecipeCycle.H, false, over);
        RecipeCycle.face(g, cycleX(), cycleY(), CYCLE_W, cycle.at, cycle.recipes.size(), over ? Ui.accent() : Ui.text());
        if (over) tip.lines = RecipeCycle.tip(cycle.results ? "nexus.cycle.results" : "nexus.cycle.recipes", cycle.names, cycle.at, cycle.can);
    }

    private boolean clickCycle(double mx, double my, int button) {
        if (cycle == null || button > 1 || !Ui.in(mx, my, cycleX(), cycleY(), CYCLE_W, RecipeCycle.H)) return false;
        Ui.click();
        int to = Math.floorMod(cycle.at + (button == 0 ? 1 : -1), cycle.recipes.size());
        RecipeHolder<CraftingRecipe> r = cycle.recipes.get(to);
        wantUntil = Util.getMillis() + 1000;
        want = r;
        if (cycle.results) choose(r.id());
        else {
            picked = cycle.entry;
            picked.chosen = r;
            if (cycle.can.get(to)) { ghostWaits = 0; fill(r.id(), false); }
            else {
                if (grid().stream().anyMatch(Slot::hasItem)) {
                    if (terminal()) TerminalCompat.clearGrid(menu);
                    else PacketDistributor.sendToServer(new Net.Action(menu.containerId, "return_grid", "", 0));
                    ghostWaits = wantUntil;
                }
                ghost = r;
            }
        }
        cycle = new Cycle(cycle.results, cycle.recipes, cycle.names, cycle.can, to, cycle.entry); // shown at once; the server's answer comes with the next ticks
        return true;
    }

    void scroll(double dy) { glide.wheel(dy, maxScroll()); }
    /** For tests: the pixels it is scrolled. */
    int[] place() { return new int[]{x + 5, y + TOP + 18}; }
    int scrolled() { return (int) Math.round(glide.now(maxScroll())); }
    void hidden() { ghost = null; }

    private static final class Emi {
        static void show(ItemStack s) { dev.emi.emi.api.EmiApi.displayRecipes(dev.emi.emi.api.stack.EmiStack.of(s)); }
    }
}
