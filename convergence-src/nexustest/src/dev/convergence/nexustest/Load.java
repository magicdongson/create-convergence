package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.terminal.TerminalMenu;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * What our own menus cost with a large storage: six vaults of 81 blocks and up to 4000 kinds of items at one Crafting Terminal (B11 to B15 of QA.md).
 * Runs with older jars of nexus, brassterminal and supergear too: everything that is not public is found by name. load.py runs both and compares.
 * Lines "TIME name value": milliseconds, or what the name says.
 */
final class Load {
    private static final int KINDS = 4000;
    private static BlockPos home, term;
    private static final List<BlockPos> VAULTS = new ArrayList<>();
    private static volatile List<Long> frames;
    private static long lastFrame;

    static void main() throws Exception {
        create();
        run(() -> mc.options.framerateLimit().set(260));   // the runner asks for 30, which would hide every difference
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, e -> { long now = System.nanoTime(); var l = frames; if (l != null && lastFrame > 0) l.add(now - lastFrame); lastFrame = now; });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Post.class, e -> { Search s = search; if (s != null) s.tick(); });
        plain();
        List<Item> kinds = BuiltInRegistries.ITEM.stream().filter(i -> i != Items.AIR && i.getDefaultMaxStackSize() == 64).limit(KINDS).toList();
        build(kinds);
        Terminals.use(term);
        check("the Crafting Terminal opens in Nexus", nexus() != null && client(() -> TerminalMenu.shownHere != null));
        if (nexus() == null) return;
        check("the client knows all " + kinds.size() + " kinds", until(() -> TerminalMenu.shownHere.entries.size() >= kinds.size(), 15000));
        check("EMI is ready", until(dev.emi.emi.runtime.EmiReloadManager::isLoaded, 180000));
        sleep(10000);
        shot("load");
        network();
        emi();
        book();
        close();
    }

    private static void time(String name, double v) { log("TIME " + name + " " + String.format(Locale.ROOT, "%.4f", v)); }
    /** The median of these times, and the slowest of them, in ms. */
    private static void time(String name, List<Long> l) { var s = l.stream().sorted().toList(); if (s.isEmpty()) { check(name + " was measured", false); return; } time(name, s.get(s.size() / 2) / 1e6); time(name + "_worst", s.get(s.size() - 1) / 1e6); }

    private static Method method(Class<?> c, String name, Class<?>... of) throws Exception { Method m = c.getDeclaredMethod(name, of); m.setAccessible(true); return m; }

    interface Work { Object run() throws Exception; }
    /** Runs it a while unmeasured, so that the compiler is done with it. */
    private static List<Long> times(int warm, int n, Work w) {
        List<Long> l = new ArrayList<>();
        try { for (int i = 0; i < warm + n; i++) { long t = System.nanoTime(); w.run(); if (i >= warm) l.add(System.nanoTime() - t); } }
        catch (Exception e) { throw new RuntimeException(e); }
        return l;
    }

    /** B15, B13: an ordinary Nexus inventory with two backpacks. */
    private static void plain() throws Exception {
        srv(p -> { p.setInvulnerable(true); com.mrcrayfish.backpacked.BackpackHelper.setBackpackStack(p, item("backpacked:backpack", 1), 0); });
        sleep(500);
        check("Nexus opens", open());
        Method describe = method(NexusMenu.class, "describe", ServerPlayer.class);
        time("describe_ms", server(p -> times(2000, 2000, () -> describe.invoke(null, p))));
        var first = server(p -> { try { return describe.invoke(null, p).toString(); } catch (Exception e) { return "" + e; } });
        int before = server(p -> smenu(p).revision);
        srv(p -> com.mrcrayfish.backpacked.BackpackHelper.setBackpackStack(p, ItemStack.EMPTY, 0));
        sleep(500);
        check("B15: a backpack that is taken off is noticed", server(p -> smenu(p).revision) > before && !first.equals(server(p -> { try { return describe.invoke(null, p).toString(); } catch (Exception e) { return "" + e; } })));
        Method buffs = method(Class.forName("dev.convergence.nexus.compat.SupergearCompat"), "buffs");
        time("effects_ms", client(() -> times(2000, 2000, () -> buffs.invoke(null))));
        client(() -> { try {
            @SuppressWarnings("unchecked") var l = (List<dev.convergence.nexus.compat.SupergearCompat.Buff>) buffs.invoke(null);
            var b = l.get(0);
            dev.convergence.nexus.compat.SupergearCompat.toggle(b);
            var now = dev.convergence.nexus.compat.SupergearCompat.buffs();
            check("B13: a switched effect shows at once", now.size() == l.size() && now.get(0).effect().equals(b.effect()) && now.get(0).on() != b.on());
            dev.convergence.nexus.compat.SupergearCompat.toggle(b);
        } catch (Exception e) { throw new RuntimeException(e); } return 0; });
        close();
    }

    private static void build(List<Item> kinds) {
        srv(p -> {
            home = p.blockPosition(); term = home.offset(0, 0, 3);
            for (BlockPos b : BlockPos.betweenClosed(home.offset(-1, 0, 1), home.offset(30, 5, 9))) p.level().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            Terminals.block(p, term, "brassterminal:crafting_terminal");
            for (int x = 1; x <= 29; x++) Terminals.block(p, home.offset(x, 0, 3), "brassterminal:storage_link");
            for (int v = 0; v < 6; v++) {
                BlockPos at = home.offset(1 + v % 3 * 10, 0, v < 3 ? 4 : 0);   // on both sides of the row of links, one block apart from each other
                VAULTS.add(at);
                for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) for (int c = 0; c < 9; c++) Terminals.block(p, at.offset(c, a, b), "create:item_vault");
            }
        });
        sleep(4000);   // vaults join a little later
        int[] slots = server(p -> {
            int n = 0, all = 0;
            for (BlockPos v : VAULTS) {
                var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, v, null);
                all += h.getSlots();
                for (int i = 0; i < h.getSlots() * 9 / 10; i++) { h.insertItem(i, new ItemStack(kinds.get(n % kinds.size()), 1 + n % 60), false); n++; }
            }
            return new int[]{n, all};
        });
        check("six vaults of 1620 slots stand, " + slots[0] + " of " + slots[1] + " slots filled", slots[1] == 6 * 1620);
    }

    private static TerminalMenu held(ServerPlayer p) {
        try { var f = Class.forName("dev.convergence.nexus.module.TerminalModule").getDeclaredField("HELD"); f.setAccessible(true); return (TerminalMenu) ((java.util.Map<?, ?>) f.get(null)).get(p.getUUID()); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    /** B14: what an open terminal costs the server, although nothing changes. */
    private static void network() throws Exception {
        Class<?> net = Class.forName("dev.convergence.terminal.StorageNetwork");
        Method scan = method(net, "scan", ServerLevel.class, BlockPos.class), read = method(net, "read");
        time("scan_ms", server(p -> times(100, 100, () -> scan.invoke(null, p.serverLevel(), term))));
        time("read_ms", server(p -> { try { Object n = scan.invoke(null, p.serverLevel(), term); return times(100, 100, () -> read.invoke(n)); } catch (Exception e) { throw new RuntimeException(e); } }));
        int every = dev.convergence.terminal.BrassTerminal.Config.REFRESH_TICKS.get();
        time("refresh_ms", server(p -> { TerminalMenu m = held(p); return times(50, 100, () -> { for (int i = 0; i < every; i++) m.broadcastChanges(); return 0; }); }));
        time("refresh_every_ticks", every);
    }

    /** One item more or less in storage. */
    private static void change(int i) { srv(p -> change(p, i)); }
    private static void change(ServerPlayer p, int i) {
        var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, VAULTS.get(0), null);
        if (i % 2 == 0) h.extractItem(5, 1, false); else h.insertItem(5, h.getStackInSlot(5).copyWithCount(1), false);
    }

    /** B11: what EMI does with the whole storage as its inventory, by itself and as frames the player sees. */
    private static void emi() throws Exception {
        Method inventory = method(Class.forName("dev.convergence.nexus.compat.EmiCompat$Terminal"), "inventory", NexusMenu.class);
        time("emi_inventory_ms", client(() -> times(20, 50, () -> inventory.invoke(null, menu()))));
        var inv = client(() -> { try { return (EmiPlayerInventory) inventory.invoke(null, menu()); } catch (Exception e) { throw new RuntimeException(e); } });
        time("emi_compare_ms", client(() -> { try { var other = (EmiPlayerInventory) inventory.invoke(null, menu()); return times(20, 50, () -> inv.isEqual(other)); } catch (Exception e) { throw new RuntimeException(e); } }));
        int[] n = {0};
        time("emi_craftables_ms", client(() -> times(3, 10, () -> n[0] = inv.getCraftables().size())));
        log("EMI finds " + n[0] + " recipes that can be made");
        // three rounds in turn: one round alone differs by a few ms from start to start
        List<List<Double>> got = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        for (int round = 0; round < 6; round++) {
            boolean busy = round % 2 == 1;
            List<Long> l = Collections.synchronizedList(new ArrayList<>());
            sleep(2000);
            frames = l;
            for (int i = 0; i < 20; i++) { if (busy) change(i); sleep(1000); }
            frames = null;
            List<Long> s; synchronized (l) { s = l.stream().sorted().toList(); }
            got.get(busy ? 2 : 0).add(s.get(s.size() / 2) / 1e6);
            got.get(busy ? 3 : 1).add(s.get(Math.max(0, s.size() - 20)) / 1e6);   // with one change a second, each change is one of the twenty longest frames
        }
        String[] names = {"frame_calm_ms", "frame_calm_long20_ms", "frame_changing_ms", "frame_changing_long20_ms"};
        for (int i = 0; i < 4; i++) { var v = got.get(i).stream().sorted().toList(); time(names[i], v.get(1)); log(names[i] + " in three rounds: " + got.get(i)); }
    }

    /** B12: how many ticks one search for what can be made takes, and the longest time without a finished one while the storage changes twice a second. */
    private static void book() throws Exception {
        var bf = dev.convergence.nexus.client.NexusScreen.class.getDeclaredField("book"); bf.setAccessible(true);
        Object book = client(() -> { try { return bf.get(nexus()); } catch (Exception e) { throw new RuntimeException(e); } });
        var at = book.getClass().getDeclaredField("at"); at.setAccessible(true);
        Method tick = method(book.getClass(), "tick");
        boolean self = Terminals.panes().contains("CRAFT");
        log("the recipe pane is " + (self ? "open" : "closed, the test makes it search"));
        Work step = () -> { if (!self) tick.invoke(book); return at.getInt(book); };
        Search calm = new Search(step, 1200, 0);
        client(() -> { try { tick.invoke(book); at.setInt(book, 0); } catch (Exception e) { throw new RuntimeException(e); } search = calm; return 0; });
        calm.await();
        time("search_calm_ticks", calm.longest);
        check("the search ends when nothing changes", calm.finished > 0);
        Search busy = new Search(step, 600, 10);
        run(() -> search = busy);
        busy.await();
        time("search_changing_ticks", busy.longest);
        log("with a change every 10 ticks for 30 seconds: " + busy.finished + " ticks with a finished search, " + busy.changes + " changes, at most " + busy.longest + " ticks without a finished one");
    }

    private static volatile Search search;
    /** Looks at the search after every client tick, on the client thread, because a finished one may start again in the next tick. */
    private static final class Search {
        final Work step; final int most, change;
        volatile int ticks, longest, finished, changes;
        volatile Throwable broken;
        private int open;
        Search(Work step, int most, int change) { this.step = step; this.most = most; this.change = change; }

        void tick() {
            try {
                if (change > 0 && ticks % change == 0) { int i = changes++; mc.getSingleplayerServer().execute(() -> Load.change(mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID()), i)); }
                ticks++;
                boolean done = (int) step.run() < 0;
                longest = Math.max(longest, ++open);
                if (done) { open = 0; finished++; }
                if (ticks >= most || done && change == 0) search = null;
            } catch (Exception e) { broken = e; search = null; }
        }
        /** Three times as long as it should take, then the test goes on without it. */
        void await() {
            long end = System.currentTimeMillis() + most * 150L;
            while (search == this && System.currentTimeMillis() < end) sleep(50);
            if (search == this) { search = null; check("the client went on ticking, " + ticks + " of " + most + " ticks", false); }
            if (broken != null) throw new RuntimeException(broken);
        }
    }
}
