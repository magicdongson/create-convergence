package dev.convergence.weaponarts;

import java.util.ArrayList;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** A move of their own for glaive, katana, mace and hammer of Create Weaponry, and who may do what among Better Combat, Fight Club and the pack. */
@Mod(WeaponArts.ID)
public final class WeaponArts {
    public static final String ID = "weaponarts";
    public static final Logger LOG = LoggerFactory.getLogger(ID);
    /** Swords for the game's code that are no swords, or have a right click of their own: Fight Club must not make them block. Written by gen/modules/99zz_fight_club.py. */
    public static final TagKey<Item> NO_BLOCK = TagKey.create(Registries.ITEM, id("no_block"));

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ID);
    /** 15% less armor for each level. */
    public static final DeferredHolder<MobEffect, MobEffect> CRACKED = EFFECTS.register("cracked_armor", (Supplier<MobEffect>) () -> new MobEffect(MobEffectCategory.HARMFUL, 0x8A8F98) {}
            .addAttributeModifier(Attributes.ARMOR, id("cracked_armor"), -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public WeaponArts(IEventBus bus) {
        EFFECTS.register(bus);
        bus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").playToClient(Show.TYPE, Show.CODEC, (m, c) -> c.enqueueWork(() -> Show.play.accept(m))));
        // before the bonus of a handle (alloygear) comes on top
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, WeaponArts::numbers);
        Moves.register(NeoForge.EVENT_BUS);
    }

    private static void numbers(ItemAttributeModifierEvent e) {
        Art a = Art.of(e.getItemStack().getItem());
        if (a == null) return;
        for (var entry : new ArrayList<>(e.getModifiers())) {
            var own = entry.modifier();
            if (own.is(Item.BASE_ATTACK_DAMAGE_ID)) put(e, entry.attribute(), own, own.amount() + a.damage);
            else if (own.is(Item.BASE_ATTACK_SPEED_ID)) put(e, entry.attribute(), own, a.speed - 4);
            else if (entry.attribute().is(Attributes.ENTITY_INTERACTION_RANGE)) put(e, entry.attribute(), own, a.reach);
            else if (entry.attribute().is(Attributes.ATTACK_KNOCKBACK)) put(e, entry.attribute(), own, a.knockback);
        }
    }
    private static void put(ItemAttributeModifierEvent e, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> what, AttributeModifier own, double now) {
        e.replaceModifier(what, new AttributeModifier(own.id(), now, own.operation()), EquipmentSlotGroup.MAINHAND);
    }

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }
}
