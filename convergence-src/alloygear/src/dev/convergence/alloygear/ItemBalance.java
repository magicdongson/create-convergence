package dev.convergence.alloygear;

import com.google.gson.JsonArray;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Damage, speed, armor and toughness of other mods' items, from alloygear_balance.json. The numbers are swapped where the game asks an
 * item for its attributes, so tooltip and fight agree and existing items follow. An item whose own value is not the one the
 * list expects is left alone.
 */
final class ItemBalance {
    /** One changed number. {@code hand} is what the player has without an item; the tooltip adds it to weapons. */
    private record Change(Holder<Attribute> attribute, ResourceLocation id, double hand, double was, double now) {}

    private static Map<Item, List<Change>> changes;

    static void register() {
        // after Legendary Monsters, which hands out its weapons' numbers in the same event
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, ItemBalance::attributes);
        NeoForge.EVENT_BUS.addListener(ItemBalance::started);
    }

    private static Map<Item, List<Change>> changes() {
        if (changes != null) return changes;
        Map<Item, List<Change>> all = new IdentityHashMap<>();
        for (var en : AlloyGear.json("alloygear_balance.json").getAsJsonObject("items").entrySet()) {
            var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(en.getKey())).orElse(null);
            if (item == null) continue;
            List<Change> list = new ArrayList<>();
            for (var value : en.getValue().getAsJsonObject().entrySet()) {
                JsonArray pair = value.getValue().getAsJsonArray();
                double was = pair.get(0).getAsDouble(), now = pair.get(1).getAsDouble();
                list.add(switch (value.getKey()) {
                    case "damage" -> new Change(Attributes.ATTACK_DAMAGE, Item.BASE_ATTACK_DAMAGE_ID, 1, was, now);
                    case "speed" -> new Change(Attributes.ATTACK_SPEED, Item.BASE_ATTACK_SPEED_ID, 4, was, now);
                    case "armor" -> new Change(Attributes.ARMOR, worn(item), 0, was, now);
                    case "toughness" -> new Change(Attributes.ARMOR_TOUGHNESS, worn(item), 0, was, now);
                    default -> throw new IllegalStateException("alloygear_balance.json: " + value.getKey());
                });
            }
            all.put(item, list);
        }
        return changes = all;
    }

    /** The game gives armor and toughness of a piece the same name. */
    private static ResourceLocation worn(Item item) { return ResourceLocation.withDefaultNamespace("armor." + ((ArmorItem) item).getType().getName()); }

    private static void attributes(ItemAttributeModifierEvent e) {
        List<Change> list = changes().get(e.getItemStack().getItem());
        if (list == null) return;
        for (ItemAttributeModifiers.Entry entry : List.copyOf(e.getModifiers())) {
            AttributeModifier own = entry.modifier();
            for (Change c : list) {
                if (own.is(c.id) && entry.attribute().is(c.attribute) && same(own.amount() + c.hand, c.was)) {
                    e.replaceModifier(entry.attribute(), new AttributeModifier(c.id, c.now - c.hand, own.operation()), entry.slot());
                }
            }
        }
    }

    private static boolean same(double a, double b) { return Math.abs(a - b) < 0.005; }

    /** Says in the log whether every change took hold, since a mod update can move a number without any error. */
    private static void started(ServerStartedEvent e) {
        TreeSet<String> failed = new TreeSet<>();
        int items = 0;
        for (String id : AlloyGear.json("alloygear_balance.json").getAsJsonObject("items").keySet()) {
            ResourceLocation rl = ResourceLocation.parse(id);
            if (!ModList.get().isLoaded(rl.getNamespace())) continue;
            var item = BuiltInRegistries.ITEM.getOptional(rl).orElse(null);
            if (item == null) { failed.add(id + " (no such item)"); continue; }
            items++;
            var modifiers = new ItemStack(item).getAttributeModifiers().modifiers();
            for (Change c : changes().get(item)) {
                boolean set = modifiers.stream().anyMatch(m -> m.modifier().is(c.id) && m.attribute().is(c.attribute) && same(m.modifier().amount() + c.hand, c.now));
                if (!set) failed.add(id + " " + c.attribute.getRegisteredName() + " (expected " + c.was + " before the change)");
            }
        }
        if (failed.isEmpty()) AlloyGear.LOG.info("balance: {} items changed", items);
        else AlloyGear.LOG.warn("balance: left alone because the mod's own value differs: {}", String.join(", ", failed));
    }

    private ItemBalance() {}
}
