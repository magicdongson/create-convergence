package dev.convergence.nexus.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.convergence.nexus.compat.SupergearCompat;
import dev.convergence.nexus.Locks;
import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.ServerConfig;
import dev.convergence.nexus.client.adapter.Adapters;
import dev.convergence.nexus.client.adapter.PackUi;
import dev.convergence.nexus.client.adapter.SlotToggles;
import dev.convergence.nexus.client.page.InfoPage;
import dev.convergence.nexus.client.page.Page;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.client.page.SlotPages;
import dev.convergence.nexus.net.Net;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Nexus screen: tabs along the top, the chosen page above the inventory, and a pane on the left that shows the
 * character, the search, the crafting grid or the accessories. Up to three panes stand side by side. It decides where every slot of the menu is drawn.
 */
public final class NexusScreen extends AbstractContainerScreen<NexusMenu> {
    private static final int LEFT_W = 102, PANE_W = LEFT_W + 6, MAIN_W = 176, RAIL = 22, PAD = 7, BODY = 23, TAB = 20, GAP = 14;
    private static final int HIDDEN = -10000;
    /** The crafting grid inside the left pane. */
    static final int GRID_X = 7, GRID_Y = 8;
    private static final Field SLOT_X = field("x"), SLOT_Y = field("y");

    private enum Pane { MODEL, SEARCH, CRAFT, ACCESSORIES, BACKPACK }

    static String lastPage = "equipment";
    /** Page the next opening was asked for, or null for the start page of the settings. */
    static String ask;
    /** The panes as they were left, for "last" and for coming back from another screen. */
    private static List<Pane> lastPanes = List.of(Pane.MODEL);
    /** Set when the next opening is a return from another screen: it goes on with the same panes. */
    static boolean keepPanes;
    private static String query = "";

    private final List<Page> pages = new ArrayList<>();
    private Page page;
    private EditBox search;
    private int rows, head, pageH, invY, hotY, tabScroll, wornScroll, buffScroll, builtRevision = -1, age;
    /** The panes the player opened, and those of them that are shown now: some need a certain page, or more room. */
    private final List<Pane> open = new ArrayList<>();
    private List<Pane> shown = List.of(Pane.MODEL);
    /** Where the page and the buttons right of it start, and how wide it all is. */
    private int mainX = PANE_W, railX = PANE_W + MAIN_W + 4, wide = railX + RAIL;
    private boolean swallowRelease;
    /** The effects in the Convergence Armor's one big effect are listed in place of the character. */
    private boolean buffsOpen;
    /** Where the big effect was drawn, to click it. Null while it is not on screen. */
    private int[] buffsAt;
    private List<ItemStack> found = List.of();
    private final PackUi.Pane packPane;
    private final RecipeBook book;
    private EditBox bookSearch, terminalSearch;

    public NexusScreen(NexusMenu menu, Inventory inv, Component title) { super(menu, inv, title); packPane = PackUi.pane(menu); book = new RecipeBook(menu); if (!keepPanes) forgetSearch(); land(); }

    /** The player left an inventory: the search goes with it, if the settings say so. */
    static void forgetSearch() {
        if (!ClientConfig.get(ClientConfig.SEARCH_CLEAR)) return;
        query = "";
        RecipeBook.forgetSearch();
        if (dev.convergence.nexus.compat.TerminalCompat.ON && !dev.convergence.nexus.client.page.TerminalPage.query().isEmpty()) dev.convergence.nexus.client.page.TerminalPage.query("");
    }

    /** The panes to open with. */
    private void land() {
        List<? extends String> want = ClientConfig.get(ClientConfig.LANDING);
        if (keepPanes || want.contains("last")) open.addAll(lastPanes);
        else for (String w : want) for (Pane p : Pane.values()) if (p != Pane.BACKPACK && iconOf(p).equals(w) && !open.contains(p)) open.add(p);
        keepPanes = false;
        if (open.isEmpty()) open.add(Pane.MODEL);
        if (menu.group(NexusMenu.G_TERMINAL_CRAFT) != null && !open.contains(Pane.CRAFT)) { // its grid is what it was opened for
            if (open.size() < 2) open.clear();
            open.add(0, Pane.CRAFT);
        }
    }

    // ---- layout ----

    private static Field field(String name) {
        try {
            Field f = Slot.class.getField(name);
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Puts a slot at screen coordinates, or hides it. */
    public void pos(int index, int sx, int sy) {
        Slot s = menu.slots.get(index);
        try {
            SLOT_X.setInt(s, sx == HIDDEN ? HIDDEN : sx - leftPos + 1);
            SLOT_Y.setInt(s, sy == HIDDEN ? HIDDEN : sy - topPos + 1);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public void row(String group, int skip, int x, int y) {
        NexusMenu.Group g = menu.group(group);
        if (g != null) for (int i = g.start() + skip; i < g.end(); i++) pos(i, x + (i - g.start() - skip) * 18, y);
    }

    /** Places a group as a grid; rows that are not fully between top and bottom stay hidden. */
    public void grid(String group, int cols, int x, int y, int top, int bottom) {
        NexusMenu.Group g = menu.group(group);
        if (g == null) return;
        for (int i = g.start(); i < g.end(); i++) {
            int n = i - g.start(), sy = y + n / cols * 18;
            if (sy >= top && sy + 18 <= bottom) pos(i, x + n % cols * 18, sy);
        }
    }

    @Override
    protected void init() {
        applyScale();
        rows = ClientConfig.get(ClientConfig.ROWS);
        head = 0;
        if (menu.group(NexusMenu.G_STORE) != null) { // a big chest is shown whole where the window has room for it
            head = SlotPages.Store.HEAD;
            rows = Math.max(rows, Math.min(6, SlotPages.Store.rows(menu)));
        }
        if (menu.group(NexusMenu.G_TERMINAL) != null) { // as many rows as the window has room for
            head = dev.convergence.nexus.client.page.TerminalPage.HEAD;
            rows = Math.max(rows, 8);
        }
        while (rows > 3 && height(rows) + head > height - 2) rows--;
        pageH = rows * 18 + head + 2 * PAD;
        invY = BODY + pageH + GAP;
        hotY = invY + 54 + 2 * PAD + 2;
        imageHeight = hotY + 18 + 2 * PAD;
        super.init();
        topPos = Math.clamp((height - imageHeight) / 2 + ClientConfig.get(ClientConfig.OFFSET_Y), 0, Math.max(0, height - imageHeight));
        search = new SearchBox(font, leftPos + 8, topPos + BODY + 8, LEFT_W - 16, 14, Component.translatable("nexus.search"));
        search.setMaxLength(80);
        search.setHint(Component.translatable("nexus.search").withStyle(ChatFormatting.DARK_GRAY));
        search.setValue(query);
        search.setResponder(q -> { query = q; foundGlide.jump(0); findItems(); });
        addRenderableWidget(search);
        bookSearch = addRenderableWidget(book.init(leftPos, topPos + BODY, LEFT_W, paneH()));
        terminalSearch = null;
        if (menu.group(NexusMenu.G_TERMINAL) != null) {
            terminalSearch = new SearchBox(font, 0, 0, 100, 16, Component.translatable("nexus.search"));
            terminalSearch.setMaxLength(256);
            terminalSearch.setHint(Component.translatable("nexus.search").withStyle(ChatFormatting.DARK_GRAY));
            terminalSearch.setValue(dev.convergence.nexus.client.page.TerminalPage.query());
            terminalSearch.setResponder(dev.convergence.nexus.client.page.TerminalPage::query);
            addRenderableWidget(terminalSearch);
        }
        columns();
        rebuildPages();
        if (shown.contains(Pane.SEARCH)) findItems();
    }

    private List<EditBox> boxes() { return terminalSearch == null ? List.of(search, bookSearch) : List.of(search, bookSearch, terminalSearch); }

    /** Works out which panes are shown and where everything starts. The window stays centered, so a pane more or less moves all of it. */
    private void columns() {
        List<Pane> can = panes(), l = new ArrayList<>();
        int fit = Math.clamp((width - MAIN_W - 4 - RAIL) / PANE_W, 1, ClientConfig.get(ClientConfig.PANES));
        for (Pane p : open) if (can.contains(p) && l.size() < fit) l.add(p);
        if (l.isEmpty()) l.add(Pane.MODEL);
        if (shown.contains(Pane.BACKPACK) && !l.contains(Pane.BACKPACK) && packPane != null) packPane.commit();
        shown = l;
        if (menu.group(NexusMenu.G_TERMINAL_CRAFT) == null) lastPanes = List.copyOf(l);
        mainX = l.size() * PANE_W;
        railX = mainX + MAIN_W + 4;
        wide = imageWidth = railX + RAIL;
        leftPos = Math.clamp((width - wide) / 2 + ClientConfig.get(ClientConfig.OFFSET_X), 0, Math.max(0, width - wide));
        search.setX(paneX(Pane.SEARCH) + 8);
        search.visible = l.contains(Pane.SEARCH);
        book.move(paneX(Pane.CRAFT));
        bookSearch.visible = l.contains(Pane.CRAFT);
        if (!bookSearch.visible) book.hidden();
        for (EditBox b : boxes()) if (!b.visible && b.isFocused()) { b.setFocused(false); setFocused(null); }
    }

    private boolean shows(Pane p) { return shown.contains(p); }
    /** Left edge of a pane on the screen. */
    private int paneX(Pane p) { return leftPos + Math.max(0, shown.indexOf(p)) * PANE_W; }

    private static int height(int rows) { return BODY + rows * 18 + 2 * PAD + GAP + 54 + 2 * PAD + 2 + 18 + 2 * PAD; }

    /** A different GUI scale only for this screen; {@link #removed()} puts the game's own back. */
    private void applyScale() {
        int want = ClientConfig.get(ClientConfig.SCALE);
        var win = minecraft.getWindow();
        int real = win.calculateScale(want == 0 ? minecraft.options.guiScale().get() : want, minecraft.isEnforceUnicode());
        if (win.getGuiScale() != real) win.setGuiScale(real);
        width = win.getGuiScaledWidth();
        height = win.getGuiScaledHeight();
    }

    @Override
    public void removed() {
        letGo();
        if (packPane != null) packPane.commit();
        NexusClient.record(menu);
        super.removed();
        var win = minecraft.getWindow();
        int real = win.calculateScale(minecraft.options.guiScale().get(), minecraft.isEnforceUnicode());
        if (win.getGuiScale() != real) win.setGuiScale(real);
    }

    private void rebuildPages() {
        pages.clear();
        for (String id : ClientConfig.order()) {
            if (ClientConfig.has(ClientConfig.HIDDEN, id)) continue;
            switch (id) {
                case "equipment" -> pages.add(new SlotPages.Equipment());
                case "accessories" -> { if (size(NexusMenu.G_CURIOS) + size(NexusMenu.G_TOOLS) > 0) pages.add(new SlotPages.Accessories()); }
                case "books" -> { if (size(NexusMenu.G_BOOKS) > 0) pages.add(new SlotPages.Books()); }
                case "backpacks" -> {
                    int n = 0;
                    for (NexusMenu.Group g : menu.groups()) {
                        if (!g.id().startsWith(NexusMenu.G_PACK)) continue;
                        if (n++ > 0 && !ClientConfig.get(ClientConfig.PACK_TABS)) break;
                        pages.add(new SlotPages.Pack(menu, Integer.parseInt(g.id().substring(NexusMenu.G_PACK.length())), n));
                    }
                }
                default -> { if (Adapters.available(id)) pages.add(new InfoPage(id)); }
            }
        }
        if (pages.isEmpty()) pages.add(new SlotPages.Equipment());
        SlotPages.Mount mount = menu.group(NexusMenu.G_MOUNT) == null ? null : new SlotPages.Mount(menu);
        SlotPages.Store store = menu.group(NexusMenu.G_STORE) == null ? null : new SlotPages.Store(menu);
        Page terminal = menu.group(NexusMenu.G_TERMINAL) == null || !dev.convergence.nexus.compat.TerminalCompat.ON ? null : new dev.convergence.nexus.client.page.TerminalPage();
        Page station = menu.group(NexusMenu.G_STATION) == null ? null : new dev.convergence.nexus.client.page.StationPage(menu);
        Page opened = terminal != null ? terminal : station != null ? station : store != null ? store : mount;
        if (opened != null) pages.add(0, opened);
        boolean first = builtRevision < 0;
        if (first) {
            String start = ask == null ? ClientConfig.get(ClientConfig.START) : ask;
            if (!start.equals("last")) lastPage = start;
            ask = null;
        }
        if (!first && !guests.isEmpty()) dev.convergence.nexus.compat.SortedCompat.slotsMoved();
        builtRevision = menu.revision;
        Page want = first || ofOpened(page) ? opened : null;
        if (want != null) { select(want); return; }
        for (Page p : pages) if (p.id.equals(lastPage) || want == null && lastPage.equals("backpacks") && p instanceof SlotPages.Pack) want = p;
        select(want == null ? pages.get(0) : want);
    }

    /** The page of an animal or a storage that was opened in the world. */
    private static boolean ofOpened(Page p) { return p instanceof SlotPages.Mount || p instanceof SlotPages.Store || p instanceof dev.convergence.nexus.client.page.StationPage || terminal(p) != null; }
    /** The page as a terminal's, or null. The class is not touched without the terminal mod. */
    private static dev.convergence.nexus.client.page.TerminalPage terminal(Page p) {
        return dev.convergence.nexus.compat.TerminalCompat.ON && p instanceof dev.convergence.nexus.client.page.TerminalPage t ? t : null;
    }

    /** Sorted's buttons work on these pages as on a chest. */
    private static boolean holds(Page p) { return p instanceof SlotPages.Pack || p instanceof SlotPages.Store; }

    private int size(String group) { NexusMenu.Group g = menu.group(group); return g == null ? 0 : g.size(); }

    private void select(Page p) {
        page = p;
        if (!ofOpened(p)) lastPage = p.id; // next time the inventory opens where it was
        columns();
        page.bounds(leftPos + mainX + PAD, topPos + BODY + PAD, 162, pageH - 2 * PAD);
        int i = pages.indexOf(p), fit = tabsThatFit();
        tabScroll = Math.clamp(tabScroll, Math.max(0, i - fit + 1), Math.max(0, Math.min(i, pages.size() - fit)));
        if (terminalSearch != null) {
            var t = terminal(p);
            terminalSearch.visible = t != null;
            if (t == null) terminalSearch.setFocused(false);
            else { terminalSearch.setPosition(t.left(), t.top()); terminalSearch.setWidth(t.searchWidth()); }
        }
        sendView();
        placeAll();
    }

    private void sendView() {
        String v = page.view();
        menu.setView(v);
        act("view", v, 0);
    }

    private void placeAll() {
        for (int i = 0; i < menu.slots.size(); i++) pos(i, HIDDEN, HIDDEN);
        int x = leftPos + mainX + PAD;
        for (int i = 0; i < 27; i++) pos(NexusMenu.MAIN + i, x + i % 9 * 18, topPos + invY + PAD + i / 9 * 18);
        for (int i = 0; i < 9; i++) pos(NexusMenu.HOTBAR + i, x + i * 18, topPos + hotY + PAD);
        if (ServerConfig.on(ServerConfig.TRASH)) pos(NexusMenu.TRASH, leftPos + railX + 2, topPos + hotY + PAD);
        int py = topPos + BODY;
        for (Pane pane : shown) { int px = paneX(pane); switch (pane) {
            case MODEL -> {
                for (int i = 0; i < 4; i++) pos(NexusMenu.ARMOR + i, px + 6, py + 8 + i * 18);
                pos(NexusMenu.OFFHAND, px + 6, py + 8 + 4 * 18 + 4);
                NexusMenu.Group c = menu.group(NexusMenu.G_COSMETIC);
                if (c != null) for (int i = 0; i < c.size(); i++) pos(c.start() + i, px + LEFT_W - 24, py + 8 + i * 18);
            }
            case CRAFT -> {
                NexusMenu.Group c = menu.group(NexusMenu.G_TERMINAL_CRAFT);
                if (c != null) {
                    for (int i = 0; i < 9; i++) pos(c.start() + 1 + i, px + GRID_X + i % 3 * 18, py + GRID_Y + i / 3 * 18);
                    pos(c.start(), px + 76, py + GRID_Y + 6);
                    break;
                }
                for (int i = 0; i < 9; i++) if (menu.craftCellOpen(i) || menu.slots.get(NexusMenu.CRAFT + i).hasItem())
                    pos(NexusMenu.CRAFT + i, px + GRID_X + i % 3 * 18, py + GRID_Y + i / 3 * 18);
                pos(NexusMenu.RESULT, px + 76, py + GRID_Y + 6);
                NexusMenu.Group t = menu.group(NexusMenu.G_TABLE);
                if (t != null && t.size() > 0) pos(t.start(), px + 76, py + GRID_Y + 36);
            }
            case ACCESSORIES -> {
                grid(NexusMenu.G_CURIOS, 5, px + 6, py + 8 - wornScroll, py + 8, py + paneH() - 6);
                grid(NexusMenu.G_TOOLS, 5, px + 6, py + 12 - wornScroll + (size(NexusMenu.G_CURIOS) + 4) / 5 * 18, py + 8, py + paneH() - 6);
            }
            case BACKPACK -> { if (page instanceof SlotPages.Pack p) packPane.place(p.index, px, py, LEFT_W, paneH()); }
            case SEARCH -> {}
        } }
        page.place(this); // last: a page that shows the same slots wins
    }

    private int paneH() { return invY + 54 + 2 * PAD - BODY; }

    /** A pane's button. {@code beside}: opens or closes it next to the others instead of switching to it. */
    private void press(Pane p, boolean beside) {
        boolean was = shows(p);
        if (!beside) { open.clear(); open.add(p); }
        else if (was) { if (shown.size() < 2) return; open.remove(p); }
        else {
            open.remove(p);
            open.retainAll(shown);
            int fit = Math.clamp((width - MAIN_W - 4 - RAIL) / PANE_W, 1, ClientConfig.get(ClientConfig.PANES));
            while (open.size() >= fit) open.remove(open.size() - 1);
            open.add(p);
        }
        for (EditBox b : boxes()) b.setFocused(false);
        setFocused(null);
        relayout();
        if (p == Pane.SEARCH && shows(p) && !was) {
            if (ClientConfig.get(ClientConfig.SEARCH_FOCUS)) { setFocused(search); search.setFocused(true); }
            findItems();
        }
    }

    /** After the panes or the page changed: everything goes to its new place. */
    private void relayout() { select(page); }

    /** Opens the page that shows this slot. */
    private void reveal(int slot) {
        NexusMenu.Group g = menu.groupOf(slot);
        if (g == null) return;
        String id = switch (g.id()) {
            case NexusMenu.G_CURIOS, NexusMenu.G_CURIOS_COSMETIC, NexusMenu.G_TOOLS -> "accessories";
            case NexusMenu.G_BOOKS -> "books";
            case NexusMenu.G_TABLE -> { if (!shows(Pane.CRAFT)) press(Pane.CRAFT, false); yield ""; }
            case NexusMenu.G_ARMOR, NexusMenu.G_OFFHAND, NexusMenu.G_COSMETIC, NexusMenu.G_PACK_EQUIP, NexusMenu.G_BELT -> "equipment";
            default -> g.id();
        };
        for (Page p : pages) if (p.id.equals(id)) { select(p); return; }
    }

    // ---- actions ----

    private void act(String kind, String group, int arg) { PacketDistributor.sendToServer(new Net.Action(menu.containerId, kind, group, arg)); }

    @Override
    protected void containerTick() {
        super.containerTick();
        age++;
        if (menu.incomplete && age % 10 == 0) menu.retryLayout();
        if (menu.revision != builtRevision) rebuildPages();
        else if (shows(Pane.CRAFT) && age % 5 == 0) placeAll(); // the grid grows when a crafting table is picked up
        if (shows(Pane.CRAFT)) book.tick();
        if (terminalSearch != null && !terminalSearch.getValue().equals(dev.convergence.nexus.client.page.TerminalPage.query())) // typed in EMI's own box
            terminalSearch.setValue(dev.convergence.nexus.client.page.TerminalPage.query());
        page.tick(this);
        if (age % 10 == 0) NexusClient.record(menu);
        if (age % 10 == 0 && (shows(Pane.SEARCH) || !query.isEmpty())) findItems();
    }

    // ---- search ----

    /** All words must match. @word looks at the mod, #word at the item tags, anything else at the name. */
    public static boolean matches(ItemStack s) { return matches(s, query); }

    static boolean matches(ItemStack s, String query) {
        if (query.isBlank()) return true;
        if (s.isEmpty()) return false;
        var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem());
        String name = null;
        for (String w : query.toLowerCase(java.util.Locale.ROOT).trim().split("\\s+")) {
            boolean ok;
            if (w.startsWith("@")) ok = id.getNamespace().contains(w.substring(1));
            else if (w.startsWith("#")) ok = s.getTags().anyMatch(t -> t.location().toString().contains(w.substring(1)));
            else {
                if (name == null) {
                    name = s.getHoverName().getString();
                    if (ClientConfig.get(ClientConfig.SEARCH_TOOLTIPS))
                        for (Component c : Screen.getTooltipFromItem(Minecraft.getInstance(), s)) name += "\n" + c.getString();
                    name = name.toLowerCase(java.util.Locale.ROOT);
                }
                ok = name.contains(w);
            }
            if (!ok) return false;
        }
        return true;
    }

    private static boolean carried(NexusMenu.Group g) { return !g.id().equals(NexusMenu.G_CRAFT) && !g.id().equals(NexusMenu.G_MOUNT) && !g.id().equals(NexusMenu.G_STORE) && !g.id().equals(NexusMenu.G_STATION) && !g.id().equals(NexusMenu.G_TERMINAL_CRAFT); }

    /** Items of the same kind side by side. */
    public static int byType(ItemStack a, ItemStack b) { return ItemOrder.BY_TYPE.compare(a, b); }

    /** Everything the player carries, equal items added together. */
    public List<ItemStack> allItems(boolean onlyMatches) {
        List<ItemStack> l = new ArrayList<>();
        for (NexusMenu.Group g : menu.groups()) {
            if (!carried(g)) continue;
            for (int i = g.start(); i < g.end(); i++) {
                ItemStack s = menu.slots.get(i).getItem();
                if (s.isEmpty() || onlyMatches && !matches(s)) continue;
                ItemStack same = null;
                for (ItemStack o : l) if (ItemStack.isSameItemSameComponents(o, s)) { same = o; break; }
                if (same == null) l.add(s.copy()); else same.setCount(same.getCount() + s.getCount());
            }
        }
        l.sort(ItemOrder.BY_TYPE);
        return l;
    }

    private void findItems() { found = query.isBlank() ? List.of() : allItems(true); }

    public void revealItem(ItemStack s) {
        for (NexusMenu.Group g : menu.groups()) {
            if (!carried(g)) continue;
            for (int i = g.start(); i < g.end(); i++)
                if (ItemStack.isSameItemSameComponents(menu.slots.get(i).getItem(), s)) { reveal(i); return; }
        }
    }

    // ---- buttons other mods add ----

    private final List<net.minecraft.client.gui.components.AbstractWidget> guests = new ArrayList<>();

    /** Sorted's buttons stay clickable but are drawn here, in the chosen theme. */
    @Override
    protected <T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.components.Renderable
            & net.minecraft.client.gui.narration.NarratableEntry> T addRenderableWidget(T w) {
        if (!w.getClass().getName().startsWith("com.sorted.") || !(w instanceof net.minecraft.client.gui.components.AbstractWidget a)) return super.addRenderableWidget(w);
        guests.add(a);
        return addWidget(w);
    }

    @Override
    protected void clearWidgets() {
        super.clearWidgets();
        guests.clear();
    }

    private void drawGuests(GuiGraphics g, int mx, int my, float partial) {
        if (guests.isEmpty()) return;
        dev.convergence.nexus.compat.SortedCompat.arrange(guests, holds(page), leftPos + mainX, topPos + BODY + pageH - 1);
        for (var w : guests) {
            if (!w.visible) continue;
            // its own drawing also updates hover and tooltip, so it runs, but far outside the window
            g.pose().pushPose();
            g.pose().translate(20000, 0, 0);
            w.render(g, mx, my, partial);
            g.pose().popPose();
            boolean hover = w.active && w.isHovered();
            Ui.button(g, w.getX(), w.getY(), w.getWidth(), w.getHeight(), false, hover);
            g.pose().pushPose();
            g.pose().translate(w.getX() + 3, w.getY() + 3, 0);
            g.pose().scale(0.625f, 0.625f, 1f);
            Ui.icon(g, dev.convergence.nexus.compat.SortedCompat.icon(w), 0, 0, !w.active ? Ui.dim() : hover ? Ui.accent() : Ui.icon());
            g.pose().popPose();
        }
    }

    // ---- drawing ----

    @Override
    public void renderTransparentBackground(GuiGraphics g) {
        switch (Ui.theme()) {
            case TRANSPARENT -> g.fillGradient(0, 0, width, height, 0x30101010, 0x50101010);
            case DARK_TRANSPARENT -> g.fillGradient(0, 0, width, height, 0x60080808, 0x80080808);
            default -> super.renderTransparentBackground(g);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        if (popup() == null) { renderAll(g, mx, my, partial); return; }
        renderAll(g, -1000, -1000, partial);
        g.pose().pushPose();
        packPane.drawPopup(g, mx, my, partial);
        g.pose().popPose();
    }

    private net.minecraft.client.gui.components.events.ContainerEventHandler popup() { return packPane == null ? null : packPane.popup(); }

    private void renderAll(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        drawGuests(g, mx, my, partial);
        g.pose().pushPose();
        g.pose().translate(0, 0, 260);
        for (Slot s : menu.slots) {
            if (s.x < -1000) continue;
            int x = leftPos + s.x, y = topPos + s.y;
            if (!query.isBlank() && ClientConfig.get(ClientConfig.SEARCH_DIM) && s.hasItem() && !matches(s.getItem()))
                g.fill(x, y, x + 16, y + 16, 0xB0101010);
            if (s instanceof NexusMenu.InventorySlot i && i.locked()) {
                g.pose().pushPose();
                g.pose().translate(x + 8.5f, y - 1.5f, 0);
                g.pose().scale(0.55f, 0.55f, 1f);
                Ui.icon(g, "lock", 0, 0, Ui.accent());
                g.pose().popPose();
            }
        }
        for (SlotToggles.Toggle t : SlotToggles.of(menu)) {
            int x = leftPos + t.slot().x + 11, y = topPos + t.slot().y - 2;
            g.fill(x, y, x + 7, y + 7, 0xFF08080A);
            g.fill(x + 1, y + 1, x + 6, y + 6, Ui.in(mx, my, x, y, 7, 7) ? 0xFFFFFFFF : t.on() ? 0xFF7FC27A : 0xFF8A4A42);
        }
        g.pose().popPose();
        Chains.drawFalls(g);
        drawTooltips(g, mx, my);
    }

    private PageBuilder.Tip tip = new PageBuilder.Tip();

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        tip = new PageBuilder.Tip();
        drawTabs(g, mx, my);
        int x = leftPos + mainX;
        Ui.sprite(g, "panel", x, topPos + BODY, MAIN_W, pageH);
        Ui.sprite(g, "panel", x, topPos + invY, MAIN_W, 54 + 2 * PAD);
        Ui.sprite(g, "panel", x, topPos + hotY, MAIN_W, 18 + 2 * PAD);
        drawMiddle(g, mx, my);
        drawRail(g, mx, my);
        for (Pane p : shown) drawPane(p, g, mx, my);
        for (Slot s : menu.slots) {
            if (s.x < -1000) continue;
            boolean closed = !s.isActive() || s.index >= NexusMenu.CRAFT && s.index < NexusMenu.ARMOR && !menu.craftCellOpen(s.index - NexusMenu.CRAFT);
            Ui.sprite(g, closed ? "slot_closed" : "slot", leftPos + s.x - 1, topPos + s.y - 1, 18, 18);
            int lock = dev.convergence.nexus.client.adapter.PackUi.lock(s);
            if (lock == 0) continue;
            Chains.track(s.index, lock == 2, leftPos + s.x, topPos + s.y);
            if (lock == 2) Chains.draw(g, leftPos + s.x, topPos + s.y, 1f);
        }
        page.draw(this, g, mx, my, tip);
        page.drawScrollbar(this, g);
        for (EditBox b : boxes()) if (b instanceof SearchBox s && s.overX(mx, my)) { tip.item = ItemStack.EMPTY; tip.lines = List.of(Component.translatable("nexus.search.clear")); }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {}

    private int tabsThatFit() { return (wide - RAIL - 4) / TAB; }

    private void drawTabs(GuiGraphics g, int mx, int my) {
        int fit = tabsThatFit();
        for (int i = tabScroll; i < Math.min(pages.size(), tabScroll + fit); i++) {
            Page p = pages.get(i);
            int x = leftPos + (i - tabScroll) * TAB, y = topPos;
            boolean on = p == page, hover = Ui.in(mx, my, x, y, TAB, TAB);
            Ui.sprite(g, on ? "tab_on" : hover ? "tab_hover" : "tab", x, y, TAB, TAB);
            int c = on ? Ui.accent() : hover ? Ui.text() : Ui.icon();
            if (p.label() != null) g.drawString(font, p.label(), x + (TAB - font.width(p.label())) / 2 + 1, y + 6, c, Ui.glass());
            else Ui.icon(g, p.icon(), x + 2, y + 2, c);
            if (hover) tip.lines = List.of(p.title());
        }
        if (tabScroll > 0) g.drawString(font, "<", leftPos - 7, topPos + 6, Ui.dim(), Ui.glass());
        if (tabScroll + fit < pages.size()) g.drawString(font, ">", leftPos + fit * TAB + 1, topPos + 6, Ui.dim(), Ui.glass());
        iconButton(g, "settings", leftPos + railX, topPos - 1, false, mx, my, "nexus.settings");
    }

    private void iconButton(GuiGraphics g, String icon, int x, int y, boolean on, int mx, int my, String... keys) {
        boolean hover = Ui.in(mx, my, x, y, RAIL, RAIL);
        Ui.button(g, x, y, RAIL, RAIL, on, hover);
        Ui.icon(g, icon, x + 3, y + 3, on ? Ui.accent() : hover ? Ui.text() : Ui.icon());
        if (!hover) return;
        List<Component> l = new ArrayList<>();
        for (String k : keys) l.add(l.isEmpty() ? Component.translatable(k) : Component.translatable(k).withStyle(ChatFormatting.GRAY));
        tip.lines = l;
    }

    private record Small(String icon, int x, String name, Component detail, Runnable click) {}

    /** The small buttons between the page and the inventory. */
    private List<Small> middle() {
        List<Small> l = new ArrayList<>();
        // with a backpack open Sorted's own button fills the backpack, so the chests around get a button too
        if (holds(page) && !guests.isEmpty())
            l.add(new Small("storage", leftPos + mainX + 80, "nexus.store.nearby", Component.translatable("nexus.store.nearby.hint"), () -> dev.convergence.nexus.compat.SortedCompat.nearby(this, false, hasControlDown() ? 2 : hasShiftDown() ? 1 : 0)));
        if (page instanceof SlotPages.Pack p)
            l.add(new Small("settings", leftPos + mainX + (guests.isEmpty() ? 71 : 62), "nexus.pack.open", Component.translatable("nexus.pack.open.hint"), () -> press(shows(Pane.BACKPACK) && shown.size() == 1 ? Pane.MODEL : Pane.BACKPACK, shows(Pane.BACKPACK) && shown.size() > 1)));
        var t = terminal(page);
        if (t != null) for (int i = 0; i < dev.convergence.nexus.client.page.TerminalPage.BULK.size(); i++) {
            String b = dev.convergence.nexus.client.page.TerminalPage.BULK.get(i);
            l.add(new Small(dev.convergence.nexus.client.page.TerminalPage.bulkIcon(b), leftPos + mainX + 6 + i * 18, "brassterminal." + b, Component.translatable("brassterminal." + b + ".hint"), () -> t.bulk(b)));
        }
        if (page instanceof SlotPages.Mount m && dev.convergence.nexus.compat.HorseCompat.cart(m.animal()))
            l.add(new Small("storage", leftPos + mainX + (guests.isEmpty() ? 154 : 80), "nexus.mount.cart", Component.translatable("nexus.mount.cart.hint"), () -> dev.convergence.nexus.compat.HorseCompat.openCart(m.animal())));
        return l;
    }

    private void drawMiddle(GuiGraphics g, int mx, int my) {
        int y = topPos + BODY + pageH - 1;
        boolean pack = holds(page);
        if (terminal(page) == null && (guests.isEmpty() || !pack)) {
            // the ornament moves aside for Sorted's buttons
            int w = guests.isEmpty() ? 121 : 88, dx = leftPos + mainX + (guests.isEmpty() ? (MAIN_W - w) / 2 : 6);
            g.enableScissor(dx, y, dx + w, y + 16);
            g.blitSprite(Nexus.rl(Ui.theme().name().toLowerCase(java.util.Locale.ROOT) + "/divider"), dx + (w - 121) / 2, y + 3, 121, 9);
            g.disableScissor();
        }
        for (Small s : middle()) {
            boolean hover = Ui.in(mx, my, s.x, y, 16, 16);
            Ui.button(g, s.x, y, 16, 16, false, hover);
            g.pose().pushPose();
            g.pose().translate(s.x + 3, y + 3, 0);
            g.pose().scale(0.625f, 0.625f, 1f);
            Ui.icon(g, s.icon, 0, 0, hover ? Ui.accent() : Ui.icon());
            g.pose().popPose();
            if (hover) tip.lines = List.of(Component.translatable(s.name), s.detail.copy().withStyle(ChatFormatting.GRAY));
        }
    }

    private List<Pane> panes() {
        List<Pane> l = new ArrayList<>(List.of(Pane.MODEL, Pane.SEARCH));
        // a Storage Terminal does not craft: that is what the Crafting Terminal is for
        if (terminal(page) == null || menu.group(NexusMenu.G_TERMINAL_CRAFT) != null) l.add(Pane.CRAFT);
        if (size(NexusMenu.G_CURIOS) + size(NexusMenu.G_TOOLS) > 0 && ClientConfig.get(ClientConfig.ACCESSORIES_PANE)) l.add(Pane.ACCESSORIES);
        if (packPane != null && page instanceof SlotPages.Pack) l.add(Pane.BACKPACK);
        return l;
    }

    private static String iconOf(Pane p) { return p.name().toLowerCase(java.util.Locale.ROOT); }

    private void drawRail(GuiGraphics g, int mx, int my) {
        int x = leftPos + railX, y = topPos + BODY;
        for (Pane p : panes()) {
            if (ClientConfig.get(ClientConfig.PANES) < 2) iconButton(g, iconOf(p), x, y, shows(p), mx, my, "nexus.pane." + iconOf(p));
            else iconButton(g, iconOf(p), x, y, shows(p), mx, my, "nexus.pane." + iconOf(p), ClientConfig.get(ClientConfig.PANE_ADDS) ? "nexus.pane.toggle" : "nexus.pane.beside");
            y += RAIL + 2;
        }
        if (proneFits()) iconButton(g, "prone", x, proneY(), dev.convergence.nexus.Prone.is(menu.player), mx, my, "nexus.prone", "nexus.prone.hint");
        iconButton(g, "vanilla", x, topPos + invY + 54 + 2 * PAD - RAIL, false, mx, my, ofOpened(page) ? "nexus.mount.original" : "nexus.vanilla");
        if (ServerConfig.on(ServerConfig.TRASH)) {
            Ui.sprite(g, "panel", x - 1, topPos + hotY + PAD - 3, 24, 24);
            Slot t = menu.slots.get(NexusMenu.TRASH);
            if (!t.hasItem()) trashIcon = true; else trashIcon = false;
            if (Ui.in(mx, my, x, topPos + hotY + PAD - 2, RAIL, RAIL) && menu.getCarried().isEmpty() && !t.hasItem())
                tip.lines = List.of(Component.translatable("nexus.trash"), Component.translatable("nexus.trash.hint").withStyle(ChatFormatting.GRAY));
        }
        if (ServerConfig.on(ServerConfig.ROTATE))
            iconButton(g, "rotate", leftPos + (LEFT_W - RAIL) / 2, topPos + hotY + 5, false, mx, my, "nexus.rotate", "nexus.rotate.hint");
    }

    private int proneY() { return topPos + invY + 54 + 2 * PAD - 2 * RAIL - 2; }
    /** A very low window with every pane button has no room for it; the key still works. */
    private boolean proneFits() { return proneY() >= topPos + BODY + panes().size() * (RAIL + 2); }

    private boolean trashIcon;

    @Override
    protected void renderSlot(GuiGraphics g, Slot s) {
        super.renderSlot(g, s);
        if (s.index == NexusMenu.TRASH && trashIcon) Ui.icon(g, "trash", s.x, s.y, Ui.dim());
    }

    private void drawPane(Pane pane, GuiGraphics g, int mx, int my) {
        int x = paneX(pane), y = topPos + BODY, h = paneH();
        Ui.sprite(g, "pane", x, y, LEFT_W, h);
        switch (pane) {
            case MODEL -> drawModel(g, x, y, h, mx, my);
            case CRAFT -> {
                g.drawString(font, "\u2192", x + 65, y + GRID_Y + 11, Ui.dim(), Ui.glass());
                NexusMenu.Group terminal = menu.group(NexusMenu.G_TERMINAL_CRAFT);
                drawClear(g, terminal != null, mx, my);
                boolean table = terminal == null && ServerConfig.crafting() == ServerConfig.CraftingGrid.NEEDS_CRAFTING_TABLE;
                for (int i = 0; i < 9 && table; i++) {
                    if (menu.craftCellOpen(i) || menu.slots.get(NexusMenu.CRAFT + i).hasItem()) continue;
                    int cx = x + GRID_X + i % 3 * 18, cy = y + GRID_Y + i / 3 * 18;
                    Ui.sprite(g, "slot_closed", cx, cy, 18, 18);
                    if (Ui.in(mx, my, cx, cy, 18, 18)) tip.lines = List.of(Component.translatable("nexus.craft.hint"));
                }
                book.draw(g, mx, my, tip);
            }
            case BACKPACK -> packPane.draw(g, mx, my, minecraft.getTimer().getGameTimeDeltaPartialTick(false), tip);
            case SEARCH -> drawSearch(g, x, y, h, mx, my);
            case ACCESSORIES -> {
                if (page instanceof SlotPages.Accessories) g.drawWordWrap(font, Component.translatable("nexus.pane.shown_right"), x + 8, y + 10, LEFT_W - 16, Ui.dim());
            }
        }
    }

    private static final int CLEAR_H = 15;
    private int clearX() { return paneX(Pane.CRAFT) + GRID_X; }
    private int clearY() { return topPos + BODY + GRID_Y + 57; }
    private static int clearW() { return LEFT_W - 2 * GRID_X; }

    private boolean gridHolds() {
        NexusMenu.Group c = menu.group(NexusMenu.G_TERMINAL_CRAFT);
        int from = c == null ? NexusMenu.CRAFT : c.start() + 1;
        for (int i = from; i < from + 9; i++) if (menu.slots.get(i).hasItem()) return true;
        return false;
    }

    /** Empties the grid: into the inventory, or into the storage of a terminal. */
    private void drawClear(GuiGraphics g, boolean terminal, int mx, int my) {
        boolean any = gridHolds(), over = Ui.in(mx, my, clearX(), clearY(), clearW(), CLEAR_H);
        Ui.button(g, clearX(), clearY(), clearW(), CLEAR_H, false, any && over);
        Component c = Component.translatable("nexus.craft.clear");
        int color = !any ? Ui.dim() : over ? Ui.accent() : Ui.text(), w = 12 + font.width(c), at = clearX() + (clearW() - w) / 2;
        g.pose().pushPose();
        g.pose().translate(at, clearY() + 2.5f, 0);
        g.pose().scale(0.625f, 0.625f, 1f);
        Ui.icon(g, "deposit", 0, 0, color);
        g.pose().popPose();
        g.drawString(font, c, at + 12, clearY() + 4, color, Ui.glass());
        if (over) tip.lines = List.of(c, Component.translatable(terminal ? "brassterminal.clear.hint" : "nexus.craft.clear.hint").withStyle(ChatFormatting.GRAY));
    }

    private boolean previewing() {
        var mode = ClientConfig.get(ClientConfig.PREVIEW);
        return hoveredSlot != null && hoveredSlot.hasItem()
                && (mode == ClientConfig.Preview.ALWAYS || mode == ClientConfig.Preview.SHIFT && hasShiftDown());
    }

    private void drawModel(GuiGraphics g, int x, int y, int h, int mx, int my) {
        int left = x + 26, right = x + LEFT_W - (menu.group(NexusMenu.G_COSMETIC) == null ? 8 : 26);
        if (previewing()) {
            ItemStack s = hoveredSlot.getItem();
            g.pose().pushPose();
            g.pose().translate((left + right) / 2f - 24, y + 28, 0);
            g.pose().scale(3f, 3f, 1f);
            g.renderItem(s, 0, 0);
            g.pose().popPose();
            g.drawWordWrap(font, s.getHoverName(), x + 8, y + 104, LEFT_W - 14, Ui.text());
            return;
        }
        MobEffectInstance big = SupergearCompat.big(menu.player);
        buffsAt = null;
        if (big == null) buffsOpen = false;
        if (buffsOpen) { drawBuffs(g, big, x, y, mx, my); return; }
        List<MobEffectInstance> fx = ClientConfig.get(ClientConfig.EFFECTS) ? SupergearCompat.shown(menu.player) : List.of();
        // the level sits on its own line, and the model is cut off below it, however tall the hat
        String level = Integer.toString(menu.player.experienceLevel);
        int lx = (left + right - font.width(level)) / 2, ly = y + 7;
        for (int[] o : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) g.drawString(font, level, lx + o[0], ly + o[1], 0xFF000000, false);
        g.drawString(font, level, lx, ly, 0xFF80FF20, false);
        if (Ui.in(mx, my, left, ly - 2, right - left, 12)) tip.lines = List.of(Component.translatable("nexus.level", menu.player.experienceLevel),
                Component.literal(Math.round(menu.player.experienceProgress * menu.player.getXpNeededForNextLevel()) + " / " + menu.player.getXpNeededForNextLevel()).withStyle(ChatFormatting.GRAY));
        int top = y + 18;
        if (ClientConfig.get(ClientConfig.MODEL)) {
            int bottom = y + h - (fx.isEmpty() ? 8 : 30), size = Math.min((right - left) * 11 / 10, (bottom - top) * 10 / 22);
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left, top, right, bottom, size, 0.0625f, mx, my, menu.player);
        }
        int shown = fx.size() > 5 ? 4 : fx.size();
        for (int i = 0; i < shown; i++) {
            int ex = x + 6 + i * 18, ey = y + h - 25;
            MobEffectInstance e = fx.get(i);
            g.blit(ex, ey, 0, 18, 18, minecraft.getMobEffectTextures().get(e.getEffect()));
            if (e.getAmplifier() > 0) Ui.corner(g, Integer.toString(e.getAmplifier() + 1), ex + 18, ey + 18, 0xFFFFFFFF);
            if (e == big) {
                buffsAt = new int[]{ex, ey, 18, 18};
                if (Ui.in(mx, my, ex, ey, 18, 18)) tip.lines = Descriptions.with(List.of(effectName(e), buffCount(SupergearCompat.buffs()).copy().withStyle(ChatFormatting.GRAY),
                        Component.translatable("nexus.buffs.open").withStyle(ChatFormatting.GOLD)));
            } else if (Ui.in(mx, my, ex, ey, 18, 18)) tip.lines = Descriptions.with(List.of(effectName(e),
                    MobEffectUtil.formatDuration(e, 1f, minecraft.level.tickRateManager().tickrate()).copy().withStyle(ChatFormatting.GRAY)));
        }
        if (shown < fx.size()) g.drawString(font, "+" + (fx.size() - shown), x + 6 + shown * 18 + 2, y + h - 20, Ui.dim(), Ui.glass());
    }

    private static final int BUFF_COLS = 5;

    private int buffRows() { return (paneH() - 36) / 18; }

    private static Component buffCount(List<SupergearCompat.Buff> buffs) { return Component.translatable("nexus.buffs.count", buffs.stream().filter(SupergearCompat.Buff::on).count(), buffs.size()); }

    private void drawBuffs(GuiGraphics g, MobEffectInstance big, int x, int y, int mx, int my) {
        List<SupergearCompat.Buff> buffs = SupergearCompat.buffs();
        buffsAt = new int[]{x + 4, y + 4, LEFT_W - 8, 22};
        boolean over = Ui.in(mx, my, x + 4, y + 4, LEFT_W - 8, 22);
        g.blit(x + 6, y + 6, 0, 18, 18, minecraft.getMobEffectTextures().get(big.getEffect()));
        Ui.label(g, effectName(big), x + 28, y + 6, LEFT_W - 34, over ? Ui.accent() : Ui.text());
        Ui.label(g, buffCount(buffs), x + 28, y + 16, LEFT_W - 34, Ui.dim());
        if (over) tip.lines = Descriptions.with(List.of(effectName(big), Component.translatable("nexus.buffs.close").withStyle(ChatFormatting.GOLD)));
        int rows = (buffs.size() + BUFF_COLS - 1) / BUFF_COLS, fit = buffRows();
        buffScroll = Math.clamp(buffScroll, 0, Math.max(0, rows - fit));
        for (int i = buffScroll * BUFF_COLS; i < Math.min(buffs.size(), (buffScroll + fit) * BUFF_COLS); i++) {
            int[] at = buffAt(i);
            SupergearCompat.Buff b = buffs.get(i);
            if (!b.on()) g.setColor(0.35f, 0.35f, 0.35f, 0.6f);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            g.blit(at[0], at[1], 0, 18, 18, minecraft.getMobEffectTextures().get(b.effect()));
            g.setColor(1, 1, 1, 1);
            if (b.on() && b.amplifier() > 0) Ui.corner(g, Integer.toString(b.amplifier() + 1), at[0] + 18, at[1] + 18, 0xFFFFFFFF);
            if (!Ui.in(mx, my, at[0], at[1], 18, 18)) continue;
            g.fill(at[0], at[1], at[0] + 18, at[1] + 18, 0x40FFFFFF);
            tip.lines = Descriptions.with(List.of(effectName(b.shown()), Component.translatable(b.on() ? "nexus.buffs.on" : "nexus.buffs.off").withStyle(b.on() ? ChatFormatting.GREEN : ChatFormatting.RED)));
        }
        if (rows > fit) {
            int track = fit * 18, bar = Math.max(8, track * fit / rows);
            g.fill(x + LEFT_W - 5, y + 30, x + LEFT_W - 3, y + 30 + track, 0x40000000);
            int at = y + 30 + (track - bar) * buffScroll / (rows - fit);
            g.fill(x + LEFT_W - 5, at, x + LEFT_W - 3, at + bar, Ui.accent());
        }
    }

    /** Where an effect of the list is drawn. */
    private int[] buffAt(int i) {
        int n = i - buffScroll * BUFF_COLS;
        return new int[]{paneX(Pane.MODEL) + 5 + n % BUFF_COLS * 18, topPos + BODY + 30 + n / BUFF_COLS * 18};
    }

    private boolean clickBuff(double mx, double my) {
        List<SupergearCompat.Buff> buffs = SupergearCompat.buffs();
        for (int i = buffScroll * BUFF_COLS; i < Math.min(buffs.size(), (buffScroll + buffRows()) * BUFF_COLS); i++) {
            int[] at = buffAt(i);
            if (pressed(mx, my, at[0], at[1], 18, 18)) { SupergearCompat.toggle(buffs.get(i)); return true; }
        }
        return false;
    }

    public static Component effectName(MobEffectInstance e) {
        var n = e.getEffect().value().getDisplayName().copy();
        if (e.getAmplifier() > 0) n.append(" ").append(e.getAmplifier() < 10 ? Component.translatable("enchantment.level." + (e.getAmplifier() + 1)) : Component.literal("" + (e.getAmplifier() + 1)));
        return n;
    }

    private static final int FOUND_COLS = 4;

    private int foundRows() { return (paneH() - 34) / 20; }
    private final Glide foundGlide = new Glide(20);
    private int foundMax() { return Math.max(0, (found.size() + FOUND_COLS - 1) / FOUND_COLS - foundRows()) * 20; }

    private void drawSearch(GuiGraphics g, int x, int y, int h, int mx, int my) {
        if (found.isEmpty()) {
            g.drawWordWrap(font, Component.translatable(query.isBlank() ? "nexus.search.help" : "nexus.search.none"), x + 8, y + 30, LEFT_W - 16, Ui.dim());
            return;
        }
        int off = (int) Math.round(foundGlide.now(foundMax())), first = off / 20, low = y + 28 + foundRows() * 20 - 1;
        boolean inside = my >= y + 28 && my < low;
        g.enableScissor(x, y + 28, x + LEFT_W, low);
        for (int i = first * FOUND_COLS; i < Math.min(found.size(), (first + foundRows() + 1) * FOUND_COLS); i++) {
            int n = i - first * FOUND_COLS, sx = x + 10 + n % FOUND_COLS * 21, sy = y + 28 + n / FOUND_COLS * 20 - off % 20;
            ItemStack s = found.get(i);
            Ui.slot(g, sx, sy);
            g.renderItem(s, sx + 1, sy + 1);
            if (s.getCount() > 1) Ui.corner(g, Ui.shortCount(s.getCount()), sx + 17, sy + 17, 0xFFFFFFFF);
            if (inside && Ui.in(mx, my, sx, sy, 18, 18)) {
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x40FFFFFF);
                tip.item = s;
                tip.lines = List.of(Component.translatable("nexus.search.show").withStyle(ChatFormatting.GOLD));
            }
        }
        g.disableScissor();
    }

    /** Text without an item. The variant for items announces an empty item here, on which Obscure Tooltips 4.2.5 crashes. */
    private void plainTooltip(GuiGraphics g, List<Component> l, int mx, int my) {
        List<net.minecraft.util.FormattedCharSequence> lines = new ArrayList<>();
        for (Component c : l) lines.addAll(font.split(c, 240));
        if (!lines.isEmpty()) g.renderTooltip(font, lines, mx, my);
    }

    private void drawTooltips(GuiGraphics g, int mx, int my) {
        for (SlotToggles.Toggle t : SlotToggles.of(menu))
            if (Ui.in(mx, my, leftPos + t.slot().x + 11, topPos + t.slot().y - 2, 7, 7)) { plainTooltip(g, List.of(t.tip()), mx, my); return; }
        if (hoveredSlot != null && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            Component n = SlotToggles.name(menu, hoveredSlot);
            Component help = SlotToggles.help(menu, hoveredSlot);
            if (help != null) { plainTooltip(g, List.of(n, help.copy().withStyle(net.minecraft.ChatFormatting.GRAY)), mx, my); return; }
            if (n != null) { g.renderTooltip(font, n, mx, my); return; }
        }
        if (tip.lines != null && menu.getCarried().isEmpty()) {
            List<Component> l = new ArrayList<>();
            if (!tip.item.isEmpty()) l.addAll(Screen.getTooltipFromItem(minecraft, tip.item));
            l.addAll(tip.lines);
            if (tip.item.isEmpty()) plainTooltip(g, l, mx, my);
            else g.renderTooltip(font, l, tip.item.getTooltipImage(), tip.item, mx, my);
            return;
        }
        renderTooltip(g, mx, my);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack s) {
        List<Component> l = super.getTooltipFromContainerItem(s);
        if (hoveredSlot instanceof NexusMenu.InventorySlot i && ServerConfig.on(ServerConfig.LOCKING) && (i.locked() || hasShiftDown()))
            l.add(Component.translatable(i.locked() ? "nexus.locked" : "nexus.lock.hint", NexusClient.LOCK.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
        return l;
    }

    // ---- input ----

    private static boolean down(net.minecraft.client.KeyMapping k) {
        return !k.isUnbound() && k.getKey().getType() == InputConstants.Type.KEYSYM
                && InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), k.getKey().getValue());
    }

    private Slot slotAt(double mx, double my) {
        for (Slot s : menu.slots) if (s.x > -1000 && s.isActive() && isHovering(s.x, s.y, 16, 16, mx, my)) return s;
        return null;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (popup() != null) { popup().mouseClicked(mx, my, button); swallowRelease = popup() == null; return true; }
        letGo();
        if (button == 0 && (taken = barAt(mx, my)) != null) {
            grip = taken.grip(my);
            moveBar(my);
            return true;
        }
        if (button == 0 && menu.getCarried().isEmpty() && (pulled = pullAt(mx, my)) != null) {
            // it is a click only when the mouse has not moved until it is let go
            pullX = mx; pullY = pullLast = my; pullRest = 0; pulling = false;
            for (EditBox b : boxes()) if (b.isFocused()) { b.setFocused(false); setFocused(null); }
            return true;
        }
        if (handleClick(mx, my, button)) { swallowRelease = true; return true; }
        swallowRelease = false;
        for (EditBox b : boxes()) if (b.isFocused() && !b.isMouseOver(mx, my)) { b.setFocused(false); setFocused(null); }
        fromSlot = button == 0 && menu.getCarried().isEmpty() && hoveredSlot != null && hoveredSlot.hasItem() && !hasShiftDown();
        return super.mouseClicked(mx, my, button);
    }

    /** The left button went down on an item in a slot: letting go over a terminal's list stores it. */
    private boolean fromSlot;

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (popup() != null) { popup().mouseReleased(mx, my, button); return true; }
        if (taken != null && button == 0) { taken = null; return true; }
        if (pulled != null && button == 0) {
            boolean click = !pulling;
            letGo();
            if (click) handleClick(pullX, pullY, 0);
            return true;
        }
        if (swallowRelease) { swallowRelease = false; return true; }
        if (button == 0) {
            if (fromSlot && dev.convergence.nexus.compat.TerminalCompat.ON) dropOnTerminal(mx, my);
            fromSlot = false;
        }
        return super.mouseReleased(mx, my, button);
    }

    private void dropOnTerminal(double mx, double my) {
        if (currentPage() instanceof dev.convergence.nexus.client.page.TerminalPage t) t.dropped(mx, my);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (popup() != null) { popup().mouseDragged(mx, my, button, dx, dy); return true; }
        if (taken != null && button == 0) { moveBar(my); return true; }
        if (pulled != null && button == 0) {
            if (!pulling && Math.abs(my - pullY) < 4) return true;
            pulling = true;
            pull(my - pullLast);
            pullLast = my;
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    // ---- lists are pulled with the mouse ----

    /** The bar that is held, and where on its handle. */
    private Bar taken;
    private double grip;

    /** The bar under the mouse, or null. */
    private Bar barAt(double mx, double my) {
        for (Bar b : bars()) if (b.over(mx, my)) return b;
        return null;
    }

    /** All bars that can be seen right now. Tests use it too. */
    public List<Bar> bars() {
        List<Bar> l = new ArrayList<>();
        if (shows(Pane.CRAFT) && book.bar() instanceof Bar b) l.add(b);
        if (shows(Pane.BACKPACK) && packPane.bar() instanceof Bar b) l.add(b);
        if (page.bar(this) instanceof Bar b) l.add(b);
        return l;
    }

    private void moveBar(double my) { taken.move(my, grip); placeAll(); }

    private enum Pull { RECIPES, FOUND, PACK, PAGE }
    private Pull pulled;
    private boolean pulling;
    private double pullX, pullY, pullLast, pullRest;

    /** The list under the mouse, or null. Lists with real slots are not pulled: there a drag spreads items. */
    private Pull pullAt(double mx, double my) {
        if (shows(Pane.CRAFT) && book.over(mx, my)) return Pull.RECIPES;
        if (shows(Pane.SEARCH) && Ui.in(mx, my, paneX(Pane.SEARCH), topPos + BODY + 28, LEFT_W, foundRows() * 20)) return Pull.FOUND;
        if (shows(Pane.BACKPACK) && packPane.pullable(mx, my)) return Pull.PACK;
        return page instanceof dev.convergence.nexus.client.page.InfoPage && page.maxScroll(this) > 0 && Ui.in(mx, my, leftPos + mainX, topPos + BODY, MAIN_W, pageH) ? Pull.PAGE : null;
    }

    private void pull(double dy) {
        switch (pulled) {
            case RECIPES -> book.drag(dy);
            case FOUND -> foundGlide.drag(dy, foundMax());
            case PAGE -> pullRest = page.pull(this, dy + pullRest);
            case PACK -> { pullRest += dy; while (Math.abs(pullRest) >= 21) { packPane.scroll(Math.signum(pullRest)); pullRest -= 21 * Math.signum(pullRest); } }
        }
    }

    /** Wherever the mouse is let go, also outside the list or the window. */
    private void letGo() {
        if (pulled == Pull.RECIPES) book.release();
        if (pulled == Pull.FOUND) foundGlide.release();
        pulled = null;
        taken = null;
    }

    /** For tests: how far the recipes are scrolled. */
    public int recipesAt() { return book.scrolled(); }
    /** For tests: the corner of the first recipe. */
    public int[] recipesPlace() { return book.place(); }

    @Override
    public boolean charTyped(char c, int mods) {
        if (popup() != null) { popup().charTyped(c, mods); return true; }
        return shows(Pane.BACKPACK) && packPane.type(c, mods) || super.charTyped(c, mods);
    }

    private boolean pressed(double mx, double my, int x, int y, int w, int h) {
        if (!Ui.in(mx, my, x, y, w, h)) return false;
        Ui.click();
        return true;
    }

    private boolean handleClick(double mx, double my, int button) {
        if (shows(Pane.BACKPACK) && packPane.click(mx, my, button)) return true;
        if (shows(Pane.CRAFT) && book.click(mx, my, button)) return true;
        if (shows(Pane.CRAFT) && button == 0 && gridHolds() && pressed(mx, my, clearX(), clearY(), clearW(), CLEAR_H)) {
            if (menu.group(NexusMenu.G_TERMINAL_CRAFT) != null) dev.convergence.nexus.compat.TerminalCompat.clearGrid(menu);
            else act("clear_grid", "", 0);
            return true;
        }
        if (button <= 1) {
            int y = topPos + BODY;
            for (Pane p : panes()) {
                if (pressed(mx, my, leftPos + railX, y, RAIL, RAIL)) { press(p, button == 1 || hasShiftDown() || ClientConfig.get(ClientConfig.PANE_ADDS)); return true; }
                y += RAIL + 2;
            }
        }
        if (button == 1 && terminalSearch != null && terminalSearch.isMouseOver(mx, my)) { terminalSearch.setValue(""); return true; }
        for (SlotToggles.Toggle t : SlotToggles.of(menu))
            if (button == 0 && pressed(mx, my, leftPos + t.slot().x + 11, topPos + t.slot().y - 2, 7, 7)) { t.click().run(); return true; }
        if (button == 0 && down(NexusClient.LOCK) && slotAt(mx, my) instanceof NexusMenu.InventorySlot s && ServerConfig.on(ServerConfig.LOCKING)) {
            act("lock", "", s.getContainerSlot());
            Ui.click();
            return true;
        }
        if (button == 0 && shows(Pane.MODEL) && buffsAt != null && pressed(mx, my, buffsAt[0], buffsAt[1], buffsAt[2], buffsAt[3])) {
            buffsOpen = !buffsOpen;
            buffScroll = 0;
            return true;
        }
        if (button == 0 && shows(Pane.MODEL) && buffsOpen && clickBuff(mx, my)) return true;
        if (button == 0) {
            for (int i = tabScroll; i < Math.min(pages.size(), tabScroll + tabsThatFit()); i++)
                if (pressed(mx, my, leftPos + (i - tabScroll) * TAB, topPos, TAB, TAB)) { select(pages.get(i)); return true; }
            if (pressed(mx, my, leftPos + railX, topPos - 1, RAIL, RAIL)) { NexusClient.launch(() -> minecraft.setScreen(new SettingsScreen(null))); return true; }
            if (proneFits() && pressed(mx, my, leftPos + railX, proneY(), RAIL, RAIL)) { NexusClient.toggleProne(); return true; }
            if (pressed(mx, my, leftPos + railX, topPos + invY + 54 + 2 * PAD - RAIL, RAIL, RAIL)) {
                if (page instanceof SlotPages.Store || page instanceof dev.convergence.nexus.client.page.StationPage || terminal(page) != null) NexusClient.openStorageScreen(menu.containerId);
                else if (page instanceof SlotPages.Mount) NexusClient.openMountScreen(menu.containerId);
                else NexusClient.openVanilla();
                return true;
            }
            if (shows(Pane.SEARCH)) {
                int off = (int) Math.round(foundGlide.now(foundMax())), top = topPos + BODY + 28;
                for (int i = 0; i < found.size() && my >= top && my < top + foundRows() * 20; i++) {
                    if (pressed(mx, my, paneX(Pane.SEARCH) + 10 + i % FOUND_COLS * 21, top + i / FOUND_COLS * 20 - off, 18, 18)) { revealItem(found.get(i)); return true; }
                }
            }
        }
        if (!guests.isEmpty() && dev.convergence.nexus.compat.SortedCompat.click(this, guests, holds(page), mx, my, button)) return true;
        for (Small s : middle()) {
            if (button != 0 || !pressed(mx, my, s.x, topPos + BODY + pageH - 1, 16, 16)) continue;
            s.click.run();
            return true;
        }
        if (button <= 1 && ServerConfig.on(ServerConfig.ROTATE) && pressed(mx, my, leftPos + (LEFT_W - RAIL) / 2, topPos + hotY + 5, RAIL, RAIL)) {
            act("rotate", "", button == 0 ? 1 : -1);
            return true;
        }
        return page.click(this, mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (popup() != null) { popup().mouseScrolled(mx, my, dx, dy); return true; }
        if (shows(Pane.BACKPACK) && Ui.in(mx, my, paneX(Pane.BACKPACK), topPos + BODY, LEFT_W, paneH())) { packPane.scroll(dy); return true; }
        if (Ui.in(mx, my, leftPos, topPos, wide - RAIL, TAB)) {
            int i = Math.clamp(pages.indexOf(page) - (long) Math.signum(dy), 0, pages.size() - 1);
            if (pages.get(i) != page) { select(pages.get(i)); Ui.click(); }
            return true;
        }
        if (Ui.in(mx, my, leftPos + mainX, topPos + BODY, MAIN_W, pageH) && page.scroll(this, dy)) { placeAll(); return true; }
        for (Pane pane : shown) if (Ui.in(mx, my, paneX(pane), topPos + BODY, LEFT_W, paneH())) {
            if (pane == Pane.SEARCH) {
                foundGlide.wheel(dy, foundMax());
                return true;
            }
            if (pane == Pane.MODEL && buffsOpen) { buffScroll -= (int) Math.signum(dy); return true; } // kept in range when it is drawn
            if (pane == Pane.CRAFT) { book.scroll(dy); return true; }
            if (pane == Pane.ACCESSORIES) {
                int over = Math.max(0, ((size(NexusMenu.G_CURIOS) + 4) / 5 + (size(NexusMenu.G_TOOLS) + 4) / 5) * 18 + 4 - (paneH() - 14));
                wornScroll = Math.clamp(wornScroll - (long) Math.signum(dy) * 18, 0, (over + 17) / 18 * 18);
                placeAll();
                return true;
            }
        }
        return super.mouseScrolled(mx, my, dx, dy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (popup() != null) { popup().keyPressed(key, scan, mods); return true; }
        if (shows(Pane.BACKPACK) && packPane.key(key, scan, mods)) return true;
        for (EditBox b : boxes()) {
            if (!b.isFocused() || key == InputConstants.KEY_ESCAPE) continue;
            b.keyPressed(key, scan, mods);
            return true; // letters must not close the screen or throw items
        }
        if (ClientConfig.get(ClientConfig.BACKPACKED) && PackUi.isOpenKey(key, scan)) {
            if (page instanceof SlotPages.Pack) { onClose(); return true; }
            for (Page p : pages) if (p instanceof SlotPages.Pack) { select(p); return true; }
        }
        return super.keyPressed(key, scan, mods);
    }

    /** The item under the mouse that lies in no slot, as it was drawn last. */
    public ItemStack itemUnderMouse() { return tip.item; }

    /** Used by the settings and by test tools. */
    public Page currentPage() { return page; }
}
