package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Sorting ends tidy every time, also while items arrive, and a second sort changes nothing. */
final class Sorting {
    static final List<Item> KINDS = new java.util.ArrayList<>();

    /** Items of every mod, some of them with components, and split stacks. */
    static void mess(long seed, int from, int to) {
        srv(p -> {
            Random r = new Random(seed);
            for (int i = from; i < to; i++) {
                if (r.nextInt(5) == 0) { p.getInventory().setItem(i, ItemStack.EMPTY); continue; }
                ItemStack s = new ItemStack(r.nextInt(3) == 0 ? Items.COBBLESTONE : KINDS.get(r.nextInt(KINDS.size())));
                s.setCount(1 + r.nextInt(s.getMaxStackSize()));
                if (r.nextInt(6) == 0) s.set(DataComponents.CUSTOM_NAME, Component.literal("n" + r.nextInt(3)));
                if (s.isDamageableItem()) s.setDamageValue(r.nextInt(s.getMaxDamage()));
                p.getInventory().setItem(i, s);
            }
        });
        settle();
    }
    static List<String> look(String g) { return server(p -> smenu(p).slotsOf(g).stream().map(s -> s.getItem().getCount() + " " + s.getItem().getItem() + s.getItem().getComponentsPatch().toString().replaceAll("@[0-9a-f]+", "")).toList()); }
    /** Stacks that could be joined, or a gap before an item. */
    static String untidy(String g) {
        return server(p -> {
            boolean gap = false;
            var open = new java.util.ArrayList<ItemStack>();
            for (var s : smenu(p).slotsOf(g)) {
                ItemStack i = s.getItem();
                if (i.isEmpty()) { gap = true; continue; }
                if (gap) return "a gap before slot " + s.index;
                for (ItemStack o : open) if (ItemStack.isSameItemSameComponents(o, i)) return "two open stacks of " + i.getItem();
                if (i.getCount() < i.getMaxStackSize()) open.add(i);
            }
            return "";
        });
    }
    static boolean joined(String g) {
        return server(p -> {
            var open = new java.util.ArrayList<ItemStack>();
            for (var s : smenu(p).slotsOf(g)) {
                ItemStack i = s.getItem();
                if (i.isEmpty()) continue;
                for (ItemStack o : open) if (ItemStack.isSameItemSameComponents(o, i)) return false;
                if (i.getCount() < i.getMaxStackSize()) open.add(i);
            }
            return true;
        });
    }
    static void clicksOnly(boolean on) { run(() -> { try { var f = Class.forName("dev.convergence.nexus.compat.SortedCompat").getDeclaredField("clicksOnly"); f.setAccessible(true); f.setBoolean(null, on); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }

    /** Sorts while sticks arrive one by one, as from a farm or picked up while walking. @return how often it ended tidy */
    static int busy(int rounds, String how) {
        int good = 0;
        for (int i = 0; i < rounds; i++) {
            mess(900 + i, 9, 36);
            srv(p -> { // the hotbar is full, or the sticks would go there and not among what is sorted
                for (int k = 0; k < 9; k++) p.getInventory().setItem(k, new ItemStack(Items.WOODEN_SWORD));
                p.getInventory().setItem(9 + 5, new ItemStack(Items.STICK, 6));
                p.getInventory().setItem(9 + 17, new ItemStack(Items.STICK, 9));
                p.getInventory().setItem(9 + 26, ItemStack.EMPTY);
            });
            var stop = new boolean[1];
            Thread t = new Thread(() -> { while (!stop[0]) { try { srv(p -> p.getInventory().add(new ItemStack(Items.STICK))); Thread.sleep(40); } catch (Exception e) { return; } } });
            var before = server(p -> census(p));
            t.start();
            sorted("sort_inventory");
            stop[0] = true;
            try { t.join(3000); } catch (InterruptedException e) { throw new RuntimeException(e); }
            sleep(500);
            var after = server(p -> census(p));
            before.remove("minecraft:stick"); after.remove("minecraft:stick");
            if (!before.equals(after)) check(how + ": items changed in round " + i, false);
            if (i == 0) log(how + ": sticks at the end " + server(p -> p.getInventory().countItem(Items.STICK)));
            String bad = server(p -> !smenu(p).getCarried().isEmpty()) ? "something is on the cursor" : untidy(NexusMenu.G_MAIN);
            if (bad.isEmpty()) good++; else log(how + " round " + i + ": " + bad);
            srv(p -> smenu(p).setCarried(ItemStack.EMPTY));
        }
        return good;
    }

    static void main() {
        if (mc.player == null) create();
        close();
        var seen = new TreeMap<String, Integer>();
        var on = client(() -> mc.level.enabledFeatures());
        for (Item i : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(i);
            if (i != Items.AIR && i.isEnabled(on) && seen.merge(id.getNamespace(), 1, Integer::sum) <= 12 && !id.getPath().contains("creative")) KINDS.add(i);
        }
        log("kinds " + KINDS.size() + " of " + seen.size() + " mods");
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); });
        open();
        tab("equipment");
        int tidy = 0, same = 0, n = 25;
        for (int i = 0; i < n; i++) {
            mess(i, 9, 36);
            var before = server(p -> census(p));
            sorted("sort_inventory");
            String bad = untidy(NexusMenu.G_MAIN);
            var first = look(NexusMenu.G_MAIN);
            if (bad.isEmpty()) tidy++; else log("mess " + i + ": " + bad);
            if (!before.equals(server(p -> census(p)))) check("items changed in mess " + i, false);
            if (!desync().isEmpty()) check("desync in mess " + i + " " + desync(), false);
            sorted("sort_inventory");
            var second = look(NexusMenu.G_MAIN);
            if (first.equals(second)) same++; else for (int k = 0; k < first.size(); k++) if (!first.get(k).equals(second.get(k))) { log("mess " + i + " moved again: " + first.get(k) + " / " + second.get(k)); break; }
        }
        check("inventory tidy after one sort: " + tidy + " of " + n, tidy == n);
        check("a second sort changes nothing: " + same + " of " + n, same == n);
        shot("sort_01");
        int r = 8;
        clicksOnly(true);
        log("Sorted's own clicks, items arriving: tidy " + busy(r, "clicks") + " of " + r);
        clicksOnly(false);
        int good = busy(r, "server");
        check("in one step, items arriving: tidy " + good + " of " + r, good == r);
        close();
        storage();
        srv(p -> p.getInventory().clearContent());
    }

    /** Vanilla and modded storage as a page of Nexus. */
    static void storage() {
        for (String id : new String[]{"minecraft:chest", "minecraft:barrel", "minecraft:shulker_box", "farmersdelight:oak_cabinet"}) {
            var block = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElse(null);
            if (block == null || block == Blocks.AIR) { log("no " + id); continue; }
            boolean shown = server(p -> {
                var at = p.blockPosition().offset(2, 0, 2);
                p.level().removeBlock(at, false);
                p.level().setBlockAndUpdate(at, block.defaultBlockState());
                var h = p.level().getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, at, null);
                if (h == null) return false;
                Random r = new Random(5);
                for (int i = 0; i < h.getSlots(); i++) if (r.nextInt(3) > 0) h.insertItem(i, new ItemStack(KINDS.get(r.nextInt(KINDS.size())), 1), false);
                for (int i = 0; i < h.getSlots(); i++) h.insertItem(i, new ItemStack(Items.COBBLESTONE, 7), false);
                var hit = new net.minecraft.world.phys.BlockHitResult(at.getCenter(), net.minecraft.core.Direction.UP, at, false);
                p.level().getBlockState(at).useWithoutItem(p.level(), p, hit);
                return p.containerMenu != p.inventoryMenu;
            });
            if (!shown || !until(() -> nexus() != null && menu() != null && menu().group(NexusMenu.G_STORE) != null, 3000)) { log(id + " is not a Nexus page: " + client(() -> String.valueOf(mc.screen))); close(); continue; }
            settle();
            var before = server(p -> census(p));
            var was = look(NexusMenu.G_STORE);
            sorted("sort_container");
            // Sorted lays containers out in rows or columns of one category, with gaps between them on purpose
            String bad = untidy(NexusMenu.G_STORE);
            check(id + ": stacks joined, order changed " + bad, (bad.isEmpty() || bad.startsWith("a gap")) && joined(NexusMenu.G_STORE) && !look(NexusMenu.G_STORE).equals(was));
            var a = look(NexusMenu.G_STORE);
            sorted("sort_container");
            check(id + ": steady, nothing lost", a.equals(look(NexusMenu.G_STORE)) && before.equals(server(p -> census(p))));
            check(id + ": not learned as Nexus", client(() -> com.sorted.config.ConfigManager.get().storageBlocks == null || com.sorted.config.ConfigManager.get().storageBlocks.values().stream().noneMatch(b -> b != null && "nexus:nexus".equals(b.menu))));
            close();
            srv(p -> p.level().removeBlock(p.blockPosition().offset(2, 0, 2), false));
        }
    }
}
