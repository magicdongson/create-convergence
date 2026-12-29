package dev.convergence.handfit;

import lain.mods.cos.api.CosArmorAPI;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** The chestplate as Cosmetic Armor shows it: another one, or none. Only for as long as the hands are drawn. */
public final class Sleeves {
    private static final boolean ON = ModList.get().isLoaded("cosmeticarmorreworked") && ModList.get().isLoaded("punchy");
    private static final int CHEST = 2;

    /** The real chestplate if it was changed, else null. */
    public static ItemStack dress(Player p) {
        if (!ON) return null;
        var armor = p.getInventory().armor; ItemStack real = armor.get(CHEST), shown = Cosmetic.chest(p, real);
        if (shown == real) return null;
        armor.set(CHEST, shown);
        return real;
    }
    public static void undress(Player p, ItemStack real) { if (real != null) p.getInventory().armor.set(CHEST, real); }

    private static final class Cosmetic {
        static ItemStack chest(Player p, ItemStack real) {
            var c = CosArmorAPI.getCAStacksClient(p.getUUID());
            if (c.isSkinArmor(CHEST)) return ItemStack.EMPTY;
            ItemStack s = c.getStackInSlot(CHEST);
            return s.isEmpty() ? real : s;
        }
    }
}
