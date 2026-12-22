package dev.convergence.terminal;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import java.util.List;

/** Numbers other mods fix in code. Protection Pixel's link-plate starter set had more toughness (4 a piece) than netherite. */
final class Balance {
    private static final double LINK_PLATE_TOUGHNESS = 1.0;

    static void attributes(ItemAttributeModifierEvent event) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (!id.getNamespace().equals("protection_pixel") || !id.getPath().startsWith("linkplate_")) return;
        for (ItemAttributeModifiers.Entry e : List.copyOf(event.getModifiers())) {
            if (e.attribute().is(Attributes.ARMOR_TOUGHNESS) && e.modifier().amount() > LINK_PLATE_TOUGHNESS) {
                event.replaceModifier(e.attribute(), new AttributeModifier(e.modifier().id(), LINK_PLATE_TOUGHNESS, e.modifier().operation()), e.slot());
            }
        }
    }

    private Balance() {}
}
