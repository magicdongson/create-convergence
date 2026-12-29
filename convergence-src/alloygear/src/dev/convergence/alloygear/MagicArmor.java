package dev.convergence.alloygear;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Armor of one magic mod helps the others too, from alloygear_magic.json: Thaumaturge's robes give mana and spell power, the robes of
 * Iron's Spells and Ars Nouveau make vis cheaper. The Boots of the Traveller, which had nothing for any of them, give all three. Added where the game asks an item for its attributes, so existing items follow.
 */
final class MagicArmor {
    private record Gift(Holder<Attribute> attribute, double amount, Operation operation) {}

    private static Map<Item, List<Gift>> gifts;

    static void register() {
        NeoForge.EVENT_BUS.addListener(MagicArmor::attributes);
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> AlloyGear.LOG.info("magic armor: {} pieces help the other magic mods", gifts().size()));
    }

    private static Map<Item, List<Gift>> gifts() {
        if (gifts != null) return gifts;
        Map<Item, List<Gift>> all = new IdentityHashMap<>();
        for (var en : AlloyGear.json("alloygear_magic.json").getAsJsonArray("sets")) {
            var set = en.getAsJsonObject();
            List<Gift> list = new ArrayList<>();
            if (set.has("mana")) add(list, "irons_spellbooks:max_mana", set.get("mana").getAsDouble(), Operation.ADD_VALUE);
            if (set.has("power")) add(list, "irons_spellbooks:spell_power", set.get("power").getAsDouble() / 100, Operation.ADD_MULTIPLIED_BASE);
            if (set.has("vis")) add(list, "thaumaturge:vis_discount", set.get("vis").getAsDouble() / 100, Operation.ADD_VALUE);
            for (var id : set.getAsJsonArray("items")) {
                BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id.getAsString())).ifPresentOrElse(i -> all.put(i, list),
                        () -> AlloyGear.LOG.warn("magic armor: no such item {}", id.getAsString()));
            }
        }
        return gifts = all;
    }

    private static void add(List<Gift> list, String attribute, double amount, Operation operation) {
        BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(attribute)).ifPresent(h -> list.add(new Gift(h, amount, operation)));
    }

    private static void attributes(ItemAttributeModifierEvent e) {
        ItemStack stack = e.getItemStack();
        List<Gift> list = gifts().get(stack.getItem());
        if (list == null) return;
        var worn = Equipable.get(stack);
        if (worn == null) return;
        // one name per slot, or two pieces would replace each other
        var id = ResourceLocation.fromNamespaceAndPath("alloygear", "magic_" + worn.getEquipmentSlot().getName());
        for (Gift g : list) e.addModifier(g.attribute, new AttributeModifier(id, g.amount, g.operation), EquipmentSlotGroup.bySlot(worn.getEquipmentSlot()));
    }

    private MagicArmor() {}
}
