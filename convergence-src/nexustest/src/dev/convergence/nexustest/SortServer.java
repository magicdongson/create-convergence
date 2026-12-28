package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Sorting on a real server while a command block hands out sticks, as a farm does. First with Sorted's own clicks, then in one step. */
final class SortServer {
    static final String[] IDS = {"cobblestone", "dirt", "oak_log", "iron_ingot", "apple", "torch", "sand", "gravel", "coal", "bread", "arrow", "bone"};

    static void mess(int seed) {
        var r = new java.util.Random(seed);
        List<String> c = new ArrayList<>(List.of("clear Guest"));
        for (int i = 0; i < 9; i++) c.add("item replace entity Guest hotbar." + i + " with wooden_sword"); // full, or the sticks would go there
        for (int i = 0; i < 24; i++) c.add(i % 11 == 5 ? "item replace entity Guest inventory." + i + " with stick " + (3 + r.nextInt(9)) :"item replace entity Guest inventory." + i + " with " + IDS[r.nextInt(IDS.length)] + " " + (1 + r.nextInt(40)));
        console(c.toArray(String[]::new));
        sleep(500);
    }
    static TreeMap<String, Integer> items() {
        return client(() -> { var m = new TreeMap<String, Integer>(); for (int i = 0; i < 36; i++) { ItemStack s = mc.player.getInventory().getItem(i); if (!s.isEmpty() && !s.is(Items.STICK)) m.merge(s.getItem().toString(), s.getCount(), Integer::sum); }
            ItemStack k = mc.player.containerMenu.getCarried(); if (!k.isEmpty()) m.merge(k.getItem().toString(), k.getCount(), Integer::sum); return m; });
    }
    static String untidy() {
        return client(() -> {
            if (!mc.player.containerMenu.getCarried().isEmpty()) return "on the cursor: " + mc.player.containerMenu.getCarried();
            boolean gap = false;
            var open = new java.util.HashSet<net.minecraft.world.item.Item>();
            String last = "";
            var closed = new java.util.HashSet<net.minecraft.world.item.Item>();
            net.minecraft.world.item.Item run = null;
            for (var s : menu().slotsOf(NexusMenu.G_MAIN)) {
                ItemStack i = s.getItem();
                if (i.isEmpty()) { gap = true; continue; }
                if (i.is(Items.STICK)) continue; // they arrive all the time
                if (gap) return "a gap before slot " + s.index;
                if (i.getItem() != run) { if (run != null) closed.add(run); run = i.getItem(); if (closed.contains(run)) return i.getItem() + " in two places"; }
                if (!open.add(i.getItem()) && i.getCount() < i.getMaxStackSize() && !last.equals("full")) return "two open stacks of " + i.getItem();
                last = i.getCount() == i.getMaxStackSize() ? "full" : "open";
            }
            return "";
        });
    }
    static int busy(int rounds, String how) {
        int good = 0;
        for (int i = 0; i < rounds; i++) {
            if (nexus() == null) open();
            tab("equipment");
            mess(40 + i);
            var before = items();
            console("setblock 0 -60 6 repeating_command_block{auto:1b,Command:\"give Guest stick\"}");
            sorted("sort_inventory");
            console("setblock 0 -60 6 air");
            sleep(800);
            String bad = untidy();
            if (i == 0) log(how + ": sticks at the end " + client(() -> mc.player.getInventory().countItem(Items.STICK)));
            if (!before.equals(items())) bad += " ITEMS CHANGED " + before + " / " + items();
            if (bad.isEmpty()) good++; else log(how + " round " + i + ": " + bad);
            if (i == 0) shot("sort_server_" + how);
            run(() -> { if (mc.screen != null) mc.screen.onClose(); });
            sleep(300);
        }
        return good;
    }

    static void main() {
        hear("hosting");
        far(75); // 150 ms there and back
        connect("joined the server");
        console("gamerule sendCommandFeedback false", "gamerule commandBlockOutput false", "tp Guest 0.5 -60 0.5 0 20", "kill @e[type=item]");
        int n = 6;
        Sorting.clicksOnly(true);
        log("Sorted's own clicks: tidy " + busy(n, "clicks") + " of " + n);
        Sorting.clicksOnly(false);
        int good = busy(n, "server");
        check("in one step: tidy " + good + " of " + n + ", nothing lost", good == n);
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        disconnect();
        say("left");
    }
}
