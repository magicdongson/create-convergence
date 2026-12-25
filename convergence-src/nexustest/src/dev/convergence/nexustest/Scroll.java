package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Mouse Tweaks' scroll wheel and shift-click: hotbar, inventory and open storage only, never the offhand, the grid or the trash. Needs mousetweaks and backpacked. */
final class Scroll {
    static void main() {
        create(); close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); p.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 32)); p.getInventory().setItem(9, new ItemStack(pack())); });
        sleep(400);
        open(); tab("equipment"); pane(2); shot("grid");
        quick(NexusMenu.HOTBAR);
        check("hotbar to inventory beside the grid: " + where(), where().equals("main"));
        quick(find(Items.COBBLESTONE));
        check("and back: " + where(), where().equals("hotbar"));
        for (int dy : new int[]{1, -1}) { wheel(NexusMenu.HOTBAR, dy); check("wheel " + dy + " with nothing open: " + where(), where().equals("hotbar")); }
        clear(); pane(0);
        srv(p -> p.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 32))); sleep(300);
        quick(find(pack())); settle();
        check("backpack page", tab("backpack/0"));
        int s = start("backpack/0");
        int in = 0;
        for (int dy : new int[]{1, -1}) { wheel(NexusMenu.HOTBAR, dy); if (where().contains("backpack")) in = dy; }
        check("the wheel fills the open backpack: " + where(), in != 0);
        clear(); srv(p -> smenu(p).slots.get(s).set(new ItemStack(Items.COBBLESTONE, 32))); sleep(400);
        for (int dy : new int[]{1, -1}) for (int i = 0; i < 3; i++) wheel(s, dy);
        check("the wheel empties it into the inventory: " + where(), where().contains("main") || where().contains("hotbar"));
        check("nothing in the offhand: " + server(p -> p.getOffhandItem().toString()), server(p -> p.getOffhandItem().isEmpty()));
        shot("pack");
        clear(); srv(p -> p.getInventory().offhand.set(0, new ItemStack(Items.COBBLESTONE, 32))); sleep(400);
        for (int dy : new int[]{1, -1}) wheel(s, dy);
        clear0(); check("in sync: " + desync(), desync().isEmpty());
        close();
        srv(p -> { p.getInventory().clearContent(); p.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 32)); p.inventoryMenu.slots.get(1).set(new ItemStack(Items.DIRT, 8)); p.inventoryMenu.broadcastChanges(); }); sleep(400);
        run(() -> mc.setScreen(new InventoryScreen(mc.player))); settle();
        log("plain screen " + client(() -> mc.screen == null ? "none" : mc.screen.getClass().getName()));
        if (client(() -> mc.screen instanceof InventoryScreen)) {
            for (int dy : new int[]{1, -1}) { wheel(36, dy); wheel(1, dy); }
            check("plain inventory: offhand stays empty", server(p -> p.getOffhandItem().isEmpty()));
            check("plain inventory: grid gets nothing", server(p -> p.inventoryMenu.slots.subList(1, 5).stream().noneMatch(x -> x.getItem().is(Items.COBBLESTONE))));
        }
        close();
    }

    private static void clear() { srv(p -> { for (Slot x : smenu(p).slots) if (x.getItem().is(Items.COBBLESTONE)) x.set(ItemStack.EMPTY); }); sleep(300); }
    private static void clear0() { check("the wheel leaves the offhand alone", server(p -> p.getOffhandItem().getCount() == 32)); }

    /** The groups that hold cobblestone on the server. */
    private static String where() {
        return server(p -> {
            var b = new java.util.TreeSet<String>();
            for (Slot x : smenu(p).slots) if (x.getItem().is(Items.COBBLESTONE)) { var g = smenu(p).groupOf(x.index); b.add(g == null ? x.index == NexusMenu.TRASH ? "trash" : "slot " + x.index : g.id()); }
            return String.join(",", b);
        });
    }

    private static void wheel(int slot, int dy) {
        run(() -> {
            var sc = (AbstractContainerScreen<?>) mc.screen;
            Slot x = sc.getMenu().slots.get(slot);
            try {
                Class.forName("yalter.mousetweaks.Main").getMethod("onMouseScrolled", Screen.class, double.class, double.class, double.class)
                    .invoke(null, sc, (double) sc.getGuiLeft() + x.x + 8, (double) sc.getGuiTop() + x.y + 8, (double) dy);
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
        settle();
    }
}
