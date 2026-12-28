package dev.convergence.nexus;

import dev.convergence.nexus.module.StorageModule;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Sorts on the server in one step. Sorted plans where everything goes, but moves it with up to hundreds of clicks spread over many
 * ticks. An item picked up, a hopper or a click in between made the rest of the plan hit the wrong slots: half sorted, or
 * a stack left on the cursor. Here either the whole plan happens or nothing does.
 */
public final class Arrange {
    private Arrange() {}

    public static final int DONE = 0, CHANGED = 1, REFUSED = 2;
    private static final int MOST = 2048;

    /** Storage beyond {@link StorageModule}'s, by exact class. Ghost and filter slots look like storage too, so nothing goes by looks. */
    private static final Set<String> MENUS = Set.of(
            "com.mrcrayfish.backpacked.inventory.container.BackpackContainerMenu",
            "com.bmt.kaleidoscope_chinesefood.client.menu.FreezerMenu");

    public static void answer(ServerPlayer p, Net.Arrange ask) {
        int r = REFUSED;
        try {
            r = run(p, ask);
        } catch (RuntimeException e) {
            Nexus.LOG.warn("Nexus: could not sort {}: {}", p.containerMenu.getClass().getName(), e.toString());
        }
        if (p.containerMenu.containerId == ask.menuId()) {
            if (r == DONE) p.containerMenu.broadcastChanges();
            else p.containerMenu.sendAllDataToRemote(); // the next plan starts from what is really there
        }
        Net.toPlayer(p, new Net.Arranged(ask.request(), r));
    }

    private static int run(ServerPlayer p, Net.Arrange ask) {
        AbstractContainerMenu m = p.containerMenu;
        int[] a = ask.moves();
        if (m.containerId != ask.menuId() || p.isSpectator() || !m.stillValid(p)) return REFUSED;
        if (m instanceof NexusMenu n && !n.ready(p) || m.slots.size() != ask.slots()) return CHANGED;
        if (ask.quick()) return quick(p, m, a);
        if (a.length % 3 != 0 || a.length > MOST * 3) return REFUSED;
        return arrange(p, m, a);
    }

    /** Shift-clicks, one after the other, as if they had arrived one by one. */
    private static int quick(ServerPlayer p, AbstractContainerMenu m, int[] slots) {
        if (slots.length > MOST) return REFUSED;
        for (int s : slots) if (s < 0 || s >= m.slots.size()) return REFUSED;
        for (int s : slots) {
            if (p.containerMenu != m) break;
            m.clicked(s, 0, ClickType.QUICK_MOVE, p);
        }
        return DONE;
    }

    /** {@code a}: from, to, count, over and over. A slot that changes at all is named with everything it holds. */
    private static int arrange(ServerPlayer p, AbstractContainerMenu m, int[] a) {
        Map<Integer, Integer> taken = new LinkedHashMap<>();
        Map<Integer, ItemStack> after = new LinkedHashMap<>();
        Map<Integer, Integer> goes = new LinkedHashMap<>();
        for (int i = 0; i < a.length; i += 3) {
            int from = a[i], to = a[i + 1], n = a[i + 2];
            if (n <= 0 || n > 64 * 64 || !allowed(p, m, from) || !allowed(p, m, to)) return REFUSED;
            ItemStack s = m.slots.get(from).getItem();
            if (s.isEmpty() || taken.merge(from, n, Integer::sum) > s.getCount()) return CHANGED;
            ItemStack now = after.get(to);
            if (now == null) after.put(to, s.copyWithCount(n));
            else if (ItemStack.isSameItemSameComponents(now, s)) now.grow(n);
            else return CHANGED;
            goes.put(from, to);
        }
        for (var e : goes.entrySet()) { // what was picked up since the plan was made comes along with its stack
            ItemStack old = m.slots.get(e.getKey()).getItem(), now = after.get(e.getValue());
            int more = old.getCount() - taken.get(e.getKey());
            if (now.getCount() + more > now.getMaxStackSize()) return CHANGED;
            now.grow(more);
            taken.put(e.getKey(), old.getCount());
        }
        Set<Integer> touched = new LinkedHashSet<>(taken.keySet());
        touched.addAll(after.keySet());
        Map<Integer, ItemStack> before = new LinkedHashMap<>();
        for (int i : touched) {
            Slot s = m.slots.get(i);
            ItemStack old = s.getItem(), now = after.getOrDefault(i, ItemStack.EMPTY);
            if (taken.getOrDefault(i, 0) != old.getCount()) return CHANGED; // something came in or went out meanwhile
            // a slot that would not take its own item back is an output: taking from it costs something
            if (!old.isEmpty() && (!s.mayPickup(p) || !s.mayPlace(old))) return REFUSED;
            if (!now.isEmpty() && (!s.mayPlace(now) || now.getCount() > Math.min(now.getMaxStackSize(), s.getMaxStackSize(now)))) return REFUSED;
            before.put(i, old.copy());
        }
        // Everything out first, then in: two slots that show the same place would otherwise copy or swallow a stack.
        boolean good = true;
        for (int i : touched) {
            Slot s = m.slots.get(i);
            if (!(good = ItemStack.matches(s.getItem(), before.get(i)))) break;
            s.set(ItemStack.EMPTY);
        }
        if (good) for (var e : after.entrySet()) {
            Slot s = m.slots.get(e.getKey());
            if (!(good = s.getItem().isEmpty())) break;
            s.set(e.getValue().copy());
        }
        if (good) for (int i : touched) good &= ItemStack.matches(m.slots.get(i).getItem(), after.getOrDefault(i, ItemStack.EMPTY));
        if (good) return DONE;
        before.forEach((j, s) -> m.slots.get(j).set(s));
        return REFUSED;
    }

    private static boolean allowed(ServerPlayer p, AbstractContainerMenu m, int i) {
        if (i < 0 || i >= m.slots.size()) return false;
        Slot s = m.slots.get(i);
        if (s.container instanceof Inventory inv) return inv == p.getInventory() && s.getContainerSlot() < 36 && !Locks.locked(p, s.getContainerSlot());
        if (m instanceof NexusMenu n) return n.groupOf(i) instanceof NexusMenu.Group g && (g.id().equals(NexusMenu.G_STORE) || g.id().startsWith(NexusMenu.G_PACK));
        return StorageModule.takes(m) || MENUS.contains(m.getClass().getName());
    }

    /** Client: from a layout to the one that is wanted, or null if they do not hold the same things. */
    public static int[] moves(List<Integer> slots, List<ItemStack> now, List<ItemStack> want) {
        int n = slots.size();
        if (now.size() != n || want.size() != n) return null;
        List<Integer> out = new ArrayList<>();
        int[] left = new int[n];
        boolean[] same = new boolean[n];
        for (int i = 0; i < n; i++) {
            left[i] = now.get(i).getCount();
            same[i] = ItemStack.matches(now.get(i), want.get(i));
        }
        for (int i = 0; i < n; i++) {
            if (same[i]) continue;
            ItemStack w = want.get(i);
            int need = w.getCount();
            for (int k = -1; k < n && need > 0; k++) { // what lies there already comes first
                int j = k < 0 ? i : k;
                if (left[j] == 0 || same[j] || !ItemStack.isSameItemSameComponents(now.get(j), w)) continue;
                int c = Math.min(need, left[j]);
                left[j] -= c;
                need -= c;
                out.addAll(List.of(slots.get(j), slots.get(i), c));
            }
            if (need > 0) return null;
        }
        for (int i = 0; i < n; i++) if (!same[i] && left[i] > 0) return null;
        return out.size() > MOST * 3 ? null : out.stream().mapToInt(Integer::intValue).toArray();
    }
}
