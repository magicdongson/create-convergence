package dev.convergence.nexus;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** Instruments with a slot of their own. The slots are Curios slots from data/nexus/curios, so Curios stores, syncs and drops them;
    which item fits is the item tag curios:nexus_NAME. Without Curios the tools only work from the inventory. */
public final class Tools {
    public enum Tool {
        COMPASS, MAP, CLOCK, CALENDAR, THERMOMETER, SPEEDOMETER, WIND;

        public final String id = name().toLowerCase(java.util.Locale.ROOT);
        public final String slot = SLOT + id;
        public final TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("curios", slot));
    }

    /** Start of the Curios slot names. */
    public static final String SLOT = "nexus_";
    private static final boolean CURIOS = ModList.get().isLoaded("curios");

    private Tools() {}

    /** Position among the tool slots, or -1 for any other Curios slot. */
    public static int order(String slot) {
        for (Tool t : Tool.values()) if (t.slot.equals(slot)) return t.ordinal();
        return -1;
    }

    /** The equipped tool, in its own slot or in any other that takes it (a thermometer also fits the belt), else one carried in the inventory or offhand, else empty. */
    public static ItemStack find(Player p, Tool t) {
        if (CURIOS) {
            ItemStack s = Slots.find(p, t);
            if (!s.isEmpty()) return s;
        }
        if (p.getOffhandItem().is(t.tag)) return p.getOffhandItem();
        for (ItemStack s : p.getInventory().items) if (s.is(t.tag)) return s;
        return ItemStack.EMPTY;
    }

    public static boolean has(Player p, Tool t) { return !find(p, t).isEmpty(); }

    private static final class Slots {
        static ItemStack find(Player p, Tool t) {
            var worn = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElse(null);
            if (worn == null) return ItemStack.EMPTY;
            var own = worn.getCurios().get(t.slot);
            if (own != null) for (int i = 0; i < own.getStacks().getSlots(); i++) if (!own.getStacks().getStackInSlot(i).isEmpty()) return own.getStacks().getStackInSlot(i);
            for (var h : worn.getCurios().values()) if (h != own) for (int i = 0; i < h.getStacks().getSlots(); i++) if (h.getStacks().getStackInSlot(i).is(t.tag)) return h.getStacks().getStackInSlot(i);
            return ItemStack.EMPTY;
        }
    }
}
