package dev.convergence.nexus.compat;

import dev.convergence.nexus.NexusMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.Slot;

/** Slots a recipe viewer may take ingredients from: the inventory and every open backpack slot, never a locked one. */
public final class RecipeSources {
    private RecipeSources() {}

    public static List<Slot> of(NexusMenu m) {
        List<Slot> l = new ArrayList<>();
        for (NexusMenu.Group g : m.groups()) {
            if (!g.id().equals(NexusMenu.G_MAIN) && !g.id().equals(NexusMenu.G_HOTBAR) && !g.id().startsWith(NexusMenu.G_PACK)) continue;
            for (Slot s : m.slotsOf(g.id())) if (s.isActive() && !(s instanceof NexusMenu.InventorySlot i && i.locked())) l.add(s);
        }
        return l;
    }
}
