package dev.convergence.combine;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** The combined accessories someone wears, and what is inside them. */
public final class Worn {
    /** What this accessory was made of. Combined parts stay whole here. */
    static List<ItemStack> parts(ItemStack s) {
        if (!(s.getItem() instanceof FusedCurio c)) return List.of();
        var in = s.get(Combine.PARTS.get());
        if (in == null) return Fusions.firstParts(c.spec.slots());
        List<ItemStack> out = new ArrayList<>();
        in.nonEmptyItems().forEach(out::add);
        return out;
    }
    /** Everything inside down to the first pieces: the accessory itself, its parts, and their parts. */
    static void inside(ItemStack s, List<ItemStack> out) {
        out.add(s);
        for (ItemStack p : parts(s)) inside(p, out);
    }
    static List<ItemStack> inside(ItemStack s) { List<ItemStack> l = new ArrayList<>(); inside(s, l); return l; }
    static Set<Item> kinds(ItemStack s) { Set<Item> k = new HashSet<>(); for (ItemStack p : inside(s)) k.add(p.getItem()); return k; }

    /** Runs over every worn combined accessory. Never through findFirstCurio, which asks here. */
    static void each(LivingEntity e, BiConsumer<SlotContext, ItemStack> run) {
        CuriosApi.getCuriosInventory(e).ifPresent(inv -> inv.getCurios().forEach((id, h) -> {
            var stacks = h.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack s = stacks.getStackInSlot(i);
                if (s.getItem() instanceof FusedCurio) run.accept(new SlotContext(id, e, i, false, true), s);
            }
        }));
    }

    /** The parts that match, as if each were worn itself. The stacks are the ones inside: whoever changes them changes nothing. */
    public static List<SlotResult> matching(LivingEntity e, Predicate<ItemStack> filter) {
        List<SlotResult> out = new ArrayList<>();
        each(e, (slot, s) -> {
            for (ItemStack p : inside(s)) if (p != s && lends(p) && filter.test(p)) out.add(new SlotResult(slot, p));
        });
        return out;
    }
    public static boolean has(LivingEntity e, Predicate<ItemStack> filter) { return !matching(e, filter).isEmpty(); }
    public static boolean has(LivingEntity e, ResourceLocation item) { ItemStack s = Fusions.stack(item); return !s.isEmpty() && has(e, p -> p.is(s.getItem())); }
    /** Whether someone wears a combined accessory with this power of its own. */
    static boolean power(LivingEntity e, String own) {
        boolean[] yes = {false};
        each(e, (slot, s) -> { if (!yes[0]) for (ItemStack p : inside(s)) if (p.getItem() instanceof FusedCurio c && c.spec.own().equals(own)) { yes[0] = true; break; } });
        return yes[0];
    }

    /** Thaumaturge takes its charm of undying out of the slot to use it up. Inside the Phoenix Heart it is no longer that charm. */
    private static final ResourceLocation UNDYING = ResourceLocation.fromNamespaceAndPath("thaumaturge", "charm_undying");
    private static boolean lends(ItemStack p) { return !p.isEmpty() && !p.is(Fusions.stack(UNDYING).getItem()); }

    /** The first thing worn that shares a part with this one, or nothing. */
    static ItemStack clash(LivingEntity e, SlotContext at, ItemStack s) {
        Set<Item> mine = kinds(s);
        ItemStack[] found = {ItemStack.EMPTY};
        CuriosApi.getCuriosInventory(e).ifPresent(inv -> inv.getCurios().forEach((id, h) -> {
            var stacks = h.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack o = stacks.getStackInSlot(i);
                if (o.isEmpty() || !found[0].isEmpty() || id.equals(at.identifier()) && i == at.index()) continue;
                if (!(s.getItem() instanceof FusedCurio) && !(o.getItem() instanceof FusedCurio)) continue; // none of our business
                for (Item k : kinds(o)) if (mine.contains(k)) { found[0] = o; break; }
            }
        }));
        return found[0];
    }

    private Worn() {}
}
