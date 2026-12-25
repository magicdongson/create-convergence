package dev.convergence.nexus.module;

import dev.convergence.nexus.Locks;
import dev.convergence.nexus.NexusMenu;
import dev.convergence.terminal.TerminalMenu;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Storage and Crafting Terminals. The terminal's own menu lives on behind the page and does all the work: the storage network, its
 * list of items, and for a Crafting Terminal the grid that refills itself. Only that one brings a grid; a Storage Terminal has none.
 */
public final class TerminalModule implements SlotModule {
    private static final Map<UUID, TerminalMenu> HELD = new HashMap<>();

    public TerminalModule() {
        TerminalMenu.host = new TerminalMenu.Host() {
            @Override public TerminalMenu shown(ServerPlayer p) { return p.containerMenu instanceof NexusMenu ? HELD.get(p.getUUID()) : null; }
            @Override public boolean locked(Player p, int slot) { return Locks.locked(p, slot); }
        };
    }

    @Override public String id() { return "terminal"; }

    @Override
    public boolean adopt(ServerPlayer p) {
        if (!(p.containerMenu instanceof TerminalMenu m) || p.isSpectator() || !m.stillValid(p) || !m.getCarried().isEmpty()) return false;
        m.suppressRemoteUpdates(); // the client looks at the page now
        HELD.put(p.getUUID(), m);
        p.containerMenu = p.inventoryMenu; // the terminal's menu is not closed: it lives on behind the page
        NexusMenu.open(p);
        if (p.containerMenu instanceof NexusMenu page) m.outer = page; else closed(p);
        return true;
    }

    @Override public void changed(ServerPlayer p) { var m = HELD.get(p.getUUID()); if (m != null) m.broadcastChanges(); }
    @Override public boolean stillValid(ServerPlayer p) { var m = HELD.get(p.getUUID()); return m == null || m.stillValid(p); }
    @Override public ItemStack put(ServerPlayer p, ItemStack s) { var m = HELD.get(p.getUUID()); return m == null ? s : m.put(s); }
    @Override public ItemStack quickMove(ServerPlayer p, int slot) { var m = HELD.get(p.getUUID()); return m == null ? ItemStack.EMPTY : m.quickMoveStack(p, slot); }

    @Override
    public void closed(ServerPlayer p) {
        TerminalMenu m = HELD.remove(p.getUUID());
        if (m == null) return;
        m.outer = null;
        m.removed(p);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Close(p, m));
    }

    /** Goes back to the terminal's own menu; the client does the same with the screen it kept. */
    @Override
    public boolean action(ServerPlayer p, String kind, String group, CompoundTag data) {
        if (!kind.equals("terminal_original")) return false;
        TerminalMenu m = HELD.remove(p.getUUID());
        if (m == null) return true;
        AbstractContainerMenu page = p.containerMenu;
        page.removed(p);
        m.outer = null;
        p.containerMenu = m;
        m.resumeRemoteUpdates();
        m.sendAllDataToRemote();
        return true;
    }

    @Override
    public CompoundTag describe(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        TerminalMenu m = HELD.get(p.getUUID());
        if (m == null) return t;
        t.putInt("terminal", m.containerId);
        t.putInt("n", m.gridEnd());
        return t;
    }

    @Override
    public void addSlots(NexusMenu menu, Player p, CompoundTag desc) {
        if (!desc.contains("terminal")) return;
        TerminalMenu m = p instanceof ServerPlayer ? HELD.get(p.getUUID()) : null;
        menu.terminal = desc.getInt("terminal");
        menu.addGroup(NexusMenu.G_TERMINAL, List.of()); // the stored items are no slots; the group says which page is open
        int n = desc.getInt("n");
        if (n == 0) return;
        List<Slot> l = new ArrayList<>();
        for (int i = 0; i < n; i++) l.add(m != null ? new MountModule.Real(m.slots.get(i)) : new Cell(i > 0));
        menu.addGroup(NexusMenu.G_TERMINAL_CRAFT, l);
    }

    /** Client: one place of the grid, or its result. */
    private static final class Cell extends Slot {
        private final boolean grid;
        Cell(boolean grid) { super(new SimpleContainer(1), 0, 0, 0); this.grid = grid; }
        @Override public boolean mayPlace(ItemStack s) { return grid; }
    }
}
