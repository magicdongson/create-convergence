package dev.convergence.tomes;

import java.util.function.BiConsumer;
import net.mcreator.throwback.init.ThrowbackModAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Throwback's two tomes as spellbooks: mana instead of durability, and a book that opens. Everything of the picture is in the package client. */
@Mod(Tomes.ID)
public final class Tomes {
    public static final String ID = "tomes";
    static final TagKey<Enchantment> NEEDS_DURABILITY = TagKey.create(Registries.ENCHANTMENT, id("needs_durability"));
    /** Set by the client half. */
    public static BiConsumer<ItemStack, InteractionHand> onClientUse = (s, h) -> {};
    public static java.util.function.Consumer<CastPayload> onClientCast = c -> {};

    public Tomes(IEventBus bus) {
        bus.addListener((ModifyDefaultComponentsEvent e) -> { for (Kind k : Kind.values()) e.modify(k.item.get(), b -> b.remove(DataComponents.MAX_DAMAGE).remove(DataComponents.DAMAGE)); });
        bus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").playToClient(CastPayload.TYPE, CastPayload.CODEC, (c, x) -> onClientCast.accept(c)));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Tomes::numbers);
        NeoForge.EVENT_BUS.register(Casts.class);
    }

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }

    /** The tooltip shows the numbers that hold. */
    private static void numbers(ItemAttributeModifierEvent e) {
        Kind k = Kind.of(e.getItemStack());
        if (k == null) return;
        number(e, ThrowbackModAttributes.MAGIC_DAMAGE, "damage", k.damage);
        number(e, ThrowbackModAttributes.USE_TIME, "time", k.seconds);
        number(e, ThrowbackModAttributes.MANA_COST, "mana", k.mana);
    }
    private static void number(ItemAttributeModifierEvent e, Holder<Attribute> a, String name, double amount) {
        e.removeIf(m -> m.attribute().is(a) && m.modifier().operation() == Operation.ADD_VALUE);
        e.addModifier(a, new AttributeModifier(id(name), amount, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    /** A tome from before: its wear goes, and what only helped against wear comes back to the player as a book. */
    public static void renew(ItemStack s, ServerPlayer p) {
        if (s.has(DataComponents.DAMAGE)) s.remove(DataComponents.DAMAGE);
        var has = s.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (has.isEmpty() || has.keySet().stream().noneMatch(h -> h.is(NEEDS_DURABILITY))) return;
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        var back = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (var en : has.entrySet()) if (en.getKey().is(NEEDS_DURABILITY)) back.set(en.getKey(), en.getIntValue());
        book.set(DataComponents.STORED_ENCHANTMENTS, back.toImmutable());
        EnchantmentHelper.updateEnchantments(s, m -> m.removeIf(h -> h.is(NEEDS_DURABILITY)));
        if (!p.getInventory().add(book)) p.drop(book, false);
    }
}
