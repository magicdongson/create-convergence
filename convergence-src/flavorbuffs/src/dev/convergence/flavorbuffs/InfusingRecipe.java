package dev.convergence.flavorbuffs;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A shapeless recipe that leaves nothing behind: the drink stays in its bottle, so crafting must not hand out a second one. */
final class InfusingRecipe extends ShapelessRecipe {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, FlavorBuffs.MODID);
    private static final DeferredHolder<RecipeSerializer<?>, Serializer> SERIALIZER = SERIALIZERS.register("infusing", Serializer::new);

    static void register(IEventBus bus) { SERIALIZERS.register(bus); }

    private InfusingRecipe(ShapelessRecipe r) { super(r.getGroup(), r.category(), r.getResultItem(null), r.getIngredients()); }

    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput input) { return NonNullList.withSize(input.size(), ItemStack.EMPTY); }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER.get(); }

    static final class Serializer implements RecipeSerializer<InfusingRecipe> {
        private static final ShapelessRecipe.Serializer PLAIN = new ShapelessRecipe.Serializer();
        private static final MapCodec<InfusingRecipe> CODEC = PLAIN.codec().xmap(InfusingRecipe::new, r -> r);
        private static final StreamCodec<RegistryFriendlyByteBuf, InfusingRecipe> STREAM = PLAIN.streamCodec().map(InfusingRecipe::new, r -> r);

        @Override public MapCodec<InfusingRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, InfusingRecipe> streamCodec() { return STREAM; }
    }
}
