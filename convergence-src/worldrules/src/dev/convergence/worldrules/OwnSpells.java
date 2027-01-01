package dev.convergence.worldrules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * A player's spells do not hurt the player's own animals and summons, whether they hit them, fly into them or stand in the way of a blast. Everything else does as before: the
 * spells of others, the player's weapons, and what the pets do to each other.
 */
public final class OwnSpells {
    /** What spells hurt with. Potions, bullets and the tick of an effect are not in it. */
    public static final TagKey<DamageType> SPELLS = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("worldrules", "spells"));

    /** A spell that was kept off an animal in this tick. What the same spell leaves on it, fire, frost and bad effects, goes too. */
    private record Spared(LivingEntity pet, int fire, int frost) {}
    private static final Map<UUID, Spared> SPARED = new HashMap<>();

    private OwnSpells() {}

    /** The player who cast it, also through a projectile, a cloud or a summoned thing. */
    private static UUID caster(DamageSource s) {
        for (Entity e : new Entity[]{s.getEntity(), s.getDirectEntity()}) {
            Blame.Owner o = e == null ? null : Blame.owner(e);
            if (o != null) return o.id();
        }
        return null;
    }

    /** Whether this hit is a spell of the one who owns the creature. */
    public static boolean spares(LivingEntity hurt, DamageSource s) {
        if (hurt instanceof Player || !s.is(SPELLS)) return false;
        Blame.Owner owner = Blame.owner(hurt);
        return owner != null && owner.id().equals(caster(s));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void hurt(LivingIncomingDamageEvent e) {
        LivingEntity pet = e.getEntity();
        if (pet.level().isClientSide || !spares(pet, e.getSource())) return;
        e.setCanceled(true);
        SPARED.computeIfAbsent(pet.getUUID(), k -> new Spared(pet, Math.max(0, pet.getRemainingFireTicks()), pet.getTicksFrozen()));
    }

    /** Before the hit: spells that put their effect on first. */
    private static final List<MobEffectEvent.Added> ADDED = new ArrayList<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void added(MobEffectEvent.Added e) {
        LivingEntity on = e.getEntity();
        if (on.level().isClientSide || on instanceof Player || e.getOldEffectInstance() != null || e.getEffectInstance().getEffect().value().getCategory() != MobEffectCategory.HARMFUL) return;
        Blame.Owner owner = Blame.owner(on);
        if (owner == null) return;
        Entity by = e.getEffectSource();
        Blame.Owner from = by == null ? null : Blame.owner(by);
        if (from == null || from.id().equals(owner.id())) ADDED.add(e);
    }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post e) {
        if (SPARED.isEmpty()) { ADDED.clear(); return; }
        for (Spared s : SPARED.values()) {
            if (s.pet.isRemoved()) continue;
            if (s.pet.getRemainingFireTicks() > s.fire) s.pet.setRemainingFireTicks(s.fire);
            if (s.pet.getTicksFrozen() > s.frost) s.pet.setTicksFrozen(s.frost);
            for (var a : ADDED) if (a.getEntity() == s.pet) s.pet.removeEffect(a.getEffectInstance().getEffect());
        }
        SPARED.clear();
        ADDED.clear();
    }

    @SubscribeEvent
    static void stopped(ServerStoppedEvent e) { SPARED.clear(); ADDED.clear(); }
}
