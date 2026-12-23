package dev.convergence.nexus.client;

import java.util.Comparator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** Order of the search results and of the carried items list. Real sorting is left to the Sorted mod. */
final class ItemOrder {
    static final Comparator<ItemStack> BY_TYPE = Comparator.<ItemStack>comparingInt(s -> BuiltInRegistries.ITEM.getId(s.getItem()))
            .thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed());
    private ItemOrder() {}
}
