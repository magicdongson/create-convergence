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
            private boolean terminal(NexusMenu m) { return TerminalCompat.ON && m.group(NexusMenu.G_TERMINAL_CRAFT) != null; }
            /** How many of the open station's first slots take ingredients; 0 for a brewing stand, which is filled the other way round. */
            private int station(NexusMenu m) {
                return !m.viewing(NexusMenu.G_STATION) || m.stationKind == null ? 0 : switch (m.stationKind) { case BREWING -> 0; case ALLOY_FORGE -> 9; case COOKING_POT -> 6; case END_SMELTER, IE_ALLOY -> 2; default -> 1; };
            }
            @Override public dev.emi.emi.api.recipe.EmiPlayerInventory getInventory(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<NexusMenu> s) {
                return terminal(s.getMenu()) ? Terminal.inventory(s.getMenu()) : StandardRecipeHandler.super.getInventory(s);
            }
            @Override public boolean canCraft(EmiRecipe e, dev.emi.emi.api.recipe.handler.EmiCraftContext<NexusMenu> c) {
                return terminal(c.getScreenHandler()) ? c.getInventory().canCraft(e) : StandardRecipeHandler.super.canCraft(e, c);
            }
            @Override public boolean craft(EmiRecipe e, dev.emi.emi.api.recipe.handler.EmiCraftContext<NexusMenu> c) {
                if (!terminal(c.getScreenHandler())) return StandardRecipeHandler.super.craft(e, c);
                net.minecraft.client.Minecraft.getInstance().setScreen(c.getScreen());
                return Terminal.fill(e, c.getAmount());
            }
            @Override public List<Slot> getInputSources(NexusMenu m) {
                if (terminal(m)) return m.slotsOf(NexusMenu.G_MAIN);
                if (station(m) > 0) { List<Slot> own = RecipeSources.of(m); own.addAll(getCraftingSlots(m)); return own; }
                List<Slot> l = RecipeSources.of(m);
                l.addAll(m.slotsOf(NexusMenu.G_CRAFT));
                return l;
            }
            @Override public List<Slot> getCraftingSlots(NexusMenu m) { int n = station(m); return n > 0 ? m.slotsOf(NexusMenu.G_STATION).subList(0, n) : m.slotsOf(NexusMenu.G_CRAFT); }
            @Override public Slot getOutputSlot(NexusMenu m) { return station(m) > 0 ? null : m.slots.get(NexusMenu.RESULT); }
            @Override public boolean supportsRecipe(EmiRecipe e) {
                var player = net.minecraft.client.Minecraft.getInstance().player;
                if (player != null && player.containerMenu instanceof NexusMenu n && n.terminal >= 0) {
                    if (terminal(n)) return Terminal.supports(e);
                    if (n.viewing(NexusMenu.G_TERMINAL)) return false; // a Storage Terminal does not craft
                }
                if (player != null && player.containerMenu instanceof NexusMenu n && n.viewing(NexusMenu.G_STATION)) // a furnace does not craft
                    return station(n) > 0 && e.getCategory().getId().toString().equals(n.stationKind.category) && e.getInputs().size() <= station(n);
                boolean infusing = e.getCategory().getId().toString().equals("flavorbuffs:infusing"); // food and infusion, made in any grid
                if (infusing) return true;
                if (e.getCategory() != VanillaEmiRecipeCategories.CRAFTING || !e.supportsRecipeTree()) return false;
                var p = net.minecraft.client.Minecraft.getInstance().player;
                return p != null && p.containerMenu instanceof NexusMenu m && m.largeGrid() || !(e instanceof EmiCraftingRecipe c) || c.canFit(2, 2);
            }
        });
        // an item that is drawn but lies in no slot: stored in a terminal, found by the search, made by a recipe
        r.addStackProvider(dev.convergence.nexus.client.NexusScreen.class, (s, x, y) -> new dev.emi.emi.api.stack.EmiStackInteraction(dev.emi.emi.api.stack.EmiStack.of(s.itemUnderMouse()), null, false));
    }

    private static final class Terminal {
        static dev.emi.emi.api.recipe.EmiPlayerInventory inventory(NexusMenu m) {
            var t = TerminalCompat.Impl.of(m);
            List<dev.emi.emi.api.stack.EmiStack> l = new java.util.ArrayList<>();
            if (t != null) for (var e : t.entries) l.add(dev.emi.emi.api.stack.EmiStack.of(e.stack(), e.count()));
            for (String g : List.of(NexusMenu.G_MAIN, NexusMenu.G_HOTBAR)) for (Slot s : m.slotsOf(g)) if (s.hasItem()) l.add(dev.emi.emi.api.stack.EmiStack.of(s.getItem()));
            List<Slot> grid = m.slotsOf(NexusMenu.G_TERMINAL_CRAFT);
            for (Slot s : grid.subList(1, grid.size())) if (s.hasItem()) l.add(dev.emi.emi.api.stack.EmiStack.of(s.getItem()));
            return new dev.emi.emi.api.recipe.EmiPlayerInventory(l);
        }
        static boolean supports(EmiRecipe e) { var t = dev.convergence.terminal.TerminalMenu.shownHere; return t != null && dev.convergence.terminal.client.TerminalEmi.supports(t, e); }
        static boolean fill(EmiRecipe e, int amount) { return dev.convergence.terminal.client.TerminalEmi.fill(dev.convergence.terminal.TerminalMenu.shownHere, e, amount); }
    }
}
