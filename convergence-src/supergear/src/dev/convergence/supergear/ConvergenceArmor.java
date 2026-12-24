package dev.convergence.supergear;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Unbreakable;

/** One piece. What it does by itself are attributes here; flight, night vision, breathing and the set are in Powers. */
public class ConvergenceArmor extends ArmorItem {
    private ItemAttributeModifiers attributes;

    public ConvergenceArmor(ArmorItem.Type type) {
        // it has durability although it never breaks: only items with durability can be enchanted
        super(SuperGear.MATERIAL, type, new Item.Properties().durability(type.getDurability(60)).component(DataComponents.UNBREAKABLE, new Unbreakable(true)).fireResistant().rarity(Rarity.EPIC));
    }

    /** Built on first use: attributes of other mods are looked up by id. */
    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        if (attributes == null) attributes = build();
        return attributes;
    }

    private ItemAttributeModifiers build() {
        var a = new Object() {
            ItemAttributeModifiers all = ConvergenceArmor.super.getDefaultAttributeModifiers();
            void add(Holder<Attribute> what, double n, Operation op) {
                // one id per piece, or two pieces with the same attribute would replace each other
                all = all.withModifierAdded(what, new AttributeModifier(SuperGear.id("convergence_" + type.getName()), n, op), EquipmentSlotGroup.bySlot(type.getSlot()));
            }
            void add(String id, double n, Operation op) { BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(id)).ifPresent(h -> add(h, n, op)); }
        };
        a.add(Attributes.MAX_HEALTH, 10, Operation.ADD_VALUE);
        a.add("irons_spellbooks:max_mana", 200, Operation.ADD_VALUE);
        a.add("irons_spellbooks:spell_power", 0.15, Operation.ADD_MULTIPLIED_BASE);
        a.add("ars_nouveau:ars_nouveau.perk.max_mana", 200, Operation.ADD_VALUE);
        switch (type) {
            case HELMET -> {
                a.add(Attributes.SUBMERGED_MINING_SPEED, 0.8, Operation.ADD_VALUE); // as fast as on land
                a.add("irons_spellbooks:mana_regen", 0.5, Operation.ADD_MULTIPLIED_BASE);
            }
            case CHESTPLATE -> a.add("irons_spellbooks:spell_resist", 0.25, Operation.ADD_MULTIPLIED_BASE);
            case LEGGINGS -> {
                a.add(Attributes.MOVEMENT_SPEED, 0.2, Operation.ADD_MULTIPLIED_BASE);
                a.add("irons_spellbooks:cooldown_reduction", 0.2, Operation.ADD_MULTIPLIED_BASE);
            }
            case BOOTS -> {
                a.add(Attributes.MOVEMENT_SPEED, 0.15, Operation.ADD_MULTIPLIED_BASE);
                a.add(Attributes.STEP_HEIGHT, 0.65, Operation.ADD_VALUE);
                a.add(Attributes.JUMP_STRENGTH, 0.08, Operation.ADD_VALUE);
                a.add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1, Operation.ADD_VALUE);
                a.add(Attributes.FALL_DAMAGE_MULTIPLIER, -1, Operation.ADD_MULTIPLIED_TOTAL);
            }
            default -> {}
        }
        return a.all;
    }

    static boolean worn(LivingEntity e, Type t) { return e.getItemBySlot(t.getSlot()).getItem() instanceof ConvergenceArmor; }

    static int count(LivingEntity e) {
        return (worn(e, Type.HELMET) ? 1 : 0) + (worn(e, Type.CHESTPLATE) ? 1 : 0) + (worn(e, Type.LEGGINGS) ? 1 : 0) + (worn(e, Type.BOOTS) ? 1 : 0);
    }
}
