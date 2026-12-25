package dev.convergence.alloygear;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/** alloygear:tool_assembly: a new head and a handle make a tool at an anvil. */
record AssemblyRecipe(Ingredient head, Ingredient handle, ItemStack result) implements Recipe<AssemblyRecipe.Pair> {
    record Pair(ItemStack head, ItemStack handle) implements RecipeInput {
        @Override public ItemStack getItem(int i) { return i == 0 ? head : handle; }
        @Override public int size() { return 2; }
    }

    @Override public boolean matches(Pair in, Level level) { return head.test(in.head()) && handle.test(in.handle()); }
    @Override public ItemStack assemble(Pair in, HolderLookup.Provider lookup) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(HolderLookup.Provider lookup) { return result; }
    @Override public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, head, handle); }
    @Override public boolean isSpecial() { return true; } // the recipe book has no page for it
    @Override public RecipeSerializer<?> getSerializer() { return Modular.ASSEMBLY_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Modular.ASSEMBLY.get(); }

    static final class Serializer implements RecipeSerializer<AssemblyRecipe> {
        private static final MapCodec<AssemblyRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("head").forGetter(AssemblyRecipe::head),
                Ingredient.CODEC_NONEMPTY.fieldOf("handle").forGetter(AssemblyRecipe::handle),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AssemblyRecipe::result)).apply(i, AssemblyRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, AssemblyRecipe> STREAM = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, AssemblyRecipe::head, Ingredient.CONTENTS_STREAM_CODEC, AssemblyRecipe::handle,
                ItemStack.STREAM_CODEC, AssemblyRecipe::result, AssemblyRecipe::new);
        @Override public MapCodec<AssemblyRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, AssemblyRecipe> streamCodec() { return STREAM; }
    }
}
