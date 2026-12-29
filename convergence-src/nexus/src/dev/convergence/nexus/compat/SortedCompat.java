package dev.convergence.nexus.compat;

import com.sorted.api.SortedProtection;
import com.sorted.api.SortedStorage;
import com.sorted.cache.ContainerCacheManager;
import com.sorted.cache.ContainerSnapshot;
import com.sorted.client.CacheWorlds;
import com.sorted.client.SortedClient;
import com.sorted.client.gui.SortButtonWidget;
import dev.convergence.nexus.Locks;
import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.NexusMenu;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.fml.ModList;

/**
 * Sorted does all sorting, storing and taking. This tells it which slots are backpack storage, both in Nexus and in
 * Backpacked's own screen, which slots are locked, and where its buttons go. Loaded only when Sorted is installed.
 */
public final class SortedCompat {
    private SortedCompat() {}

    /** What a chest held this long ago is still taken for true. */
    private static final long SEEN_MS = 15_000;

    public static void register() {
        SortedProtection.register(Nexus.ID, slot -> {
            var p = Minecraft.getInstance().player;
            return p != null && Locks.locked(p, slot) ? SortedProtection.LOCKED : null;
        });
        SortedStorage.register("nexus:nexus", i -> menu() instanceof NexusMenu m && m.inOpenPack(i) && m.slots.get(i).isActive());
        if (TerminalCompat.ON) Terminals.register();
        var c = com.sorted.config.ConfigManager.get();
        c.storageBlockList = with(c.storageBlockList, STORAGE);
        c.storageMenus = with(c.storageMenus, MENUS);
        if (ModList.get().isLoaded("backpacked")) SortedStorage.register("backpacked:backpack", Packs::storage);
        // written before LearnedMixin: these blocks were taken for something that opens Nexus, and Sorted then turned away their real menu
        if (c.storageBlocks != null && c.storageBlocks.values().removeIf(b -> b != null && "nexus:nexus".equals(b.menu))) com.sorted.config.ConfigManager.save();
    }

    // ---- reading chests without a sound, see Quiet ----

    /** Sorted is about to click this container only to see what is in it. */
    public static void looks(net.minecraft.core.BlockPos pos) {
        var con = Minecraft.getInstance().getConnection();
        if (con != null && con.hasChannel(dev.convergence.nexus.net.Net.Look.TYPE))
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.convergence.nexus.net.Net.Look(pos));
    }

    /** For Sorted it is as if the lid had moved. */
    public static void looked(net.minecraft.core.BlockPos pos) { SortedClient.onBlockEvent(pos, 1, 1); }

    // ---- sorting in one step, see Arrange ----

    private static int request, pending, tries;
    private static boolean again;
    /** Sorted's own way, for the test that compares the two. */
    static boolean clicksOnly;

    /** Asks the server for the whole layout at once. @return false if it cannot: Sorted then clicks as it always did */
    public static boolean ask(AbstractContainerMenu menu, List<Integer> slots, List<net.minecraft.world.item.ItemStack> now, List<net.minecraft.world.item.ItemStack> want, Runnable clicks) {
        int[] moves = dev.convergence.nexus.Arrange.moves(slots, now, want);
        if (moves == null || moves.length == 0) return false;
        return send(menu, false, moves, clicks);
    }

    public static boolean askQuick(AbstractContainerMenu menu, List<Integer> slots, Runnable clicks) {
        return !slots.isEmpty() && slots.size() <= 2048 && send(menu, true, slots.stream().mapToInt(Integer::intValue).toArray(), clicks);
    }

    private static boolean send(AbstractContainerMenu menu, boolean quick, int[] moves, Runnable clicks) {
        var con = Minecraft.getInstance().getConnection();
        if (clicksOnly || con == null || !con.hasChannel(dev.convergence.nexus.net.Net.Arrange.TYPE)) return false;
        com.sorted.sort.SortQueue.awaitServer(menu.containerId, clicks);
        pending = ++request;
        if (!again) tries = 0;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.convergence.nexus.net.Net.Arrange(pending, menu.containerId, menu.slots.size(), quick, moves));
        return true;
    }

    /** Something changed while the plan was under way: plan again from what is there now, a few times, before falling back to clicks. */
    public static void arranged(int id, int result) {
        if (id != pending || !com.sorted.sort.SortQueue.awaitsServer()) return;
        pending = 0;
        again = result == dev.convergence.nexus.Arrange.CHANGED && ++tries <= 3;
        if (!again) tries = 0;
        com.sorted.sort.SortQueue.serverAnswered(result == dev.convergence.nexus.Arrange.DONE);
        again = false;
    }

    /** Asked by Sorted's planner: may this plan go to the server? A repeated one normally may not. */
    public static boolean viaServer(boolean sorted) { return sorted || again; }

    /** Inventory slots that Sorted would store: never the hotbar, nor anything that is locked, kept or on its lists. */
    public static long storable() {
        var p = Minecraft.getInstance().player;
        long m = 0;
        for (int i = 9; p != null && i < 36; i++) {
            var s = p.getInventory().getItem(i);
            if (!s.isEmpty() && !com.sorted.sort.InventorySorter.isTransferProtected(s, i)) m |= 1L << i;
        }
        return m;
    }

    /** Storage that Sorted would only know after somebody opened one of each kind. Not Lootr's chests: they are not for keeping things. */
    private static final String[] STORAGE = {"betterend:*_cabinet", "betternether:*_cabinet", "betternether:chest_of_drawers", "mynethersdelight:*_cabinet", "arsdelight:*_cabinet", "farmers_spell:*_cabinet",
        "farmersdelight:*basket", "immersiveengineering:crate", "immersiveengineering:reinforced_crate", "ars_nouveau:repository", "kaleidoscope_chinesefood:*freezer"};

    /** The same for storage that has a kind of screen of its own. */
    private static final String[] MENUS = {"immersiveengineering:woodencrate", "kaleidoscope_chinesefood:freezer_menu"};

    private static List<String> with(List<String> have, String[] more) {
        List<String> l = new java.util.ArrayList<>(have == null ? List.of() : have);
        for (String m : more) if (!l.contains(m)) l.add(m);
        return l;
    }

    private static final java.util.Set<String> VAULTS = java.util.Set.of("create:item_vault", "create_connected:item_silo", "immersiveengineering:silo");

    public static boolean isVault(net.minecraft.world.level.block.Block b) { return VAULTS.contains(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).toString()); }

    private static int vaults = -1, wait;

    /** Vaults come after the chests that Sorted opens by itself, so the two never move the same stack. */
    public static void vaultsNext(int kind) { vaults = TerminalCompat.ON ? kind : -1; wait = 2; }

    public static void tick() {
        if (vaults < 0 || wait-- > 0 || SortedClient.isNearbyTransferRunning()) return;
        TerminalCompat.vaults(vaults, storable());
        vaults = -1;
    }

    private static final class Terminals {
        static void register() {
            dev.convergence.terminal.client.TerminalView.storable = SortedCompat::storable;
            dev.convergence.terminal.Payloads.contents = c -> {
                var mc = Minecraft.getInstance();
                var cache = ContainerCacheManager.getActive();
                if (mc.level == null || cache == null) return;
                String dim = CacheWorlds.key(mc.level);
                for (var box : c.boxes()) {
                    var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(box.pos()).getBlock());
                    if (id.getNamespace().equals("minecraft")) continue; // Sorted opens and reads those itself
                    List<com.sorted.cache.ItemEntry> l = new java.util.ArrayList<>();
                    for (var e : box.items()) add(e.stack().copyWithCount((int) Math.min(e.count(), Integer.MAX_VALUE)), l);
                    cache.recordContainer(new ContainerSnapshot(dim, box.pos(), com.sorted.cache.ContainerType.MODDED, System.currentTimeMillis(), l));
                }
            };
        }

        private static java.lang.reflect.Method add;

        /** Written the way Sorted writes it, so what is inside a stored shulker box is found too. */
        private static void add(net.minecraft.world.item.ItemStack s, List<com.sorted.cache.ItemEntry> to) {
            try {
                if (add == null) {
                    add = SortedClient.class.getDeclaredMethod("addContainerStack", net.minecraft.world.item.ItemStack.class, List.class);
                    add.setAccessible(true);
                }
                add.invoke(null, s, to);
            } catch (ReflectiveOperationException | RuntimeException e) {
                to.add(new com.sorted.cache.ItemEntry(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), s.getHoverName().getString()));
            }
        }
    }

    private static AbstractContainerMenu menu() {
        var p = Minecraft.getInstance().player;
        return p == null ? null : p.containerMenu;
    }

    private static final class Packs {
        /** Only unlocked storage slots; augment slots and slots that still have to be bought are left out. */
        static boolean storage(int i) {
            var m = menu();
            return m != null && i < m.slots.size() && m.slots.get(i) instanceof com.mrcrayfish.backpacked.inventory.container.slot.BackpackSlot s && s.isUnlocked();
        }
    }

    /** Its queued clicks were meant for the slots as they were. */
    public static void slotsMoved() { com.sorted.sort.SortQueue.cancel(); }

    private static java.lang.reflect.Method record;

    /** Has Sorted note down what a chest holds, as it does while the chest's own screen is open. */
    public static void record(AbstractContainerMenu chest, net.minecraft.core.BlockPos pos) {
        if (!(chest instanceof net.minecraft.world.inventory.ChestMenu) && !(chest instanceof net.minecraft.world.inventory.ShulkerBoxMenu)) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || ContainerCacheManager.getActive() == null) return;
        var now = mc.player.containerMenu;
        try {
            if (record == null) {
                record = SortedClient.class.getDeclaredMethod("recordOpenContainer", Minecraft.class, net.minecraft.core.BlockPos.class, String.class);
                record.setAccessible(true);
            }
            mc.player.containerMenu = chest; // it reads the open menu
            record.invoke(null, mc, pos, CacheWorlds.key(mc.level));
        } catch (ReflectiveOperationException | RuntimeException e) {
            Nexus.LOG.debug("Nexus: Sorted did not note the chest at {}: {}", pos, e.toString());
        } finally {
            mc.player.containerMenu = now;
        }
    }

    private static final java.util.Map<AbstractWidget, String> KINDS = new java.util.WeakHashMap<>();

    /** Name of the button's own sprite, such as sort_container. A button never changes it, so it is looked up once. */
    private static String kind(AbstractWidget w) { return KINDS.computeIfAbsent(w, SortedCompat::readKind); }

    private static String readKind(AbstractWidget w) {
        try {
            var f = SortButtonWidget.class.getDeclaredField("icon");
            f.setAccessible(true);
            String s = String.valueOf(f.get(w));
            return s.substring(s.lastIndexOf('/') + 1);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return "";
        }
    }

    /** Backpack buttons on the left, inventory buttons on the right. Without an open backpack, storing and taking means nearby chests. */
    public static void arrange(List<AbstractWidget> buttons, boolean pack, int x, int y) {
        for (AbstractWidget w : buttons) {
            String k = kind(w);
            int dx = switch (k) {
                case "sort_container" -> pack ? 6 : -1;
                case "quick_dump" -> pack ? 24 : -1;
                case "quick_empty" -> pack ? 42 : -1;
                case "quick_stack" -> 118;
                case "quick_fill" -> 136;
                case "sort_inventory" -> 154;
                default -> k.contains("search") ? 100 : -1;
            };
            w.visible = dx >= 0;
            w.setWidth(16);
            w.setHeight(16);
            w.setPosition(x + Math.max(dx, 0), y);
            if (k.equals("quick_stack") || k.equals("quick_fill"))
                w.setTooltip(Tooltip.create(Component.translatable("sorted.button." + k.replace("_", "") + (pack ? "" : ".nearby"))));
        }
    }

    /** Sorted takes the whole menu for a chest, so its nearby actions have to be started by hand when no backpack is open. */
    public static boolean click(AbstractContainerScreen<?> screen, List<AbstractWidget> buttons, boolean pack, double mx, double my, int button) {
        if (pack || button > 1) return false;
        for (AbstractWidget w : buttons) {
            String k = kind(w);
            if (!w.visible || !k.equals("quick_stack") && !k.equals("quick_fill") || !w.isMouseOver(mx, my)) continue;
            int mode = button == 1 || AbstractContainerScreen.hasControlDown() ? 2 : AbstractContainerScreen.hasShiftDown() ? 1 : 0;
            w.playDownSound(Minecraft.getInstance().getSoundManager());
            nearby(screen, k.equals("quick_fill"), mode);
            return true;
        }
        return false;
    }

    /** Stores in the chests around, or takes from them. mode: 0 matching items, 1 more freely, 2 everything. */
    public static void nearby(AbstractContainerScreen<?> screen, boolean take, int mode) {
        fresh(() -> {
            if (take) SortedClient.startNearbyQuickFill(mode);
            else if (screen.getMenu().getCarried().isEmpty()) SortedClient.startNearbyQuickStack(mode);
            else SortedClient.startNearbyQuickStackHeld(screen, mode == 1);
        });
    }

    /**
     * Sorted leaves out a chest that held nothing suitable when it was last opened, even if that was days ago and another
     * player or a hopper has changed it since. While it picks the chests to open, those it has not seen for a moment count as
     * unknown, so it opens them and looks. Nothing is forgotten: the old contents are put back before any chest answers.
     */
    private static void fresh(Runnable start) {
        var mc = Minecraft.getInstance();
        var known = new java.util.IdentityHashMap<ContainerSnapshot, java.util.List<com.sorted.cache.ItemEntry>>();
        var cache = ContainerCacheManager.getActive();
        if (cache != null && mc.level != null && mc.player != null) {
            String here = CacheWorlds.key(mc.level);
            long before = System.currentTimeMillis() - SEEN_MS;
            for (ContainerSnapshot c : cache.allWorldContainers())
                if (c.items != null && c.lastSeen < before && c.dimension.equals(here) && c.pos().closerToCenterThan(mc.player.position(), 10)) known.put(c, c.items);
        }
        known.keySet().forEach(c -> c.items = null);
        try { start.run(); } finally { known.forEach((c, items) -> { if (c.items == null) c.items = items; }); }
    }

    public static String icon(AbstractWidget w) {
        return switch (kind(w)) {
            case "sort_container", "sort_inventory" -> "sort";
            case "quick_stack" -> "deposit";
            case "quick_empty" -> "deposit_all";
            case "quick_fill" -> "take";
            case "quick_dump" -> "take_all";
            default -> "search";
        };
    }
}
