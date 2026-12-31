package dev.convergence.combine;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** What a combined item keeps of the things it was made of: enchantments, a name, spell upgrades, the spells inside, and an accessory's parts. */
public final class CarryOver {
    public static void onto(ItemStack result, Collection<ItemStack> grid) {
        List<List<net.minecraft.resources.ResourceLocation>> slots;
        if (result.getItem() instanceof Fused f) slots = f.spec().slots();
        else if (result.getItem() instanceof FusedCurio c) slots = c.spec.slots();
        else return;
        Set<net.minecraft.resources.ResourceLocation> wanted = slots.stream().flatMap(List::stream).collect(Collectors.toSet());
        List<ItemStack> parents = grid.stream().filter(s -> !s.isEmpty() && wanted.contains(s.getItem().builtInRegistryHolder().key().location())).map(s -> s.copyWithCount(1)).toList();
        if (parents.isEmpty()) return;
        if (result.getItem() instanceof FusedCurio) result.set(Combine.PARTS.get(), ItemContainerContents.fromItems(parents));
        else {
            ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(result));
            for (ItemStack p : parents) for (var e : EnchantmentHelper.getEnchantmentsForCrafting(p).entrySet()) {
                var held = e.getKey();
                if (!result.supportsEnchantment(held)) continue;
                boolean fits = all.keySet().stream().allMatch(o -> o.equals(held) || net.minecraft.world.item.enchantment.Enchantment.areCompatible(o, held));
                if (fits) all.upgrade(held, e.getIntValue());
            }
            if (!all.keySet().isEmpty()) EnchantmentHelper.setEnchantments(result, all.toImmutable());
            // the parent with the most upgrades, and the one with the most spells
            ItemStack up = null, spells = null;
            for (ItemStack p : parents) {
                var u = p.get(ComponentRegistry.UPGRADE_DATA.get());
                if (u != null && (up == null || u.getTotalUpgrades() > up.get(ComponentRegistry.UPGRADE_DATA.get()).getTotalUpgrades())) up = p;
                var c = p.get(ComponentRegistry.SPELL_CONTAINER.get());
                if (c != null && c.getActiveSpellCount() > 0 && (spells == null || c.getActiveSpellCount() > spells.get(ComponentRegistry.SPELL_CONTAINER.get()).getActiveSpellCount())) spells = p;
            }
            if (up != null) result.set(ComponentRegistry.UPGRADE_DATA.get(), up.get(ComponentRegistry.UPGRADE_DATA.get()));
            Mods.carry(result, parents);
            if (spells != null) ISpellContainer.set(result, spells.get(ComponentRegistry.SPELL_CONTAINER.get()));
        }
        for (ItemStack p : parents) if (p.has(DataComponents.CUSTOM_NAME)) { result.set(DataComponents.CUSTOM_NAME, p.get(DataComponents.CUSTOM_NAME)); break; }
    }
    private CarryOver() {}
}
