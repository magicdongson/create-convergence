package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.Tools;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

/** Every accessory of the pack in every slot that takes it: Nexus shows it, its attributes are the same in each place and gone when it is taken off. */
final class SlotMatrix {
    private static final int WAIT = 130;

    static TreeMap<String, Double> attributes(ServerPlayer p) {
        var m = new TreeMap<String, Double>();
        BuiltInRegistries.ATTRIBUTE.holders().forEach(h -> { AttributeInstance a = p.getAttribute(h); if (a != null) m.put(h.key().location().toString(), Math.round(a.getValue() * 1e4) / 1e4); });
        return m;
    }
    static Map<String, Double> change(Map<String, Double> from, Map<String, Double> to) {
        var m = new TreeMap<String, Double>();
        to.forEach((k, v) -> { double d = Math.round((v - from.getOrDefault(k, 0.0)) * 1e4) / 1e4; if (d != 0) m.put(k, d); });
        return m;
    }
    static void put(ServerPlayer p, String type, int i, ItemStack s) { CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler(type).orElseThrow().getStacks().setStackInSlot(i, s); }
    static int size(ServerPlayer p, String type) { return CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler(type).map(h -> h.getStacks().getSlots()).orElse(0); }
    static boolean allowed(ServerPlayer p, String type, int i, ItemStack s) {
        var c = new SlotContext(type, p, i, false, true);
        return CuriosApi.isStackValid(c, s) && CuriosApi.getCurio(s).map(x -> x.canEquip(c)).orElse(true);
    }
    /** The slot of the open menu that shows this place, on both sides. */
    static boolean seen(ItemStack s) {
        return client(() -> { for (String g : List.of(NexusMenu.G_CURIOS, NexusMenu.G_TOOLS, NexusMenu.G_BELT, NexusMenu.G_BOOKS, NexusMenu.G_TABLE)) for (var x : menu().slotsOf(g)) if (x.getItem().is(s.getItem())) return true; return false; });
    }

    static void main() {
        create();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); });
        Map<String, Integer> sizes = server(p -> { var m = new TreeMap<String, Integer>(); CuriosApi.getCuriosInventory(p).orElseThrow().getCurios().forEach((k, h) -> m.put(k, h.getStacks().getSlots())); return m; });
        log("slots " + sizes);
        List<Item> none = new ArrayList<>(), all = new ArrayList<>();
        srv(p -> { for (Item it : BuiltInRegistries.ITEM) {
            var types = CuriosApi.getItemStackSlots(new ItemStack(it), p).keySet();
            boolean tagged = it.builtInRegistryHolder().tags().anyMatch(t -> t.location().getNamespace().equals("curios"));
            boolean fits = sizes.entrySet().stream().anyMatch(e -> e.getValue() > 0 && types.contains(e.getKey()));
            if (fits) all.add(it); else if (tagged) none.add(it);
        } });
        log("accessories " + all.size() + "; tagged for a slot nobody has: " + none.stream().map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).toList());
        check("Nexus opens", open()); tab("accessories");
        for (var e : sizes.entrySet()) if (!e.getKey().equals("nexus_book_irons") || ModList("patchouli")) check("Nexus has every slot of " + e.getKey(), e.getValue() == 0 || server(p -> {
            int n = 0; for (var s : smenu(p).slots) if (s instanceof top.theillusivec4.curios.common.inventory.CurioSlot c && c.getIdentifier().equals(e.getKey()) && !c.isCosmetic()) n++; return n; }) == (int) e.getValue());
        sleep(500);
        var base = server(SlotMatrix::attributes);
        int places = 0, unseen = 0, uneven = 0, kept = 0, refused = 0;
        Map<String, Map<String, Double>> effects = new LinkedHashMap<>();
        for (Item it : all) {
            String id = BuiltInRegistries.ITEM.getKey(it).toString();
            Map<String, Map<String, Double>> by = new LinkedHashMap<>();
            for (var e : sizes.entrySet()) for (int i = 0; i < e.getValue(); i++) {
                int at = i; String type = e.getKey();
                ItemStack s = new ItemStack(it);
                boolean ok = server(p -> CuriosApi.getItemStackSlots(s, p).containsKey(type) && allowed(p, type, at, s));
                if (!ok) { if (server(p -> CuriosApi.getItemStackSlots(s, p).containsKey(type))) { refused++; log("  refused by the item: " + id + " in " + type + " " + at); } continue; }
                places++;
                srv(p -> put(p, type, at, s.copy())); sleep(WAIT);
                by.put(type + " " + at, change(base, server(SlotMatrix::attributes)));
                var more = server(p -> { var m = new TreeMap<String, Integer>(); sizes.forEach((k, v) -> { if (size(p, k) != v) m.put(k, size(p, k) - v); }); return m; });
                if (!more.isEmpty()) log("  brings slots: " + id + " in " + type + " " + at + ": " + more);
                if (!seen(s)) { unseen++; log("  not seen: " + id + " in " + type + " " + at); }
                if (id.equals("legendarysurvivaloverhaul:thermometer")) check("the thermometer works in " + type, client(() -> Tools.has(mc.player, Tools.Tool.THERMOMETER)));
                srv(p -> put(p, type, at, ItemStack.EMPTY)); sleep(WAIT / 2);
                var left = change(base, server(SlotMatrix::attributes));
                if (!left.isEmpty()) { sleep(1500); left = change(base, server(SlotMatrix::attributes)); }
                if (!left.isEmpty()) { kept++; log("  stays after taking off " + id + " from " + type + " " + at + ": " + left); base = server(SlotMatrix::attributes); }
            }
            var kinds = new java.util.HashSet<>(by.values());
            if (kinds.size() > 1) { uneven++; log("  differs by slot: " + id + " " + by); }
            if (!by.isEmpty() && !by.values().iterator().next().isEmpty()) effects.put(id, by.values().iterator().next());
        }
        log("places tried " + places + ", refused " + refused + ", with attributes " + effects.size());
        check("every accessory is seen in every slot", unseen == 0);
        check("attributes do not depend on the slot", uneven == 0);
        check("nothing stays after taking off", kept == 0);

        belts();

        // the same accessory twice: what one gives, or exactly double, never something else; and moving by hand
        Map<String, Double> b0 = base;
        for (String id : effects.keySet()) {
            ItemStack s = item(id, 1);
            if (!server(p -> size(p, "ring") > 1 && CuriosApi.getItemStackSlots(s, p).containsKey("ring") && allowed(p, "ring", 0, s))) continue;
            srv(p -> put(p, "ring", 0, s.copy())); sleep(WAIT);
            boolean second = server(p -> allowed(p, "ring", 1, s));
            if (second) srv(p -> put(p, "ring", 1, s.copy()));
            sleep(WAIT);
            var two = change(b0, server(SlotMatrix::attributes));
            log("  two of " + id + (second ? "" : " (second refused)") + ": one " + effects.get(id) + ", two " + two);
            srv(p -> { for (int i = 0; i < size(p, "ring"); i++) put(p, "ring", i, ItemStack.EMPTY); }); sleep(WAIT);
        }
        String ring = effects.keySet().stream().filter(x -> server(p -> CuriosApi.getItemStackSlots(item(x, 1), p).containsKey("ring"))).findFirst().orElse(null);
        if (ring != null) {
            int r = client(() -> { for (var s : menu().slotsOf(NexusMenu.G_CURIOS)) if (s instanceof top.theillusivec4.curios.common.inventory.CurioSlot c && c.getIdentifier().equals("ring")) return s.index; return -1; });
            srv(p -> { p.getInventory().clearContent(); p.getInventory().setItem(9, item(ring, 1)); }); sleep(300);
            clickSlot(NexusMenu.MAIN, 0); clickSlot(r, 0); sleep(300);
            check("put on by hand: " + ring, change(b0, server(SlotMatrix::attributes)).equals(effects.get(ring)));
            clickSlot(r, 0); clickSlot(r + 1, 0); sleep(300);
            check("moved to the next slot", change(b0, server(SlotMatrix::attributes)).equals(effects.get(ring)));
            run(() -> raw(r + 1, 0, ClickType.SWAP)); sleep(400);
            check("swapped away with a hotbar key", change(b0, server(SlotMatrix::attributes)).isEmpty() && server(p -> p.getInventory().getItem(0).is(item(ring, 1).getItem())));
            run(() -> raw(r + 1, 0, ClickType.SWAP)); sleep(400);
            quick(r + 1);
            check("shift-clicked off", change(b0, server(SlotMatrix::attributes)).isEmpty());
            check("in sync: " + desync(), desync().isEmpty());
        }
        shot("slots_end");
    }
    /** Cataclysm's belts bring two talisman slots. What is in them must work, and nothing may be lost or break when the belt comes off with Nexus open. */
    private static void belts() {
        if (!ModList("cataclysm")) return;
        List<Item> fit = new ArrayList<>();
        for (String belt : List.of("cataclysm:belt_of_beginner", "cataclysm:belt_of_monstrosity")) {
            srv(p -> { p.getInventory().clearContent(); put(p, "waist", 0, item(belt, 1)); }); sleep(600);
            check(belt + " brings two slots", server(p -> size(p, "talisman")) == 2 && client(() -> shown("talisman")) == 2);
            if (fit.isEmpty()) srv(p -> { for (Item it : BuiltInRegistries.ITEM) if (CuriosApi.getItemStackSlots(new ItemStack(it), p).containsKey("talisman")) fit.add(it); });
            log("  for the talisman slots: " + fit.stream().map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).toList());
            for (Item it : fit) {
                ItemStack s = new ItemStack(it);
                List<Map<String, Double>> by = new ArrayList<>();
                for (int i = 0; i < 2; i++) {
                    int at = i;
                    var before = server(SlotMatrix::attributes);
                    srv(p -> put(p, "talisman", at, s.copy())); sleep(WAIT);
                    by.add(change(before, server(SlotMatrix::attributes)));
                    check(it + " is seen in talisman " + i, seen(s) && server(p -> CuriosApi.getCuriosInventory(p).orElseThrow().isEquipped(it)));
                    srv(p -> put(p, "talisman", at, ItemStack.EMPTY)); sleep(WAIT);
                }
                check(it + " does the same in both", by.get(0).equals(by.get(1)));
            }
            srv(p -> put(p, "talisman", 1, new ItemStack(fit.get(0)))); sleep(400);
            shot("slots_" + belt.substring(10));
            int w = client(() -> { for (var s : menu().slotsOf(NexusMenu.G_CURIOS)) if (s instanceof top.theillusivec4.curios.common.inventory.CurioSlot c && c.getIdentifier().equals("waist")) return s.index; return -1; });
            quick(w); sleep(800);
            check(belt + " taken off by hand: the slots go", server(p -> size(p, "talisman")) == 0 && client(() -> shown("talisman")) == 0);
            check("the belt and what was in the slot are in the inventory", server(p -> p.getInventory().countItem(item(belt, 1).getItem()) == 1 && p.getInventory().countItem(fit.get(0)) == 1));
            check("in sync: " + desync(), desync().isEmpty());
        }
        srv(p -> p.getInventory().clearContent()); sleep(300);
    }
    private static int shown(String type) { int n = 0; for (var s : menu().slotsOf(NexusMenu.G_CURIOS)) if (s instanceof top.theillusivec4.curios.common.inventory.CurioSlot c && c.getIdentifier().equals(type)) n++; return n; }
    private static boolean ModList(String id) { return net.neoforged.fml.ModList.get().isLoaded(id); }
}
