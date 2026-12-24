package dev.convergence.supergear;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;

/** One piece and any dyes: colors its plates the way leather is dyed. */
class DyePlates extends CustomRecipe {
    DyePlates(CraftingBookCategory c) { super(c); }

    @Override
    public boolean matches(CraftingInput in, Level level) {
        int armor = 0, dyes = 0;
        for (ItemStack s : in.items()) {
            if (s.getItem() instanceof ConvergenceArmor) armor++;
            else if (s.getItem() instanceof DyeItem) dyes++;
            else if (!s.isEmpty()) return false;
        }
        return armor == 1 && dyes > 0;
    }

    @Override
    public ItemStack assemble(CraftingInput in, HolderLookup.Provider registries) {
        ItemStack armor = ItemStack.EMPTY;
        var dyes = new ArrayList<DyeItem>();
        for (ItemStack s : in.items()) {
            if (s.getItem() instanceof DyeItem d) dyes.add(d);
            else if (!s.isEmpty()) armor = s.copyWithCount(1);
        }
        if (armor.isEmpty()) return armor;
        // the game mixes the dyes on a piece of leather; plates in their first color take the dye as it is
        GearColors old = SuperGear.colors(armor);
        ItemStack leather = new ItemStack(Items.LEATHER_HELMET);
        if (old.plate() != GearColors.DEFAULT.plate()) leather.set(DataComponents.DYED_COLOR, new DyedItemColor(old.plate(), false));
        DyedItemColor mixed = DyedItemColor.applyDyes(leather, dyes).get(DataComponents.DYED_COLOR);
        if (mixed == null) return ItemStack.EMPTY;
        armor.set(SuperGear.COLORS.get(), new GearColors(mixed.rgb() & 0xFFFFFF, old.trim(), old.glow()));
        return armor;
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) { return w * h >= 2; }

    @Override
    public RecipeSerializer<?> getSerializer() { return SuperGear.DYE.get(); }
}
