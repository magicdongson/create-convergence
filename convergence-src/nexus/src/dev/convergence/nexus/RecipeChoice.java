package dev.convergence.nexus;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

/**
 * Several recipes can fit the same items in a grid; the game takes the first it finds. Here a player says which one is meant.
 * The server keeps the choice and works out the result itself: a chosen recipe counts only while it really fits the grid,
 * so a client can never ask for something the items do not give. Kept until the player leaves.
 */
public final class RecipeChoice {
    private static final int KEEP = 32;
    /** Newest first. Server thread only. */
    private static final Map<UUID, Deque<ResourceLocation>> CHOSEN = new HashMap<>();

    private RecipeChoice() {}

    static void remember(Player p, ResourceLocation id) {
        Deque<ResourceLocation> d = CHOSEN.computeIfAbsent(p.getUUID(), k -> new ArrayDeque<>());
        d.remove(id);
        d.addFirst(id);
        while (d.size() > KEEP) d.removeLast();
    }

    public static void forget(Player p) { CHOSEN.remove(p.getUUID()); }

    /** The newest choice that fits these items, or null. */
    @SuppressWarnings("unchecked")
    public static RecipeHolder<CraftingRecipe> of(Player p, RecipeManager m, CraftingInput in, Level level) {
        Deque<ResourceLocation> d = p instanceof ServerPlayer ? CHOSEN.get(p.getUUID()) : null;
        if (d == null || in.isEmpty()) return null;
        for (ResourceLocation id : d)
            if (m.byKey(id).orElse(null) instanceof RecipeHolder<?> h && h.value() instanceof CraftingRecipe r && r.matches(in, level)) return (RecipeHolder<CraftingRecipe>) h;
        return null;
    }

    /** For the mixins: the choice, else what the menu would have found. {@code args} are those of RecipeManager.getRecipeFor. */
    @SuppressWarnings("rawtypes")
    public static Optional find(Player p, RecipeManager m, Object in, Level level, Operation<Optional> usual, Object... args) {
        if (p instanceof ServerPlayer && in instanceof CraftingInput c) {
            RecipeHolder<CraftingRecipe> h = of(p, m, c, level);
            if (h != null) return Optional.of(h);
        }
        return usual.call(args);
    }

    /** Whose menu it is, from the inventory slots every such menu has. */
    public static Player owner(AbstractContainerMenu menu) {
        for (int i = menu.slots.size() - 1; i >= 0; i--) if (menu.slots.get(i).container instanceof Inventory inv) return inv.player;
        return null;
    }

    /** The player's button. An id that is no crafting recipe is ignored. */
    public static void choose(ServerPlayer p, int menuId, ResourceLocation id) {
        AbstractContainerMenu m = p.containerMenu;
        if (m.containerId != menuId || p.isSpectator() || !m.stillValid(p)) return;
        if (!(p.server.getRecipeManager().byKey(id).map(RecipeHolder::value).orElse(null) instanceof CraftingRecipe)) return;
        remember(p, id);
        Set<CraftingContainer> grids = new LinkedHashSet<>();
        for (Slot s : m.slots) if (s.container instanceof CraftingContainer c) grids.add(c);
        for (CraftingContainer c : grids) c.setItem(0, c.getItem(0)); // the grid tells its menu, whichever that is, and the menu looks for the result again
        m.broadcastChanges();
    }
}
