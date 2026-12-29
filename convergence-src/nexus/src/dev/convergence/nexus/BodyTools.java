package dev.convergence.nexus;

import java.util.Arrays;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;

/**
 * Weapon Master shows the nine hotbar places on the body, each at a place of its own. The tools in the tool slots take the places that
 * the hotbar leaves empty, so two things never hang at the same spot. Weapon Master reads this instead of the hotbar: on the client for
 * the player's own body, on the server for what it tells the others.
 */
public final class BodyTools {
    /** What Weapon Master sees: nine stacks, and which of them is in the hand, or -1. */
    public record View(ItemStack[] bar, int selected) {
        public ItemStack get(Inventory inv, int slot) { return slot >= 0 && slot < bar.length ? bar[slot] : inv.getItem(slot); }
    }

    /** Who gets a place first when there are too few, and the place each likes best: sword and pickaxe crossed on the back, the others at the hips. */
    private static final Belt.Kind[] ORDER = {Belt.Kind.SWORD, Belt.Kind.AXE, Belt.Kind.PICKAXE, Belt.Kind.SHOVEL, Belt.Kind.KNIFE, Belt.Kind.HOE};
    private static final int[] BEST = {0, 4, 1, 5, 3, 2};

    private BodyTools() {}

    /** @param shown which places the player has switched on in Weapon Master, 1 for on */
    public static View view(Player p, String whitelist, String blacklist, int[] shown) {
        Inventory inv = p.getInventory();
        ItemStack[] bar = new ItemStack[9];
        boolean[] free = new boolean[9];
        for (int i = 0; i < 9; i++) {
            bar[i] = inv.getItem(i);
            free[i] = shown[i] == 1 && !drawn(bar[i], whitelist, blacklist);
        }
        int[] at = new int[ORDER.length];
        Arrays.fill(at, -1);
        // everyone's best place first, or the axe could take the place of the shovel
        for (int round = 0; round < 2; round++)
            for (int k = 0; k < ORDER.length; k++) {
                if (at[k] >= 0) continue;
                ItemStack s = Belt.get(p, ORDER[k].ordinal());
                if (!drawn(s, whitelist, blacklist) || !Belt.visible(p, ORDER[k]) || twice(inv, s, shown)) continue;
                int spot = round == 0 ? free[BEST[k]] ? BEST[k] : -1 : first(free);
                if (spot < 0) continue;
                at[k] = spot;
                free[spot] = false;
                bar[spot] = s;
            }
        int held = Belt.selected(p), selected = held < 0 ? inv.selected : -1;
        for (int k = 0; k < ORDER.length; k++) {
            if (at[k] < 0) continue;
            if (held < 0 && at[k] == inv.selected) selected = -1; // a tool hangs where the torch in the hand would
            if (ORDER[k].ordinal() == held) selected = at[k];
        }
        return new View(bar, selected);
    }

    private static int first(boolean[] free) {
        for (int i = 0; i < free.length; i++) if (free[i]) return i;
        return -1;
    }

    /** The same pickaxe in the hotbar and in the tool slot is shown once. */
    private static boolean twice(Inventory inv, ItemStack s, int[] shown) {
        for (int i = 0; i < 9; i++) if (shown[i] == 1 && inv.getItem(i).is(s.getItem())) return true;
        return false;
    }

    /** Whether Weapon Master draws this item at all. */
    public static boolean drawn(ItemStack s, String whitelist, String blacklist) {
        if (s.isEmpty() || listed(s, blacklist)) return false;
        var i = s.getItem();
        return i instanceof ShieldItem || i instanceof BannerItem || i instanceof BowItem || i instanceof CrossbowItem || i.getClass() == TridentItem.class
                || (tool(i) || i instanceof MaceItem) && !(i instanceof Equipable) || listed(s, whitelist);
    }

    /** Weapon Master only knows the game's own class for tools. The Incinerator and others are plain items to it, though they go into a tool slot. */
    public static boolean tool(Object item) {
        if (item instanceof TieredItem) return true;
        if (!(item instanceof Item i)) return false;
        ItemStack s = i.getDefaultInstance();
        for (Belt.Kind k : ORDER) if (k.fits(s)) return true;
        return false;
    }

    private static boolean listed(ItemStack s, String list) {
        if (list == null) return false;
        String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        for (String l : list.split(",")) if (l.equals(path)) return true;
        return false;
    }
}
