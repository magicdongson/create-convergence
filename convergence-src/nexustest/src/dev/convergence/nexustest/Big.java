package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.terminal.TerminalMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/** A vault of 81 blocks, nearly full, behind a Storage Terminal: how long storing takes, that nothing is lost when it is full, and what the capacity bar says.
 *  Also runs with an older brassterminal.jar, for comparing times. Needs brassterminal and create; with create_connected a silo as well. */
final class Big {
    static BlockPos home, vault;

    static IItemHandler box(ServerPlayer p) { return p.level().getCapability(Capabilities.ItemHandler.BLOCK, vault, null); }
    static long count(ServerPlayer p) {
        long n = 0;
        var h = box(p);
        for (int i = 0; i < h.getSlots(); i++) n += h.getStackInSlot(i).getCount();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) n += p.getInventory().getItem(i).getCount();
        return n + p.containerMenu.getCarried().getCount();
    }
    static void bulk(ServerPlayer p, int kind) {
        try { var m = TerminalMenu.class.getDeclaredMethod("bulk", int.class, long.class); m.setAccessible(true); m.invoke(p.containerMenu, kind, -1L); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    static Object stats() { return client(() -> { try { return TerminalMenu.class.getField("stats").get(mc.player.containerMenu); } catch (ReflectiveOperationException e) { return null; } }); }

    static void pack(ServerPlayer p, List<Item> kinds, int from) { for (int i = 9; i < 36; i++) { Item it = kinds.get((from + i * 7) % kinds.size()); p.getInventory().setItem(i, new ItemStack(it, it.getDefaultMaxStackSize())); } }

    static void main() {
        create();
        close();
        run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.TERMINALS, false)); // the terminal's own screen
        for (String block : List.of("create:item_vault", "create_connected:item_silo")) {
            if (!BuiltInRegistries.BLOCK.containsKey(net.minecraft.resources.ResourceLocation.parse(block))) { log("no " + block); continue; }
            one(block);
        }
    }

    static void one(String block) {
        String name = block.substring(block.indexOf('_', 6) + 1);
        close();
        srv(p -> {
            p.setInvulnerable(true);
            home = p.blockPosition();
            vault = home.offset(3, 0, 3);
            for (BlockPos b : BlockPos.betweenClosed(home.offset(1, 0, 1), home.offset(15, 12, 15))) p.level().removeBlock(b, false);
            boolean silo = block.contains("silo");
            for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) for (int c = 0; c < 9; c++) Terminals.block(p, silo ? vault.offset(a, c, b) : vault.offset(c, a, b), block);
        });
        sleep(2500);
        List<Item> kinds = BuiltInRegistries.ITEM.stream().filter(i -> i != Items.AIR && i.getDefaultMaxStackSize() == 64).limit(600).toList();
        BlockPos term = home.offset(3, 0, 2);
        srv(p -> {
            var h = box(p);
            log(name + ": " + h.getSlots() + " slots as one inventory");
            for (int i = 0; i < h.getSlots() - 400; i++) h.insertItem(i, new ItemStack(kinds.get(i % kinds.size()), i % 3 == 0 ? 40 : 64), false);
            // chests on it, each reads how full it is: what a farm with comparators does
            Terminals.block(p, term, "brassterminal:storage_terminal");
            for (int i = 0; i < 5; i++) Terminals.block(p, vault.offset(-1, 0, i), "minecraft:comparator");
        });
        sleep(500);
        Terminals.use(term);
        check(name + ": the terminal opens", client(() -> mc.player.containerMenu instanceof TerminalMenu));
        if (!client(() -> mc.player.containerMenu instanceof TerminalMenu)) return;
        until(() -> !((TerminalMenu) mc.player.containerMenu).entries.isEmpty(), 5000);
        List<Long> all = new ArrayList<>(), shift = new ArrayList<>(), tell = new ArrayList<>(), clicks = new ArrayList<>();
        for (int round = 0; round < 10; round++) {
            int r = round;
            srv(p -> pack(p, kinds, r * 31));
            long before = server(Big::count);
            srv(p -> {
                long t = System.nanoTime();
                bulk(p, 0);
                all.add(System.nanoTime() - t);
                t = System.nanoTime();
                p.containerMenu.broadcastChanges();
                tell.add(System.nanoTime() - t);
            });
            long after = server(Big::count);
            if (after != before) check(name + ": nothing lost, " + before + " -> " + after, false);
            srv(p -> { // and out again, so that every round finds the same vault
                var h = box(p);
                for (int i = h.getSlots() - 400; i < h.getSlots(); i++) h.extractItem(i, 64, false);
                p.getInventory().clearContent();
                pack(p, kinds, 100 + r);
            });
            srv(p -> { for (int i = 0; i < 9; i++) {
                int at = p.containerMenu.slots.stream().filter(s -> s.container == p.getInventory() && s.getContainerSlot() == 9 + r % 9).findFirst().orElseThrow().index;
                long t = System.nanoTime();
                p.containerMenu.quickMoveStack(p, at);
                p.containerMenu.broadcastChanges();
                shift.add(System.nanoTime() - t);
                p.getInventory().setItem(9 + r % 9, new ItemStack(kinds.get(i * 11 + r)));
            } p.getInventory().clearContent(); });
            sleep(300);
        }
        java.util.function.Function<List<Long>, String> ms = l -> { var s = l.stream().sorted().toList(); return String.format("%.2f ms (worst %.2f)", s.get(s.size() / 2) / 1e6, s.get(s.size() - 1) / 1e6); };
        log("TIME " + name + " store 27 stacks: " + ms.apply(all) + "; telling the player: " + ms.apply(tell) + "; one shift-click with telling: " + ms.apply(shift));

        if (stats() != null) screen(name);

        // full, partly full
        srv(p -> { var h = box(p); for (int i = 0; i < h.getSlots(); i++) { h.extractItem(i, 64, false); h.insertItem(i, new ItemStack(Items.DIRT, i == 5 ? 60 : i == 700 ? 50 : 64), false); } p.getInventory().clearContent(); p.getInventory().setItem(9, new ItemStack(Items.DIRT, 64)); p.getInventory().setItem(10, new ItemStack(Items.STONE, 64)); });
        long before = server(Big::count);
        srv(p -> bulk(p, 0));
        check(name + " with room for 18 dirt takes 18 and leaves the rest", server(p -> p.getInventory().getItem(9).getCount() == 46 && p.getInventory().getItem(10).getCount() == 64 && count(p) == before));
        sleep(1500);
        Object full = stats();
        log("stats full: " + full);
        if (full != null) {
            long slots = server(p -> (long) box(p).getSlots());
            check(name + ": full is " + slots * 64 + " of " + slots * 64, full.toString().contains("stored=" + slots * 64 + ",") && full.toString().contains("most=" + slots * 64 + ","));
            shot("16_full_" + name);
            srv(p -> { var h = box(p); for (int i = 0; i < 300; i++) h.extractItem(i, 64, false); });
            check(name + ": taking things out behind its back shows", until(() -> { try { return TerminalMenu.class.getField("stats").get(mc.player.containerMenu).toString().contains("used=" + (slots - 300)); } catch (ReflectiveOperationException e) { return false; } }, 5000));
            srv(p -> { var h = box(p); for (int i = 0; i < 300; i++) h.insertItem(i, new ItemStack(i < 100 ? Items.DIAMOND_SWORD : kinds.get(i)), false); });
            sleep(1500);
            log("stats mixed: " + stats());
            srv(p -> { var h = box(p); for (int i = 0; i < 100; i++) h.extractItem(i, 64, false); });
            check(name + ": 100 empty slots count as a stack each", until(() -> { try { return TerminalMenu.class.getField("stats").get(mc.player.containerMenu).toString().contains("most=" + slots * 64); } catch (ReflectiveOperationException e) { return false; } }, 5000));
            // the client's list, built from changes only, is the same as the vault
            var real = server(p -> { var m = new java.util.TreeMap<String, Long>(); var h = box(p); for (int i = 0; i < h.getSlots(); i++) { var s = h.getStackInSlot(i); if (!s.isEmpty()) m.merge(s.getItem().toString(), (long) s.getCount(), Long::sum); } return m; });
            var shown = client(() -> { var m = new java.util.TreeMap<String, Long>(); for (var e : ((TerminalMenu) mc.player.containerMenu).entries) m.merge(e.stack().getItem().toString(), (long) e.count(), Long::sum); return m; });
            check(name + ": the client's list is the vault's, " + shown.size() + " kinds", real.equals(shown));
            double[] at = client(() -> { var s = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.screen; return new double[]{s.getGuiLeft() + 40, s.getGuiTop() + 16}; });
            hover(at[0], at[1]);
            settle();
            shot("16_mixed_" + name);
        }
        close();
    }

    /** What the player's own computer does after something was stored, and how much is sent: everything, as before, or what changed. */
    static void screen(String name) {
        try {
            var known = dev.convergence.terminal.client.TerminalView.class.getDeclaredField("known"); known.setAccessible(true);
            var entry = Class.forName("dev.convergence.terminal.StorageNetwork$Entry").getDeclaredConstructors()[0]; entry.setAccessible(true);
            var menu = client(() -> (TerminalMenu) mc.player.containerMenu);
            var real = menu.entries;
            List<Object> many = new ArrayList<>();
            for (Item i : BuiltInRegistries.ITEM) if (i != Items.AIR && many.size() < 1500) many.add(entry.newInstance(new ItemStack(i), many.size() + 1L));
            for (String q : List.of("", "stone", "$wood")) {
                List<Long> before = new ArrayList<>(), after = new ArrayList<>();
                run(() -> { try {
                    TerminalMenu.class.getField("entries").set(menu, many);
                    dev.convergence.terminal.client.TerminalView.query(q);
                    var v = new dev.convergence.terminal.client.TerminalView(menu);
                    dev.convergence.terminal.client.TerminalView.query(q);
                    v.tick();
                    for (int i = 0; i < 40; i++) {
                        if (i % 2 == 0) ((java.util.Map<?, ?>) known.get(v)).clear();
                        menu.revision++;
                        long t = System.nanoTime();
                        v.tick();
                        (i % 2 == 0 ? before : after).add(System.nanoTime() - t);
                    }
                } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
                log("TIME " + name + " list of 1500 kinds, search '" + q + "': " + before.stream().sorted().toList().get(10) / 1e6 + " ms before, " + after.stream().sorted().toList().get(10) / 1e6 + " ms now");
            }
            run(() -> { try { TerminalMenu.class.getField("entries").set(menu, real); dev.convergence.terminal.client.TerminalView.query(""); menu.revision++; } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
            var codec = dev.convergence.terminal.Payloads.class; // sizes, with the codecs the game uses
            for (String type : List.of("Sync", "Delta")) {
                var c = Class.forName(codec.getName() + "$" + type);
                var f = c.getDeclaredField("CODEC"); f.setAccessible(true);
                var buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), mc.level.registryAccess());
                var make = c.getDeclaredConstructors()[0]; make.setAccessible(true);
                Object p = type.equals("Sync") ? make.newInstance(1, many) : make.newInstance(1, 1, 2, many.subList(0, 27), stats());
                @SuppressWarnings("unchecked") var enc = (net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, Object>) f.get(null);
                enc.encode(buf, p);
                log("TIME " + type + ": " + buf.readableBytes() + " bytes after storing 27 of 1500 kinds");
            }
        } catch (ReflectiveOperationException e) { check("client times: " + e, false); }
    }
}
