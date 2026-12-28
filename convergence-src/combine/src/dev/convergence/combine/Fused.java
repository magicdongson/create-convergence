package dev.convergence.combine;

import dev.convergence.combine.Fusions.Weapon;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Unbreakable;

import java.util.List;

/** Any combined weapon. */
public interface Fused {
    Weapon spec();

    static Item.Properties properties(int step, int durability) {
        var p = new Item.Properties().fireResistant().rarity(step == 1 ? Rarity.RARE : Rarity.EPIC);
        // from the second step on nothing wears out, as with the boss weapons they are made of
        return durability > 0 ? p.durability(durability) : p.stacksTo(1).component(DataComponents.UNBREAKABLE, new Unbreakable(false));
    }

    /** What it does, then what it was made of. */
    static void describe(String id, List<List<ResourceLocation>> slots, List<ItemStack> made, int lines, List<Component> out) {
        for (int i = 1; i <= lines; i++) out.add(Component.translatable("item.combine." + id + ".line" + i).withStyle(ChatFormatting.GRAY));
        MutableComponent from = Component.empty();
        List<ItemStack> parts = made.isEmpty() ? Fusions.firstParts(slots) : made;
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) from.append(", ");
            from.append(parts.get(i).getItem().getName(parts.get(i)));
        }
        out.add(Component.translatable(made.isEmpty() && slots.stream().anyMatch(s -> s.size() > 1) ? "combine.made_from.or" : "combine.made_from", from).withStyle(ChatFormatting.DARK_GRAY));
    }
}
