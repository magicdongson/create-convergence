package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/** One kind of ring slot (gen/modules/00d_one_ring_slot.py). "ringsold" saves a world in which Cataclysm still has its own, "ringsnew" opens it with ours. */
final class Rings {
    static final List<String> WORN = List.of("irons_spellbooks:mana_ring", "irons_spellbooks:cooldown_ring", "cataclysm:ring_of_grudged", "cataclysm:ring_of_grudged");

    static ICurioStacksHandler slots(ServerPlayer p, String id) { return CuriosApi.getCuriosInventory(p).flatMap(i -> i.getStacksHandler(id)).orElse(null); }
    static int worn(ServerPlayer p, String id) { var h = slots(p, "ring"); int n = 0; for (int i = 0; h != null && i < h.getSlots(); i++) if (h.getStacks().getStackInSlot(i).is(item(id, 1).getItem())) n++; return n; }
    static int carried(ServerPlayer p, String id) { return p.getInventory().countItem(item(id, 1).getItem()); }

    static void old() {
        create();
        srv(p -> { for (int i = 0; i < 4; i++) slots(p, i < 2 ? "ring" : "rings").getStacks().setStackInSlot(i % 2, item(WORN.get(i), 1)); });
        sleep(1000);
        check("two of each kind before", server(p -> slots(p, "ring").getSlots() == 2 && slots(p, "rings").getSlots() == 2));
        run(() -> { mc.level.disconnect(); mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(net.minecraft.network.chat.Component.empty())); mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen()); });
        sleep(2000);
    }

    static void migrated() {
        run(() -> mc.createWorldOpenFlows().openWorld("nexustest", () -> {}));
        inWorld("the old world opens");
        close();
        for (String id : WORN) check(id + " is still there: worn " + server(p -> worn(p, id)) + ", carried " + server(p -> carried(p, id)), server(p -> worn(p, id) + carried(p, id)) == java.util.Collections.frequency(WORN, id));
        slots();
    }

    /** Also part of the test "belt" when Cataclysm is there. */
    static void slots() {
        check("Cataclysm's own ring slots are gone", server(p -> slots(p, "rings") == null));
        check("four common ones", server(p -> slots(p, "ring") == null ? -1 : slots(p, "ring").getSlots()) == 4);
        srv(p -> { p.getInventory().clearContent(); for (int i = 0; i < 4; i++) { slots(p, "ring").getStacks().setStackInSlot(i, ItemStack.EMPTY); p.getInventory().setItem(9 + i, item(WORN.get(i), 1)); } });
        sleep(500);
        open(); tab("accessories");
        for (int i = 0; i < 4; i++) quick(NexusMenu.MAIN + i);
        sleep(300);
        log("  after shift-clicks: grudged worn " + server(p -> worn(p, "cataclysm:ring_of_grudged")) + ", carried " + server(p -> carried(p, "cataclysm:ring_of_grudged")));
        check("rings of both mods go into the same slots", server(p -> worn(p, "irons_spellbooks:mana_ring") == 1 && worn(p, "irons_spellbooks:cooldown_ring") == 1 && worn(p, "cataclysm:ring_of_grudged") >= 1));
        shot("10_rings");
        close();
        srv(p -> { for (int i = 0; i < 4; i++) slots(p, "ring").getStacks().setStackInSlot(i, ItemStack.EMPTY); p.getInventory().clearContent(); });
    }
}
