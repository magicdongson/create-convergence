package dev.convergence.craftingtree;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.EmiRecipeManager;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The tree itself: the item in the middle, how it is made to the left, what it makes to the right.
 * A Branch is one item with its recipes (a few at a time), a Card is one recipe; a branch grows out of a card's slot.
 * Nothing is read before it is opened, and long lists are read a few milliseconds per frame.
 */
public final class Tree {
    static final int PAGE = 4, GAP = 22, SPACE = 8, HEAD_W = 128, CHIPS = 7;
    /** Shift-click opens at most this many branches, this deep. */
    static final int DEEP = 6, MOST = 60;
    /** Pages about an item, not recipes; and Create's machine versions of ordinary crafting recipes. */
    private static final Set<String> HIDDEN = Set.of("create:automatic_shaped", "create:automatic_shapeless", "create:automatic_packing", "create:automatic_brewing",
            "jei:information", "jei:tag_recipes/item", "jei:tag_recipes/block", "jei:tag_recipes/fluid", "thaumaturge:aspect_from_itemstack");

    public abstract static class Box {
        public float x, y;
        public int tx, ty, w, h;
        boolean placed;
        void at(int nx, int ny, Box from) {
            tx = nx;
            ty = ny;
            if (placed) return;
            placed = true;
            x = from == null ? nx : from.x;
            y = from == null ? ny : from.y + from.h / 2f - h / 2f;
        }
        void move(float f) {
            x = Math.abs(tx - x) < .5f ? tx : x + (tx - x) * f;
            y = Math.abs(ty - y) < .5f ? ty : y + (ty - y) * f;
        }
    }

    public static final class Root extends Box { }

    /** One slot of a card. Equal ingredients are drawn once, with their sum. */
    public record Cell(EmiIngredient what, boolean output, boolean kept, int dx, int dy) { }

    public final class Card extends Box {
        public final EmiRecipe recipe;
        public final Branch in;
        public final List<Cell> cells = new ArrayList<>();
        public final Map<Integer, Branch> open = new java.util.TreeMap<>();
        final int arrowX;
        private final Map<Integer, Box> loops = new HashMap<>();
        private final boolean[] more;

        Card(EmiRecipe r, Branch in) {
            recipe = r;
            this.in = in;
            List<EmiIngredient> a = merge(r.getInputs()), k = merge(r.getCatalysts()), o = merge(r.getOutputs());
            k.removeIf(c -> a.stream().anyMatch(i -> EmiIngredient.areEqual(i, c)));
            int left = a.size() + k.size(), cols = left <= 3 ? Math.max(1, left) : Math.max(3, (int) Math.ceil(Math.sqrt(left))), oc = o.size() <= 3 ? 1 : (o.size() + 2) / 3;
            int rows = Math.max(1, Math.max((left + cols - 1) / cols, (o.size() + oc - 1) / Math.max(1, oc)));
            for (int i = 0; i < left; i++) cells.add(new Cell(i < a.size() ? a.get(i) : k.get(i - a.size()), false, i >= a.size(), 6 + i % cols * 18, 18 + i / cols * 18));
            arrowX = 6 + cols * 18 + 3;
            for (int i = 0; i < o.size(); i++) cells.add(new Cell(o.get(i), true, false, arrowX + 13 + i % oc * 18, 18 + i / oc * 18));
            w = Math.max(arrowX + 13 + oc * 18 + 6, 84);
            h = 18 + rows * 18 + 6;
            more = new boolean[cells.size()];
            for (int i = 0; i < more.length; i++) {
                if (cells.get(i).output != in.uses) continue;
                List<EmiStack> l = cells.get(i).what.getEmiStacks();
                Box above = !l.isEmpty() && l.stream().limit(64).allMatch(s -> in.above(s) != null) ? in.above(l.get(0)) : null;
                if (above != null) loops.put(i, above);
                else more[i] = l.stream().limit(64).anyMatch(s -> !(in.uses ? manager.getRecipesByInput(s) : manager.getRecipesByOutput(s)).isEmpty());
            }
        }

        /** This slot shows an item that is already on the way to the middle: where it is, or null. */
        public Box loop(int i) { return loops.get(i); }
        /** This slot can grow a branch. */
        public boolean more(int i) { return more[i]; }

        int height() { return Math.max(h, sum(open.values().stream().mapToInt(Branch::height).toArray())); }

        void place(int edge, int top) {
            int s = in.uses ? 1 : -1, full = height();
            at(s > 0 ? edge : edge - w, top + (full - h) / 2, in);
            int y = top + (full - sum(open.values().stream().mapToInt(Branch::height).toArray())) / 2;
            for (Branch b : open.values()) { b.place(edge + s * (w + GAP), y, this); y += b.height() + SPACE; }
        }
    }

    public final class Branch extends Box {
        public final List<EmiStack> options;
        public final boolean uses;
        public final Card owner;
        public int pick, page, deep;
        /** Recipes shown at a time: one when the whole way down was opened, or it would be too much to read. */
        int per = PAGE;
        EmiRecipeCategory only;
        List<EmiRecipe> all = List.of();
        public final List<EmiRecipeCategory> kinds = new ArrayList<>();
        public List<Card> cards = List.of();
        boolean loaded;
        private List<EmiRecipe> raw = List.of();
        private int read;
        private Set<Object> seen;
        private Map<EmiRecipe, Integer> rank;

        Branch(List<EmiStack> options, boolean uses, Card owner) {
            this.options = options;
            this.uses = uses;
            this.owner = owner;
            for (int i = 0; i < Math.min(64, options.size()); i++)
                if ((owner == null || owner.in.above(options.get(i)) == null) && !lookup(options.get(i)).isEmpty()) { pick = i; break; }
            load();
        }

        public EmiStack stack() { return options.get(pick); }
        private List<EmiRecipe> lookup(EmiStack s) { return uses ? manager.getRecipesByInput(s) : manager.getRecipesByOutput(s); }

        /** The box that already shows this item between here and the middle. */
        Box above(EmiStack s) {
            for (Branch b = this; b != null; b = b.owner == null ? null : b.owner.in) if (s.isEqual(b.stack())) return b.owner == null ? root : b;
            return null;
        }

        private void load() {
            raw = lookup(stack());
            read = 0;
            seen = new HashSet<>();
            rank = new IdentityHashMap<>();
            all = new ArrayList<>();
            kinds.clear();
            only = null;
            page = 0;
            cards = List.of();
            loaded = false;
            size();
        }

        /** Reads on until the time is up. True if anything changed. */
        boolean step(long until) {
            if (loaded) return false;
            while (read < raw.size()) {
                EmiRecipe r = raw.get(read++);
                try { if (wanted(r)) { all.add(r); rank.put(r, rank(r)); if (!kinds.contains(r.getCategory())) kinds.add(r.getCategory()); } } catch (RuntimeException broken) { skipped(r, broken); }
                if ((read & 7) == 0 && System.nanoTime() > until) return false;
            }
            loaded = true;
            all.sort(Comparator.comparingInt(rank::get));
            kinds.sort(Comparator.comparingInt(Tree.this::order));
            raw = List.of();
            seen = null;
            rank = null;
            fill();
            return true;
        }

        private boolean wanted(EmiRecipe r) {
            EmiRecipeCategory c = r.getCategory();
            if (hidden.computeIfAbsent(c, Tree::isHidden)) return false;
            List<EmiStack> out = r.getOutputs();
            if (out.isEmpty() || uses && out.stream().allMatch(o -> o.isEqual(stack()))) return false;
            return seen.add(List.of(c, key(r.getInputs()), key(r.getCatalysts()), key(out)));
        }

        /** Recipes that only lead back to where we came from go last. */
        private int rank(EmiRecipe r) {
            var next = uses ? r.getOutputs() : r.getInputs();
            boolean back = !next.isEmpty() && next.stream().anyMatch(i -> !i.isEmpty() && i.getEmiStacks().stream().limit(16).allMatch(s -> above(s) != null));
            return order(r.getCategory()) + (back ? 100_000 : 0);
        }

        public List<EmiRecipe> shown() { return only == null ? all : all.stream().filter(r -> r.getCategory() == only).toList(); }
        int pages(int n) { return Math.max(1, (n + per - 1) / per); }
        int pages() { return pages(shown().size()); }

        private void fill() {
            List<Card> l = new ArrayList<>();
            for (EmiRecipe r : shown().stream().skip((long) page * per).limit(per).toList())
                try { l.add(new Card(r, this)); } catch (RuntimeException broken) { skipped(r, broken); }
            cards = l;
            size();
            if (deep <= 0 || l.isEmpty()) return;
            Card c = l.get(0);
            for (int i = 0; i < c.cells.size(); i++) if (c.more(i) && budget > 0) { budget--; grow(c, i, deep - 1); }
            deep = 0;
        }

        void turn(int by) { page = Math.floorMod(page + by, pages()); fill(); }
        void option(int by) { pick = Math.floorMod(pick + by, options.size()); load(); }
        void kind(EmiRecipeCategory c) { only = only == c ? null : c; page = 0; fill(); }

        private void size() {
            w = HEAD_W;
            h = 26 + (options.size() > 1 ? 11 : 0) + (kinds.size() > 1 ? (kinds.size() + CHIPS - 1) / CHIPS * 17 + 2 : 0);
        }

        int height() { return Math.max(h, sum(cards.stream().mapToInt(Card::height).toArray())); }

        void place(int edge, int top, Box from) {
            int s = uses ? 1 : -1, full = height();
            at(s > 0 ? edge : edge - w, top + (full - h) / 2, from);
            int y = top + (full - sum(cards.stream().mapToInt(Card::height).toArray())) / 2;
            for (Card c : cards) { c.place(edge + s * (w + GAP), y); y += c.height() + SPACE; }
        }
    }

    final EmiRecipeManager manager = EmiApi.getRecipeManager();
    public final EmiStack item;
    public final Root root = new Root();
    public final Branch made, used;
    boolean showMade, showUsed;
    private final Map<EmiRecipeCategory, Integer> order = new IdentityHashMap<>();
    private final Map<EmiRecipeCategory, Boolean> hidden = new IdentityHashMap<>();
    private int budget, told;
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("craftingtree");

    Tree(EmiStack item, boolean showMade, boolean showUsed) {
        this.item = item;
        this.showMade = showMade;
        this.showUsed = showUsed;
        for (EmiRecipeCategory c : manager.getCategories()) order.put(c, order.size() + 1);
        order.put(VanillaEmiRecipeCategories.CRAFTING, 0);
        root.w = 96;
        root.h = 58;
        made = new Branch(List.of(item), false, null);
        used = new Branch(List.of(item), true, null);
        layout(null);
    }

    /** A mod's recipe that fails when read is left out, and named once in the log. */
    private void skipped(EmiRecipe r, RuntimeException e) { if (told++ < 5) LOG.warn("Crafting tree: left out {} ({})", r.getId(), r.getCategory().getId(), e); }

    private int order(EmiRecipeCategory c) { return order.getOrDefault(c, 9999); }

    private static boolean isHidden(EmiRecipeCategory c) {
        String id = c.getId().toString();
        return c == VanillaEmiRecipeCategories.INFO || c == VanillaEmiRecipeCategories.FUEL || c == VanillaEmiRecipeCategories.COMPOSTING
                || c == VanillaEmiRecipeCategories.ANVIL_REPAIRING || c == VanillaEmiRecipeCategories.GRINDING || id.equals("emi:tag") || HIDDEN.contains(id);
    }

    private static Object key(List<? extends EmiIngredient> l) {
        List<Object> k = new ArrayList<>();
        for (EmiIngredient i : l) if (!i.isEmpty()) { k.add(i); k.add(i.getAmount()); }
        return k;
    }

    private static List<EmiIngredient> merge(List<? extends EmiIngredient> l) {
        List<EmiIngredient> r = new ArrayList<>();
        next:
        for (EmiIngredient i : l) {
            if (i == null || i.isEmpty()) continue;
            for (int k = 0; k < r.size(); k++) if (r.get(k).getChance() == i.getChance() && EmiIngredient.areEqual(r.get(k), i)) {
                r.set(k, r.get(k).copy().setAmount(r.get(k).getAmount() + i.getAmount()));
                continue next;
            }
            r.add(i);
        }
        return r;
    }

    private static int sum(int[] heights) {
        int t = 0;
        for (int i : heights) t += i + SPACE;
        return Math.max(0, t - SPACE);
    }

    /** Opens or folds the branch of a slot. */
    void toggle(Card c, int cell, boolean wholeWay) {
        if (c.open.containsKey(cell) && !wholeWay) c.open.remove(cell);
        else if (c.more(cell)) { budget = MOST; grow(c, cell, wholeWay ? DEEP : 0); }
        layout(c);
    }

    /** What shift-click does. */
    public void openAll(Card c, int cell) { toggle(c, cell, true); }

    private void grow(Card c, int cell, int deep) {
        Branch b = new Branch(List.copyOf(c.cells.get(cell).what.getEmiStacks()), c.in.uses, c);
        b.deep = deep;
        if (deep > 0 || c.in.per == 1) b.per = 1;
        c.open.put(cell, b);
    }

    /** Works out every place again; the box that was clicked stays where it is. */
    void layout(Box still) {
        int was = still == null ? 0 : still.ty;
        root.at(-root.w / 2, -root.h / 2, null);
        if (showMade) made.place(-root.w / 2 - GAP, -made.height() / 2, root);
        if (showUsed) used.place(root.w / 2 + GAP, -used.height() / 2, root);
        int by = still == null ? 0 : was - still.ty;
        if (by != 0) boxes(b -> b.ty += by);
    }

    public void boxes(Consumer<Box> f) {
        f.accept(root);
        if (showMade) boxes(made, f);
        if (showUsed) boxes(used, f);
    }

    private static void boxes(Branch b, Consumer<Box> f) {
        f.accept(b);
        for (Card c : b.cards) { f.accept(c); for (Branch n : c.open.values()) boxes(n, f); }
    }

    /** Reads recipes for a few milliseconds. */
    void work() {
        long until = System.nanoTime() + 4_000_000;
        List<Branch> todo = new ArrayList<>();
        boxes(b -> { if (b instanceof Branch n && !n.loaded) todo.add(n); });
        for (Branch b : todo) {
            if (b.step(until)) layout(b.owner == null ? root : b);
            if (System.nanoTime() > until) return;
        }
    }

    public boolean busy() { boolean[] any = {false}; boxes(b -> any[0] |= b instanceof Branch n && !n.loaded); return any[0]; }
}
