package dev.convergence.nexus.compat;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.RecipeFill;
import dev.convergence.terminal.Payloads;
import dev.convergence.terminal.StorageNetwork;
import dev.convergence.terminal.TerminalMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client: the terminal behind the Nexus page. Loaded only when the terminal mod is installed. */
public final class TerminalCompat {
    private TerminalCompat() {}

    public static final boolean ON = ModList.get().isLoaded("brassterminal");

    public static boolean takes(AbstractContainerMenu m) { return ON && Impl.takes(m); }

    /** The terminal's own menu gets the list of stored items while it is shown here; null when it is gone. */
    public static void hold(AbstractContainerMenu m) { if (ON) Impl.hold(m); }

    /** Fills the terminal's grid from everything it stores. */
    public static void fill(ResourceLocation recipe, boolean most) { Impl.fill(recipe, most); }

    /** Changes when what is stored does. */
    public static int revision(NexusMenu m) { return m.terminal < 0 ? 0 : Impl.revision(m); }

    /** What recipes in the terminal's grid can use: the network, the inventory and the grid. */
    public static RecipeFill.Pool pool(NexusMenu m, boolean grid) { return Impl.pool(m, grid); }

    public static void clearGrid(NexusMenu m) { Impl.clearGrid(m); }

    /** Vaults have no screen that Sorted could open, so the terminal mod's server side does the same for them. kind: 0 store matching, 1 store all, 2 restock. */
    public static void vaults(int kind, long slots) {
        if (ON && TerminalMenu.serverIsNew()) PacketDistributor.sendToServer(new Payloads.Bulk(-1, kind, slots));
    }

    static final class Impl {
        static boolean takes(AbstractContainerMenu m) { return m instanceof TerminalMenu; }
        static void hold(AbstractContainerMenu m) { TerminalMenu.shownHere = m instanceof TerminalMenu t ? t : null; }

        static TerminalMenu of(NexusMenu m) { var t = TerminalMenu.shownHere; return t != null && t.containerId == m.terminal ? t : null; }
        static int revision(NexusMenu m) { var t = of(m); return t == null ? 0 : t.revision; }
        static void fill(ResourceLocation r, boolean most) { if (TerminalMenu.shownHere != null) TerminalMenu.shownHere.sendFill(r, most); }
        static void clearGrid(NexusMenu m) { var t = of(m); if (t != null) t.sendClick(ItemStack.EMPTY, Payloads.CLEAR_GRID); }

        static RecipeFill.Pool pool(NexusMenu m, boolean grid) {
            var by = new it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenCustomHashMap<ItemStack>(new it.unimi.dsi.fastutil.Hash.Strategy<>() {
                @Override public int hashCode(ItemStack s) { return s == null ? 0 : ItemStack.hashItemAndComponents(s); }
                @Override public boolean equals(ItemStack a, ItemStack b) { return a == b || a != null && b != null && ItemStack.isSameItemSameComponents(a, b); }
            });
            var t = of(m);
            if (t != null) for (StorageNetwork.Entry e : t.entries) by.addTo(e.stack(), (int) Math.min(e.count(), 1 << 20));
            List<Slot> own = new ArrayList<>(m.slotsOf(NexusMenu.G_MAIN));
            own.addAll(m.slotsOf(NexusMenu.G_HOTBAR));
            own.removeIf(s -> !s.mayPickup(m.player));
            var g = m.slotsOf(NexusMenu.G_TERMINAL_CRAFT);
            if (grid && !g.isEmpty()) own.addAll(g.subList(1, g.size()));
            for (Slot s : own) if (s.hasItem()) by.addTo(s.getItem(), s.getItem().getCount());
            List<ItemStack> kinds = new ArrayList<>(by.keySet());
            kinds.sort(java.util.Comparator.<ItemStack>comparingInt(s -> s.getComponentsPatch().isEmpty() ? 0 : 1).thenComparingInt(s -> -by.getInt(s)));
            return RecipeFill.Pool.of(kinds, kinds.stream().map(by::getInt).toList());
        }
    }
}
