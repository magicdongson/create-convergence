package dev.convergence.worldrules;

import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** A cooling, warming or thermal coat of Legendary Survival can be sewn into four pieces of armor before it is used up, so one does a whole set.
 *  What is left is kept as custom data: no new registry entry, so an older copy of this mod can still join. */
public final class Coats {
    public static final int USES = 4;
    private static final String LEFT = "worldrules_coat_uses";
    private static final Set<String> KINDS = Set.of("cooling", "heating", "thermal");

    private Coats() {}

    public static boolean is(ItemStack s) {
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        int cut = id.getPath().indexOf("_coat_");
        return id.getNamespace().equals("legendarysurvivaloverhaul") && cut > 0 && KINDS.contains(id.getPath().substring(0, cut));
    }

    public static int left(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d == null || !d.contains(LEFT) ? USES : Math.clamp(d.copyTag().getInt(LEFT), 1, USES);
    }

    /** @return one coat of this stack after it was sewn on once more; empty when that was the last time */
    public static ItemStack used(ItemStack s) {
        int left = left(s) - 1;
        if (left <= 0) return ItemStack.EMPTY;
        ItemStack one = s.copyWithCount(1);
        CustomData.update(DataComponents.CUSTOM_DATA, one, tag -> tag.putInt(LEFT, left));
        return one;
    }

    static void tooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        if (!is(s)) return;
        int left = left(s);
        e.getToolTip().add(Math.min(1, e.getToolTip().size()), Component.literal(left == USES ? "Can be sewn on " + USES + " times" : left == 1 ? "Can be sewn on 1 more time" : "Can be sewn on " + left + " more times").withStyle(ChatFormatting.GRAY));
    }
}
