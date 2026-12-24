package dev.convergence.nexus;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Guide books with a slot of their own. Like the tools these are Curios slots from data/nexus/curios, made by tools/nexus_books.py from the same list. */
public final class Books {
    /** Slot name without {@link #SLOT}, the item, and for readers shared by several mods which book it holds ("component=value"). */
    public record Book(String id, ResourceLocation item, String component, String value, List<String> also) {
        public boolean exists() { return BuiltInRegistries.ITEM.containsKey(item); }

        public boolean is(ItemStack s) {
            var k = BuiltInRegistries.ITEM.getKey(s.getItem());
            if (s.isEmpty() || !k.equals(item) && !also.contains(k.toString())) return false;
            return component == null || value.equals(held(s));
        }

        private String held(ItemStack s) {
            var type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse(component));
            return type == null ? "" : String.valueOf(s.get(type));
        }

        /** What the empty slot shows. */
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ItemStack sample() {
            ItemStack s = new ItemStack(BuiltInRegistries.ITEM.get(item));
            if (component != null && BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse(component)) instanceof net.minecraft.core.component.DataComponentType t)
                s.set(t, ResourceLocation.parse(value));
            return s;
        }
    }

    public static final String SLOT = "nexus_book_";
    public static final List<Book> ALL = List.of(
            of("quests", "ftbquests:book"),
            of("engineer", "immersiveengineering:manual"),
            of("thaumonomicon", "thaumaturge:thaumonomicon", "thaumaturge:thaumonomicon_cheat", "thaumaturge:thaumonomicon_linking", "thaumaturge:thaumonomicon_sharing"),
            of("ars", "ars_nouveau:worn_notebook"),
            held("irons", "patchouli:guide_book", "patchouli:book", "irons_spellbooks:iss_guide_book"),
            of("occultism", "occultism:dictionary_of_spirits"),
            held("horses", "modonomicon:modonomicon", "modonomicon:book_id", "icys-better-horses:stable_handbook"),
            of("dinosaurs", "ec_ad:guidebook"),
            of("weather", "aeronauticswinds:event_journal"),
            of("upfall", "upfall:sky_almanac"),
            of("monsters", "legendary_monsters:guide_book"),
            of("remnants", "ancient_remnants:monolith_codex"));

    private Books() {}

    private static Book of(String id, String item, String... also) { return new Book(id, ResourceLocation.parse(item), null, null, List.of(also)); }
    private static Book held(String id, String item, String component, String value) { return new Book(id, ResourceLocation.parse(item), component, value, List.of()); }

    /** The book a Curios slot is for, or null. */
    public static Book bySlot(String slot) {
        if (slot.startsWith(SLOT)) for (Book b : ALL) if (b.id.equals(slot.substring(SLOT.length()))) return b;
        return null;
    }

    /** Position among the book slots, or -1 for any other slot and for books whose mod is missing. */
    public static int order(String slot) {
        Book b = bySlot(slot);
        return b == null || !b.exists() ? -1 : ALL.indexOf(b);
    }

    /** The items a slot takes are decided here and not by a tag, because one item can be the book of several mods. */
    static void register() {
        top.theillusivec4.curios.api.CuriosApi.registerCurioPredicate(Nexus.rl("book"), r -> {
            Book b = bySlot(r.slotContext().identifier());
            return b != null && b.is(r.stack());
        });
    }

    /**
     * Uses a book as if it were in the hand; every mod opens its reader from there, some on the client and some on the server.
     * The hand holds a copy only while the book is used, so neither the book nor the held item can change.
     */
    public static void read(Player p, ItemStack book) {
        var inv = p.getInventory();
        int at = inv.selected;
        ItemStack held = inv.items.get(at);
        inv.items.set(at, book.copy());
        try {
            book.copy().use(p.level(), p, InteractionHand.MAIN_HAND);
        } catch (Throwable t) {
            Nexus.LOG.warn("Nexus: {} could not be opened", book, t);
        } finally {
            inv.items.set(at, held);
        }
    }

    static void read(ServerPlayer p, NexusMenu menu, int n) {
        var l = menu.slotsOf(NexusMenu.G_BOOKS);
        if (n >= 0 && n < l.size() && l.get(n).hasItem()) read(p, l.get(n).getItem());
    }
}
