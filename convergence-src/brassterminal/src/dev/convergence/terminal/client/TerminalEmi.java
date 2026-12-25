package dev.convergence.terminal.client;

import dev.convergence.terminal.BrassTerminal;
import dev.convergence.terminal.StorageNetwork;
import dev.convergence.terminal.TerminalMenu;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;

/** EMI's "+" fills a Crafting Terminal from the whole network, and EMI's list of craftable things counts what is stored. */
@EmiEntrypoint
public final class TerminalEmi implements EmiPlugin {
    @Override
    public void register(EmiRegistry r) {
        r.addRecipeHandler(BrassTerminal.TERMINAL_MENU.get(), new EmiRecipeHandler<TerminalMenu>() {
            @Override public EmiPlayerInventory getInventory(AbstractContainerScreen<TerminalMenu> s) { return inventory(s.getMenu()); }
            @Override public boolean supportsRecipe(EmiRecipe e) {
                var p = Minecraft.getInstance().player;
                return p != null && p.containerMenu instanceof TerminalMenu m && supports(m, e);
            }
            @Override public boolean canCraft(EmiRecipe e, EmiCraftContext<TerminalMenu> c) { return c.getInventory().canCraft(e); }
            @Override public boolean craft(EmiRecipe e, EmiCraftContext<TerminalMenu> c) {
                Minecraft.getInstance().setScreen(c.getScreen());
                return fill(c.getScreenHandler(), e, c.getAmount());
            }
        });
        r.addStackProvider(TerminalScreen.class, (s, x, y) -> new EmiStackInteraction(EmiStack.of(s.stackAt(x, y)), null, false));
    }

    public static boolean supports(TerminalMenu m, EmiRecipe e) {
        return m.crafting && e.getCategory() == VanillaEmiRecipeCategories.CRAFTING && e.supportsRecipeTree() && e.getId() != null && TerminalMenu.serverIsNew();
    }

    /** What the network, the inventory and the grid hold together. */
    public static EmiPlayerInventory inventory(TerminalMenu m) {
        List<ItemStack> own = new ArrayList<>(m.player().getInventory().items);
        own.addAll(m.gridItems());
        List<EmiStack> l = new ArrayList<>();
        for (StorageNetwork.Entry e : m.entries) l.add(EmiStack.of(e.stack(), e.count()));
        for (ItemStack s : own) if (!s.isEmpty()) l.add(EmiStack.of(s));
        return new EmiPlayerInventory(l);
    }

    public static boolean fill(TerminalMenu m, EmiRecipe e, int amount) {
        var real = e.getBackingRecipe();
        m.sendFill(real != null ? real.id() : e.getId(), amount > 1);
        return true;
    }
}
