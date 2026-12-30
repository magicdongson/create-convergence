package dev.convergence.classes;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.mcreator.throwback.init.ThrowbackModAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** From classes_gear.json: which armor of the pack belongs to which class and what each piece adds, and the damage and speed of Throwback's melee weapons. */
final class Gear {
    private record Gift(Holder<Attribute> attribute, double amount, Operation how) {}
    private record Blade(double damage, double speed) {}

    private static Map<Item, List<Gift>> gifts;
    private static Map<Item, Blade> blades;
    private static Map<Item, Double> shots;

    private Gear() {}

    private static void load() {
        if (gifts != null) return;
        var g = new IdentityHashMap<Item, List<Gift>>();
        var b = new IdentityHashMap<Item, Blade>();
        var json = Classes.json("classes_gear.json");
        for (var en : json.getAsJsonArray("sets")) {
            var set = en.getAsJsonObject();
            var list = new ArrayList<Gift>();
            for (var a : set.getAsJsonObject("each_piece").entrySet()) {
                boolean plain = a.getKey().startsWith("+");
                BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(plain ? a.getKey().substring(1) : a.getKey()))
                        .ifPresent(h -> list.add(new Gift(h, a.getValue().getAsDouble(), plain ? Operation.ADD_VALUE : Operation.ADD_MULTIPLIED_TOTAL)));
            }
            for (var id : set.getAsJsonArray("items")) item(id.getAsString(), i -> g.computeIfAbsent(i, x -> new ArrayList<>()).addAll(list));
        }
        for (var w : json.getAsJsonObject("weapons").entrySet()) {
            var n = w.getValue().getAsJsonArray();
            item(w.getKey(), i -> b.put(i, new Blade(n.get(0).getAsDouble(), n.get(1).getAsDouble())));
        }
        var c = new IdentityHashMap<Item, Double>();
        for (var w : json.getAsJsonObject("shots").entrySet()) item(w.getKey(), i -> c.put(i, w.getValue().getAsDouble()));
        blades = b;
        shots = c;
        gifts = g;
    }

    /** A mod that is not installed is no fault; a wrong name in one that is, is. */
    private static void item(String id, java.util.function.Consumer<Item> then) {
        var r = ResourceLocation.parse(id);
        BuiltInRegistries.ITEM.getOptional(r).ifPresentOrElse(then, () -> { if (net.neoforged.fml.ModList.get().isLoaded(r.getNamespace())) Classes.LOG.error("no such item {}", id); });
    }

    @SubscribeEvent
    static void started(ServerStartedEvent e) { load(); Classes.LOG.info("classes: {} pieces of armor belong to a class, {} weapons with numbers of the pack", gifts.size(), blades.size()); }

    @SubscribeEvent(priority = EventPriority.LOW)
    static void attributes(ItemAttributeModifierEvent e) {
        load();
        ItemStack stack = e.getItemStack();
        Blade b = blades.get(stack.getItem());
        if (b != null) {
            e.replaceModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, b.damage - 1, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            e.replaceModifier(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, b.speed - 4, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        Double shot = shots.get(stack.getItem());
        if (shot != null) for (var a : List.of(ThrowbackModAttributes.MAGIC_DAMAGE, ThrowbackModAttributes.RANGED_DAMAGE))
            if (e.removeIf(m -> m.attribute().is(a) && m.modifier().operation() == Operation.ADD_VALUE)) e.addModifier(a, new AttributeModifier(Classes.id("shot"), shot, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        List<Gift> list = gifts.get(stack.getItem());
        if (list == null) return;
        var worn = Equipable.get(stack);
        if (worn == null) return;
        // one name per slot, or two pieces would replace each other
        var id = Classes.id("gear_" + worn.getEquipmentSlot().getName());
        for (Gift g : list) e.addModifier(g.attribute, new AttributeModifier(id, g.amount, g.how), EquipmentSlotGroup.bySlot(worn.getEquipmentSlot()));
    }
}
