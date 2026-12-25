package dev.convergence.nexus.compat;

import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.NexusMenu;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The "+" button of JEI fills the Nexus crafting grid. JEI reads the size of the screen itself, so nothing overlaps. */
@JeiPlugin
public final class JeiCompat implements IModPlugin {
    @Override public ResourceLocation getPluginUid() { return Nexus.rl("jei"); }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration r) {
        r.addRecipeTransferHandler(new IRecipeTransferInfo<NexusMenu, RecipeHolder<CraftingRecipe>>() {
            @Override public Class<? extends NexusMenu> getContainerClass() { return NexusMenu.class; }
            @Override public Optional<MenuType<NexusMenu>> getMenuType() { return Optional.of(Nexus.MENU.get()); }
            @Override public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() { return RecipeTypes.CRAFTING; }
            @Override public boolean canHandle(NexusMenu m, RecipeHolder<CraftingRecipe> h) { return m.terminal < 0 && (m.largeGrid() || h.value().canCraftInDimensions(2, 2)); }
            @Override public List<Slot> getRecipeSlots(NexusMenu m, RecipeHolder<CraftingRecipe> h) { return m.slotsOf(NexusMenu.G_CRAFT); }
            @Override public List<Slot> getInventorySlots(NexusMenu m, RecipeHolder<CraftingRecipe> h) { return RecipeSources.of(m); }
        });
    }
}
