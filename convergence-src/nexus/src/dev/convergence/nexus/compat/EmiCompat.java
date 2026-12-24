package dev.convergence.nexus.compat;

import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.NexusMenu;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import java.util.List;
import net.minecraft.world.inventory.Slot;

/** EMI fills the Nexus crafting grid, from the inventory and the equipped backpacks. */
@EmiEntrypoint
public final class EmiCompat implements EmiPlugin {
    @Override
    public void register(EmiRegistry r) {
        r.addRecipeHandler(Nexus.MENU.get(), new StandardRecipeHandler<NexusMenu>() {
            @Override public List<Slot> getInputSources(NexusMenu m) {
                List<Slot> l = RecipeSources.of(m);
                l.addAll(m.slotsOf(NexusMenu.G_CRAFT));
                return l;
            }
            @Override public List<Slot> getCraftingSlots(NexusMenu m) { return m.slotsOf(NexusMenu.G_CRAFT); }
            @Override public Slot getOutputSlot(NexusMenu m) { return m.slots.get(NexusMenu.RESULT); }
            @Override public boolean supportsRecipe(EmiRecipe e) {
                boolean infusing = e.getCategory().getId().toString().equals("flavorbuffs:infusing"); // food and infusion, made in any grid
                if (infusing) return true;
                if (e.getCategory() != VanillaEmiRecipeCategories.CRAFTING || !e.supportsRecipeTree()) return false;
                var p = net.minecraft.client.Minecraft.getInstance().player;
                return p != null && p.containerMenu instanceof NexusMenu m && m.largeGrid() || !(e instanceof EmiCraftingRecipe c) || c.canFit(2, 2);
            }
        });
    }
}
