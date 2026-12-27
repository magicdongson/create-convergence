package dev.convergence.worldrules;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Items that can be used a few times and say so nowhere but in their data. Each kind is one line in {@link #KINDS}: what it is, and how
 * much of it is left. From that come the upright bar on the icon and the line in the tooltip. Items with a bar of their own (wear, canteens, teapots,
 * flasks, backtanks) are not listed: they show it already.
 */
public final class LimitedUses {
    public record Uses(int left, int most) {}
    private record Kind(Predicate<Item> items, Function<ItemStack, Uses> uses, String what) {}

    private static final List<Kind> KINDS = new ArrayList<>();
    static { KINDS.add(new Kind(Coats::is, s -> new Uses(Coats.left(s), Coats.USES), "Sewing uses: ")); }

    private LimitedUses() {}

    private static Kind kind(Item i) {
        for (Kind k : KINDS) if (k.items.test(i)) return k;
        return null;
    }

    public static boolean has(Item i) { return kind(i) != null; }
    public static Uses of(ItemStack s) { Kind k = kind(s.getItem()); return k == null ? null : k.uses.apply(s); }

    static void tooltip(ItemTooltipEvent e) {
        Kind k = kind(e.getItemStack().getItem());
        if (k == null) return;
        Uses u = k.uses.apply(e.getItemStack());
        e.getToolTip().add(Math.min(1, e.getToolTip().size()), Component.literal(k.what + u.left() + " of " + u.most() + " left").withStyle(ChatFormatting.GRAY));
    }
}
