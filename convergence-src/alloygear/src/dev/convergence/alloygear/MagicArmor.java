package dev.convergence.alloygear;

import com.google.gson.JsonElement;
import com.hollingsworth.arsnouveau.common.items.data.ArmorPerkHolder;
import com.hollingsworth.arsnouveau.api.util.PerkUtil;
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
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.fml.ModList;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Armor of one magic mod helps the others too, from alloygear_magic.json: Thaumaturge's robes give mana and spell power, the robes of both mana regeneration, the robes of
 * Iron's Spells and Ars Nouveau make vis cheaper. The Boots of the Traveller, which had nothing for any of them, give all three. Added where the game asks an item for its attributes, so existing items follow.
 */
final class MagicArmor {
    /** One amount, or one for each tier of Ars armor. Without an attribute: the power of whichever school the piece already helps. */
    private record Gift(Holder<Attribute> attribute, double[] amounts, Operation operation) {
        double amount(int tier) { return amounts[Math.clamp(tier, 0, amounts.length - 1)]; }

        boolean is(ItemAttributeModifiers.Entry entry) {
            if (entry.modifier().operation() != operation) return false;
            if (attribute != null) return entry.attribute().is(attribute);
            var key = entry.attribute().unwrapKey().orElse(null);
            return key != null && key.location().getPath().endsWith("_spell_power");
        }
    }

    private static final boolean ARS = ModList.get().isLoaded("ars_nouveau");

    private static Map<Item, List<Gift>> gifts;
    /** Pieces that lose the fixed regeneration of Ars. */
    private static final Set<Item> NO_FLAT = Collections.newSetFromMap(new IdentityHashMap<>());

    static void register() {
        // after the mods and the other lists of the pack, so their lines are there to join
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MagicArmor::attributes);
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> AlloyGear.LOG.info("magic armor: {} pieces help the other magic mods", gifts().size()));
    }

    private static Map<Item, List<Gift>> gifts() {
        if (gifts != null) return gifts;
        Map<Item, List<Gift>> all = new IdentityHashMap<>();
        for (var en : AlloyGear.json("alloygear_magic.json").getAsJsonArray("sets")) {
            var set = en.getAsJsonObject();
            List<Gift> list = new ArrayList<>();
            if (set.has("mana")) add(list, "irons_spellbooks:max_mana", amounts(set.get("mana"), 1), Operation.ADD_VALUE);
            if (set.has("power")) add(list, "irons_spellbooks:spell_power", amounts(set.get("power"), 100), Operation.ADD_MULTIPLIED_BASE);
            if (set.has("school")) list.add(new Gift(null, amounts(set.get("school"), 100), Operation.ADD_MULTIPLIED_BASE));
            if (set.has("regen")) add(list, "irons_spellbooks:mana_regen", amounts(set.get("regen"), 100), Operation.ADD_MULTIPLIED_BASE);
            if (set.has("vis")) add(list, "thaumaturge:vis_discount", amounts(set.get("vis"), 100), Operation.ADD_VALUE);
            for (var id : set.getAsJsonArray("items")) {
                BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id.getAsString())).ifPresentOrElse(i -> { all.put(i, list); if (set.has("flat_regen") && !set.get("flat_regen").getAsBoolean()) NO_FLAT.add(i); },
                        () -> AlloyGear.LOG.warn("magic armor: no such item {}", id.getAsString()));
            }
        }
        return gifts = all;
    }

    private static double[] amounts(JsonElement value, double by) {
        return value.isJsonArray() ? value.getAsJsonArray().asList().stream().mapToDouble(v -> v.getAsDouble() / by).toArray() : new double[] {value.getAsDouble() / by};
    }

    private static void add(List<Gift> list, String attribute, double[] amount, Operation operation) {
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
        int tier = ARS && PerkUtil.getPerkHolder(stack) instanceof ArmorPerkHolder perks ? perks.getTier() : 0;
        if (NO_FLAT.contains(stack.getItem())) for (var entry : List.copyOf(e.getModifiers())) {
            // only the piece's own number; threads and enchantments have other names and stay
            var own = entry.modifier().id();
            if (own.getNamespace().equals("ars_nouveau") && own.getPath().startsWith("mana_regen_armor_")) e.removeModifier(entry.attribute(), own);
        }
        for (Gift g : list) {
            // the piece's own line takes the number, so the tooltip shows one line with the sum
            var own = e.getModifiers().stream().filter(g::is).findFirst().orElse(null);
            if (own != null) e.replaceModifier(own.attribute(), new AttributeModifier(own.modifier().id(), own.modifier().amount() + g.amount(tier), g.operation), own.slot());
            else if (g.attribute != null) e.addModifier(g.attribute, new AttributeModifier(id, g.amount(tier), g.operation), EquipmentSlotGroup.bySlot(worn.getEquipmentSlot()));
        }
    }

    private MagicArmor() {}
}
