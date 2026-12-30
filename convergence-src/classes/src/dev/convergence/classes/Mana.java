package dev.convergence.classes;

import io.redspace.ironsspellbooks.api.events.ChangeManaEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.Map;
import java.util.WeakHashMap;
import net.mcreator.throwback.init.ThrowbackModAttributes;
import net.mcreator.throwback.network.ThrowbackModVariables;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** One mana. Iron's Spells holds it, Ars Nouveau shares it through Ars 'n' Spells, and Throwback's own number is a copy: what its wands take
 *  from the copy or its accessories add to it goes to Iron's mana in the same tick. Magic numbers of Throwback's gear count for the other mods. */
final class Mana {
    private static final ResourceLocation ID = Classes.id("throwback");
    /** The copy as this class wrote it last. Weak: a player who joins or respawns is a new object and starts without a difference. */
    private static final Map<ServerPlayer, Double> COPY = new WeakHashMap<>();
    private static Holder<Attribute> vis;
    private static boolean bridging;

    private Mana() {}

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var copy = p.getData(ThrowbackModVariables.PLAYER_VARIABLES);
        MagicData magic = MagicData.getPlayerMagicData(p);
        Double before = COPY.get(p);
        if (before != null && copy.currentMana != before) {
            bridging = true; // the wand has already counted what makes it cheaper
            try { magic.setMana((float) Mth.clamp(magic.getMana() + copy.currentMana - before, 0, p.getAttributeValue(AttributeRegistry.MAX_MANA))); } finally { bridging = false; }
        }
        double now = magic.getMana();
        if (before == null || copy.currentMana != now) { copy.currentMana = now; copy.markSyncDirty(); }
        COPY.put(p, now);
        if (p.tickCount % 5 == 0) gear(p);
    }

    private static void gear(ServerPlayer p) {
        set(p, AttributeRegistry.MAX_MANA, Classes.value(p, ThrowbackModAttributes.MAX_MANA, 20) - 20, Operation.ADD_VALUE);
        set(p, AttributeRegistry.MANA_REGEN, Classes.value(p, ThrowbackModAttributes.MANA_REGENERATION_SPEED, 1) - 1, Operation.ADD_VALUE);
        set(p, AttributeRegistry.SPELL_POWER, Combat.magic(p) - 1, Operation.ADD_MULTIPLIED_TOTAL);
        if (vis == null) vis = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.fromNamespaceAndPath("thaumaturge", "vis_discount")).map(h -> (Holder<Attribute>) h).orElse(AttributeRegistry.MAX_MANA);
        if (vis != AttributeRegistry.MAX_MANA) set(p, vis, 1 - cost(p), Operation.ADD_VALUE);
    }

    private static void set(ServerPlayer p, Holder<Attribute> attribute, double amount, Operation how) {
        var a = p.getAttribute(attribute);
        if (a == null) return;
        var old = a.getModifier(ID);
        if (Math.abs(amount) < 1e-4) { if (old != null) a.removeModifier(ID); }
        else if (old == null || Math.abs(old.amount() - amount) > 1e-4) a.addOrUpdateTransientModifier(new AttributeModifier(ID, amount, how));
    }

    /** The part of the spell power that came from Throwback's magic number, which its wands count themselves. */
    static double powerFromMagic(net.minecraft.world.entity.LivingEntity e) {
        var a = e.getAttribute(AttributeRegistry.SPELL_POWER);
        var m = a == null ? null : a.getModifier(ID);
        return m == null ? 1 : 1 + m.amount();
    }

    static double cost(ServerPlayer p) { return Mth.clamp(Classes.factor(p, ThrowbackModAttributes.MANA_COST), 0.5, 1.5); }

    /** What makes wands cheaper or dearer does so for spells of Iron's and Ars too. */
    @SubscribeEvent
    static void spend(ChangeManaEvent e) {
        if (bridging || !(e.getEntity() instanceof ServerPlayer p) || e.getNewMana() >= e.getOldMana()) return;
        double c = cost(p);
        if (c != 1) e.setNewMana((float) Math.max(0, e.getOldMana() - (e.getOldMana() - e.getNewMana()) * c));
    }
}
