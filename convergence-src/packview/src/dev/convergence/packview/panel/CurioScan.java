package dev.convergence.packview.panel;

import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Curios lookup kept in its own class so panels for other mods can call it only when Curios is loaded. */
final class CurioScan {
    private CurioScan() {}

    static ItemStack find(Player p, Predicate<ItemStack> test) {
        return CuriosApi.getCuriosInventory(p)
                .flatMap(inv -> inv.findFirstCurio(test))
                .map(r -> r.stack())
                .orElse(ItemStack.EMPTY);
    }
}
