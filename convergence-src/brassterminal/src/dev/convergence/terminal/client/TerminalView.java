package dev.convergence.terminal.client;

import dev.convergence.terminal.StorageNetwork.Entry;
import dev.convergence.terminal.TerminalMenu;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** What a terminal shows: the network's items, searched and sorted. Used by the terminal's own screen and by Nexus. */
public final class TerminalView {
    private static final String[] SORT = {"count", "name", "mod"};
    /** Kept for the session, so a terminal opens as it was left. */
    private static int sort;
    private static boolean reverse;
    private static String query = "";
    /** EMI's search as it was last seen, to tell which of the two search boxes was changed. */
    private static String emi = "";

    private final TerminalMenu menu;
    private List<Entry> list = List.of();
    private int seen = -1;
    private String compiled;
    private Predicate<ItemStack> test = s -> true;
    private long total;

    public TerminalView(TerminalMenu menu) {
        this.menu = menu;
        if (linked()) query = emi = Emi.text();
    }

    public List<Entry> list() { return list; }
    public long total() { return total; }
    public boolean noStorage() { return menu.revision > 0 && menu.entries.isEmpty(); }
    public boolean loaded() { return menu.revision > 0; }

    // ---- search ----

    public static String query() { return query; }
    public static void query(String q) {
        query = q;
        if (linked() && !q.equals(emi)) { emi = q; Emi.text(q); }
    }

    public static boolean canLink() { return ModList.get().isLoaded("emi"); }
    public static boolean linked() { return canLink() && ClientSetup.linkEmi(); }
    public static void toggleLink() {
        ClientSetup.linkEmi(!ClientSetup.linkEmi());
        if (linked()) query(query);
    }

    /** Every tick. @return true if the list changed */
    public boolean tick() {
        if (linked() && !Emi.text().equals(emi)) query = emi = Emi.text();
        if (menu.revision == seen && query.equals(compiled)) return false;
        boolean sameSearch = query.equals(compiled);
        if (!sameSearch) { compiled = query; test = compile(query); known.clear(); }
        seen = menu.revision;
        rebuild(sameSearch && Screen.hasShiftDown());
        return true;
    }

    /** All of EMI's search language where EMI is installed: @mod, #tag, $tooltip, -without, one|other, /pattern/. */
    private static Predicate<ItemStack> compile(String q) {
        if (q.isBlank()) return s -> true;
        if (canLink()) {
            try { return Emi.compile(q); } catch (RuntimeException | LinkageError e) { /* the plain search below does */ }
        }
        String[] words = q.trim().toLowerCase(Locale.ROOT).split("\\s+");
        return s -> {
            for (String w : words) {
                boolean ok = w.startsWith("@") ? BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().contains(w.substring(1))
                        : w.startsWith("#") ? s.getTags().anyMatch(t -> t.location().toString().contains(w.substring(1)))
                        : s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(w);
                if (!ok) return false;
            }
            return true;
        };
    }

    private static final class Emi {
        static String text() { return dev.emi.emi.api.EmiApi.getSearchText(); }
        static void text(String q) { dev.emi.emi.api.EmiApi.setSearchText(q); }
        static Predicate<ItemStack> compile(String q) {
            var c = new dev.emi.emi.search.EmiSearch.CompiledQuery(q);
            return s -> c.isEmpty() || c.test(dev.emi.emi.api.stack.EmiStack.of(s));
        }
    }

    // ---- order ----

    private record Known(String name, String id, boolean shown) {}
    /** Name and search result of every item, so that only new ones are looked at when something is stored. */
    private final Map<Key, Known> known = new HashMap<>();
    private record Key(ItemStack s) {
        @Override public boolean equals(Object o) { return o instanceof Key k && ItemStack.isSameItemSameComponents(s, k.s); }
        @Override public int hashCode() { return ItemStack.hashItemAndComponents(s); }
    }

    /** @param hold keep items where they are, so the one under the mouse does not move away while taking */
    private void rebuild(boolean hold) {
        record Row(Entry e, String name, String id) {}
        List<Row> rows = new ArrayList<>();
        total = 0;
        if (known.size() > 2 * menu.entries.size() + 64) known.clear();
        for (Entry e : menu.entries) {
            Known k = known.computeIfAbsent(new Key(e.stack()), n -> new Known(n.s.getHoverName().getString().toLowerCase(Locale.ROOT), BuiltInRegistries.ITEM.getKey(n.s.getItem()).toString(), test.test(n.s)));
            if (!k.shown) continue;
            rows.add(new Row(e, k.name, k.id));
            total += e.count();
        }
        Comparator<Row> byName = Comparator.comparing(Row::name), by = switch (sort) {
            case 1 -> byName;
            case 2 -> Comparator.comparing(Row::id);
            default -> Comparator.<Row>comparingLong(r -> -r.e.count()).thenComparing(byName);
        };
        if (reverse) by = by.reversed();
        if (hold) {
            Map<Integer, Integer> was = new HashMap<>();
            for (int i = 0; i < list.size(); i++) was.putIfAbsent(ItemStack.hashItemAndComponents(list.get(i).stack()), i);
            by = Comparator.<Row>comparingInt(r -> was.getOrDefault(ItemStack.hashItemAndComponents(r.e.stack()), Integer.MAX_VALUE)).thenComparing(by);
        }
        rows.sort(by);
        list = rows.stream().map(Row::e).toList();
    }

    /** Left button: the next order; right button: the other way round. */
    public void nextSort(boolean back) {
        if (back) reverse = !reverse; else { sort = (sort + 1) % SORT.length; reverse = false; }
        rebuild(false);
    }
    public static int sortMode() { return sort; }
    public static boolean sortDown() { return (sort == 0) != reverse; }
    public static Component sortName() { return Component.translatable("brassterminal.sort", Component.translatable("brassterminal.sort." + SORT[sort] + (reverse ? "_r" : ""))); }

    // ---- shared by both screens ----

    /** Tells the server what a click on an item of the list means. */
    public void click(ItemStack proto, int button, boolean shift) {
        // the item on the cursor belongs to the menu that is really open, which may be Nexus around this one
        boolean carrying = !menu.player().containerMenu.getCarried().isEmpty();
        if (!carrying && proto.isEmpty()) shift = false; // still sent: the server may already know of an item that was just taken
        menu.sendClick(proto, carrying ? button == 1 ? 5 : 0 : shift ? 2 : button == 1 ? 1 : button == 2 ? 5 : 0);
    }

    /** Inventory slots that may be stored by the bulk buttons. Nexus also leaves out what Sorted protects. */
    public static java.util.function.LongSupplier storable = () -> ((1L << 36) - 1) & ~0x1FFL;

    public void bulk(int kind) { menu.sendBulk(kind, storable.getAsLong()); }

    public static String shortCount(long n) {
        if (n < 1000) return Long.toString(n);
        if (n < 10_000) return String.format(Locale.ROOT, "%.1fk", Math.floor(n / 100.0) / 10);
        if (n < 1_000_000) return n / 1000 + "k";
        if (n < 10_000_000) return String.format(Locale.ROOT, "%.1fM", Math.floor(n / 100_000.0) / 10);
        return n < 1_000_000_000 ? n / 1_000_000 + "M" : n / 1_000_000_000 + "B";
    }

    /** The item's own tooltip with the exact stored amount below its name. */
    public static List<Component> tooltip(Entry e) {
        List<Component> tip = new ArrayList<>(Screen.getTooltipFromItem(net.minecraft.client.Minecraft.getInstance(), e.stack()));
        tip.add(Math.min(1, tip.size()), Component.translatable("brassterminal.stored", String.format("%,d", e.count())).withStyle(net.minecraft.ChatFormatting.GOLD));
        return tip;
    }
}
