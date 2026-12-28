package dev.convergence.nexus;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** "Clear Items" for the game's own crafting grids: the 2x2 one of the inventory and the crafting table. Nexus and the terminals empty their own. */
public final class GridClear {
    private GridClear() {}

    /** Only menus whose grid gives its items back when it closes; other mods' menus can mean something else by such a slot. */
    public static boolean knows(AbstractContainerMenu m) { return m != null && (m.getClass() == InventoryMenu.class || m.getClass() == CraftingMenu.class); }

    public static boolean holds(AbstractContainerMenu m) {
        for (Slot s : m.slots) if (s.container instanceof CraftingContainer && s.hasItem()) return true;
        return false;
    }

    public static void clear(ServerPlayer p, int menuId) {
        AbstractContainerMenu m = p.containerMenu;
        if (m.containerId != menuId || !knows(m) || p.isSpectator() || !m.stillValid(p)) return;
        for (Slot s : m.slots) {
            if (!(s.container instanceof CraftingContainer) || !s.hasItem()) continue;
            ItemStack stack = s.getItem();
            s.set(ItemStack.EMPTY);
            p.getInventory().placeItemBackInInventory(stack); // drops what does not fit
        }
        m.broadcastChanges();
    }
}
