package dev.convergence.alloygear;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A head that was on a tool: broken, or repaired and waiting for a handle. What it is stands in {@link Modular#HEAD}. */
final class HeadItem extends Item {
    HeadItem(Properties p) { super(p); }

    @Override public Component getName(ItemStack stack) {
        ItemStack tool = Modular.toTool(stack);
        return tool.isEmpty() ? super.getName(stack) : Component.translatable(getDescriptionId() + ".of", tool.getHoverName());
    }

    @Override public boolean isFoil(ItemStack stack) {
        var d = stack.get(Modular.HEAD);
        return super.isFoil(stack) || d != null && Modular.toTool(stack).hasFoil();
    }

    @Override public boolean isBarVisible(ItemStack stack) {
        return Modular.toTool(stack).isDamaged();
    }

    @Override public int getBarWidth(ItemStack stack) {
        ItemStack t = Modular.toTool(stack);
        return t.isEmpty() ? 0 : t.getItem().getBarWidth(t);
    }

    @Override public int getBarColor(ItemStack stack) {
        ItemStack t = Modular.toTool(stack);
        return t.isEmpty() ? 0 : t.getItem().getBarColor(t);
    }

    @Override public boolean isEnchantable(ItemStack stack) { return false; }
}
