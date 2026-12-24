package dev.convergence.flavorbuffs;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/**
 * Any one food with the reagents of an infusion. The result depends on the food, so it is a special recipe like dyeing or
 * repairing; InfusionEmi shows the recipe viewer every food by itself. Every other recipe that fits the same grid goes first.
 */
final class InfusingRecipe implements CraftingRecipe {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, FlavorBuffs.MODID);
    private static final DeferredHolder<RecipeSerializer<?>, Serializer> SERIALIZER = SERIALIZERS.register("infusing", Serializer::new);
    private static final ThreadLocal<Boolean> ASKING = ThreadLocal.withInitial(() -> false);
    private final Infusion adds;

    static void register(IEventBus bus) { SERIALIZERS.register(bus); }

    private InfusingRecipe(Infusion adds) { this.adds = adds; }

    static ItemStack infuse(ItemStack food, Infusion by) {
        ItemStack out = food.copyWithCount(1);
        out.set(Infusions.INFUSION.get(), by);
        out.set(DataComponents.ITEM_NAME, Component.translatable("flavorbuffs.infused." + by.id(), food.getItem().getName(food)));
        return out;
    }

    @Override public CraftingBookCategory category() { return CraftingBookCategory.MISC; }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int w, int h) { return w * h > adds.reagents().size(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return ItemStack.EMPTY; }

    /** The slot of the food if the rest of the grid is exactly the reagents, else -1. */
    private int food(CraftingInput in) {
        if (in.ingredientCount() != adds.reagents().size() + 1) return -1;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty() || !Drinks.consumable(s.getItem()) || result(s) == null) continue;
            List<TagKey<Item>> open = new ArrayList<>(adds.reagents());
            for (int j = 0; j < in.size(); j++) {
                ItemStack r = in.getItem(j);
                if (j == i || r.isEmpty()) continue;
                for (int k = 0; k < open.size(); k++) if (r.is(open.get(k))) { open.remove(k); break; }
            }
            if (open.isEmpty()) return i;
        }
        return -1;
    }

    private Infusion result(ItemStack food) { return adds.addedTo(Infusions.on(food), food.is(Drinks.COFFEE)); }

    @Override public boolean matches(CraftingInput in, Level level) {
        if (ASKING.get() || food(in) < 0) return false;
        ASKING.set(true);
        try { return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, in, level).isEmpty(); }
        finally { ASKING.set(false); }
    }

    @Override public ItemStack assemble(CraftingInput in, HolderLookup.Provider registries) {
        int i = food(in);
        return i < 0 ? ItemStack.EMPTY : infuse(in.getItem(i), result(in.getItem(i)));
    }

    /** The food keeps its bottle or bowl, so crafting must not hand out a second one. */
    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput in) {
        NonNullList<ItemStack> left = CraftingRecipe.super.getRemainingItems(in);
        int i = food(in);
        if (i >= 0) left.set(i, ItemStack.EMPTY);
        return left;
    }

    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER.get(); }

    static final class Serializer implements RecipeSerializer<InfusingRecipe> {
        private static final MapCodec<InfusingRecipe> CODEC = Infusion.CODEC.fieldOf("infusion").xmap(InfusingRecipe::new, r -> r.adds);
        private static final StreamCodec<RegistryFriendlyByteBuf, InfusingRecipe> STREAM = Infusion.STREAM.map(InfusingRecipe::new, r -> r.adds).cast();

        @Override public MapCodec<InfusingRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, InfusingRecipe> streamCodec() { return STREAM; }
    }
}
