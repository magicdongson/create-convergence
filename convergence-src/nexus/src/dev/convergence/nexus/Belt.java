package dev.convergence.nexus;

import dev.convergence.nexus.net.Net;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Pickaxe, shovel, sword, axe, hoe and knife, each in a Curios slot of its own, and the extra hotbar slot that holds one of them.
 * The tool never moves: while the extra slot is selected, the inventory answers with the stack in the Curios slot when it is asked for
 * the held item (mixins InventoryMixin and PlayerMixin). So there is one stack at all times and nothing to copy, lose or give back.
 */
public final class Belt {
    public enum Kind {
        PICKAXE(ItemTags.PICKAXES, ItemAbilities.PICKAXE_DIG), SHOVEL(ItemTags.SHOVELS, ItemAbilities.SHOVEL_DIG), SWORD(ItemTags.SWORDS, ItemAbilities.SWORD_SWEEP),
        AXE(ItemTags.AXES, ItemAbilities.AXE_DIG), HOE(ItemTags.HOES, ItemAbilities.HOE_DIG), KNIFE(null, null);

        public final String id = name().toLowerCase(java.util.Locale.ROOT), slot = SLOT + id;
        private final TagKey<Item> tag;
        private final ItemAbility does;

        Kind(TagKey<Item> tag, ItemAbility does) { this.tag = tag; this.does = does; }

        public boolean fits(ItemStack s) {
            if (s.isEmpty()) return false;
            if (this == KNIFE) return knife(s);
            return (s.is(tag) || s.canPerformAction(does)) && !(this == SWORD && knife(s));
        }
    }

    /** What the inventory remembers: the number of the held tool slot, or -1 while a normal hotbar slot is selected. */
    public interface Holder {
        int nexus$belt();
        void nexus$belt(int n);
    }

    public static final String SLOT = "nexus_tool_";
    /** Every cooking mod adds its knives to one or more of these. */
    private static final java.util.List<TagKey<Item>> KNIVES = java.util.stream.Stream.of("farmersdelight:tools/knives", "c:tools/knife", "c:tools/knives")
            .map(t -> TagKey.create(Registries.ITEM, ResourceLocation.parse(t))).toList();
    private static final boolean CURIOS = ModList.get().isLoaded("curios");

    private Belt() {}

    private static boolean knife(ItemStack s) { return KNIVES.stream().anyMatch(s::is); }

    /** Position among the tool slots, or -1 for any other Curios slot. */
    public static int order(String slot) {
        for (Kind k : Kind.values()) if (k.slot.equals(slot)) return k.ordinal();
        return -1;
    }

    static void register() { Slots.register(); }

    /** The selected tool slot, or -1. */
    public static int selected(Player p) { return ((Holder) p.getInventory()).nexus$belt(); }
    public static boolean active(Player p) { return selected(p) >= 0; }

    /** The tool itself, not a copy. */
    public static ItemStack get(Player p, int n) { return CURIOS && n >= 0 && n < Kind.values().length ? Slots.get(p, Kind.values()[n]) : ItemStack.EMPTY; }

    /** Whether the player wants to see it on the body: the eye on the slot. */
    public static boolean visible(Player p, Kind k) { return CURIOS && Slots.visible(p, k); }

    public static ItemStack held(Player p) { return get(p, selected(p)); }

    /** Changes the held item. What does not belong in the slot, such as something a command puts in the hand, goes to the inventory. */
    public static void setHeld(Player p, ItemStack s) {
        int n = selected(p);
        if (!CURIOS || n < 0) return;
        boolean fits = s.isEmpty() || Kind.values()[n].fits(s);
        if (!Slots.set(p, Kind.values()[n], fits ? s : ItemStack.EMPTY)) fits = false;
        if (!fits && !p.level().isClientSide && !p.getInventory().add(s)) p.drop(s, false);
    }

    /** Takes some of the held item, for code that names it by its hotbar place. */
    public static ItemStack takeHeld(net.minecraft.world.entity.player.Inventory inv, int slot, int n) {
        if (slot != inv.selected || !active(inv.player)) return inv.removeItem(slot, n);
        ItemStack s = held(inv.player), out = s.isEmpty() ? ItemStack.EMPTY : s.split(n);
        if (s.isEmpty()) setHeld(inv.player, ItemStack.EMPTY);
        return out;
    }

    /** Selects a tool slot, or with -1 the normal hotbar again. The other side is told. */
    public static void select(Player p, int n) {
        if (selected(p) == n) return;
        if (p.level().isClientSide) {
            if (!p.isLocalPlayer() || !dev.convergence.nexus.client.BeltClient.send(n)) return;
            put(p, n);
        } else if (p instanceof ServerPlayer sp) {
            put(p, n);
            sync(sp);
        }
    }

    /** Only this side. */
    public static void put(Player p, int n) {
        if (n < -1 || n >= Kind.values().length || !CURIOS || selected(p) == n) return;
        if (p.isUsingItem() && p.getUsedItemHand() == InteractionHand.MAIN_HAND) p.stopUsingItem();
        ((Holder) p.getInventory()).nexus$belt(n);
    }

    private static void sync(ServerPlayer p) { Net.toPlayer(p, new Net.Belt(selected(p))); }

    // the client gets a new player object each time, the server only after death
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p); }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p); }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p); }

    /** The offhand key trades both hands. A torch cannot go into the pickaxe slot, so then nothing happens. */
    @SubscribeEvent
    public static void swap(LivingSwapItemsEvent.Hands e) {
        if (e.getEntity() instanceof Player p && active(p) && !e.getItemSwappedToMainHand().isEmpty() && !Kind.values()[selected(p)].fits(e.getItemSwappedToMainHand())) e.setCanceled(true);
    }

    /** All that names a type of Curios. Not in Belt itself: the event bus looks at every method of Belt, also those the compiler makes of a lambda, and the game stopped without Curios. */
    private static final class Slots {
        static void register() {
            top.theillusivec4.curios.api.CuriosApi.registerCurioPredicate(Nexus.rl("belt"), r -> {
                int n = order(r.slotContext().identifier());
                return n >= 0 && Kind.values()[n].fits(r.stack());
            });
        }

        private static top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler of(Player p, Kind k) {
            var h = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).flatMap(i -> i.getStacksHandler(k.slot)).orElse(null);
            return h == null || h.getStacks().getSlots() == 0 ? null : h.getStacks();
        }

        static ItemStack get(Player p, Kind k) {
            var h = of(p, k);
            return h == null ? ItemStack.EMPTY : h.getStackInSlot(0);
        }

        static boolean visible(Player p, Kind k) {
            var h = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).flatMap(i -> i.getStacksHandler(k.slot)).orElse(null);
            return h != null && (h.getRenders().isEmpty() || h.getRenders().get(0));
        }

        static boolean set(Player p, Kind k, ItemStack s) {
            var h = of(p, k);
            if (h == null) return false;
            h.setStackInSlot(0, s);
            return true;
        }
    }
}
