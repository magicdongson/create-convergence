package dev.convergence.worldrules;

import dev.convergence.worldrules.mixin.BlameCredit;
import dev.convergence.worldrules.mixin.BlameEffect;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * Who set a creature on fire, poisoned it or made it bleed. Poison, wither, fire and the effects of the mods hurt without saying who caused them, so a kill by them counted for nobody.
 * Here each effect, the fire and the frost on a creature remember the player who put them there (in the creature's own saved data), and when the creature dies of one, the death says so.
 *
 * Many mods put an effect on without naming who does it. So this also keeps what is going on at the moment: which entity has its turn, who is being hurt by whom. What a creature
 * does to itself in its own turn (it walks into a fire, it burns in the sun) is nobody's work, and what another creature does is not the player's.
 *
 * Only the death gets the player as its cause, not each bit of damage: otherwise everything that acts "when a player hits" would act with each tick of poison.
 */
public final class Blame {
    private static final String KEY = "worldrules:blame", FIRE = "fire", FROST = "frost", EFFECTS = "effects";
    private static final boolean IRONS = ModList.get().isLoaded("irons_spellbooks");

    /** A player who is the cause. Through a pet or summon, the game gives experience and loot, but the kill itself is the animal's: here too. */
    public record Owner(UUID id, boolean pet) {}
    private static final Object NOBODY = new Object();

    private Blame() {}

    // ---- what is going on now, on the server's thread ----
    private static Object[] actors = new Object[32];
    private static Entity[] struck = new Entity[32];
    private static int depth;
    /** The effect whose turn it is hurts now, and this is who put it there (or NOBODY). Null: no effect has its turn. */
    private static Object effect;

    private static boolean here(Entity e) { return e != null && e.level() instanceof ServerLevel l && l.getServer().isSameThread(); }

    /** From here to {@link #end}: what happens is the work of this entity, done to the other one (or to nobody in particular). */
    public static int begin(Entity actor, Entity target) { return here(actor) ? push(actor, target) : -1; }
    public static void end(int mark) { if (mark >= 0) { while (depth > mark) { depth--; actors[depth] = null; struck[depth] = null; } } }

    private static int push(Object actor, Entity target) {
        if (depth == actors.length) { actors = java.util.Arrays.copyOf(actors, depth * 2); struck = java.util.Arrays.copyOf(struck, depth * 2); }
        actors[depth] = actor;
        struck[depth] = target;
        return depth++;
    }

    /** The entity whose turn it is, or null. An effect that has its turn is nobody's here. */
    static Entity turn() { return depth > 0 && actors[depth - 1] instanceof Entity e ? e : null; }

    /** An effect acts on who has it. */
    public static void act(MobEffectInstance e, LivingEntity on, Runnable what) {
        if (!here(on)) { what.run(); return; }
        Object before = effect, who = effectOwner(on, e.getEffect(), e.getAmplifier());
        effect = who == null ? who = NOBODY : who;
        int mark = push(who, on);
        try { what.run(); } finally { end(mark); effect = before; }
    }

    // ---- who ----
    /** The player behind an entity: themselves, the owner of the projectile, cloud, pet or summon. Null: no player, or a machine that acts as one. */
    static Owner owner(Entity e) {
        boolean pet = false;
        for (int i = 0; e != null && i < 5; i++) {
            if (e instanceof FakePlayer) return null;
            if (e instanceof Player p) return new Owner(p.getUUID(), pet);
            Entity next = IRONS ? Summons.owner(e) : null;
            if (next == null && e instanceof OwnableEntity o) {
                next = o.getOwner();
                if (next == null) return o.getOwnerUUID() == null ? null : new Owner(o.getOwnerUUID(), pet || e instanceof LivingEntity);
            }
            if (next == null && e instanceof TraceableEntity t) next = t.getOwner();
            if (next == null || next == e) return null;
            pet |= e instanceof LivingEntity;
            e = next;
        }
        return null;
    }

    /** Whose work is it that something happens to this creature now? */
    private static Owner now(Entity to) {
        if (depth == 0) {
            // nothing has its turn: a spell from a list of its own. If a player has hit the creature since its last turn, it is that player's
            return to instanceof LivingEntity l && ((BlameCredit) l).worldrules$creditTime() == 100 ? owner(((BlameCredit) l).worldrules$credited()) : null;
        }
        Object a = actors[depth - 1];
        if (a instanceof Owner o) return o;
        if (!(a instanceof Entity e)) return null;
        if (e == to) e = struck[depth - 1]; // it hits somebody and gets something back for it; or, with nobody there, it is its own doing
        return e == null || e == to ? null : owner(e);
    }

    // ---- the memory ----
    private static CompoundTag data(Entity e) { return e.getPersistentData().getCompound(KEY); }

    private static void save(Entity e, CompoundTag all) { if (all.isEmpty()) e.getPersistentData().remove(KEY); else e.getPersistentData().put(KEY, all); }

    private static CompoundTag write(Owner o) {
        var t = new CompoundTag();
        t.putUUID("id", o.id);
        if (o.pet) t.putBoolean("pet", true);
        return t;
    }

    private static Owner read(CompoundTag t) { return t.hasUUID("id") ? new Owner(t.getUUID("id"), t.getBoolean("pet")) : null; }

    private static void remember(Entity e, String what, Owner o) {
        CompoundTag all = data(e);
        if (o == null) { if (!all.contains(what)) return; all.remove(what); } else all.put(what, write(o));
        save(e, all);
    }

    /** More fire than before. */
    public static void fire(Entity e, int before, int ticks) { if (ticks > before && ticks > 0 && here(e)) remember(e, FIRE, now(e)); }

    /** More frost than before. The game also sets it when it loads a creature: then nobody has a turn. */
    public static void frost(Entity e, int before, int ticks) { if (ticks > before && here(e) && (depth > 0 || now(e) != null)) remember(e, FROST, now(e)); }

    private static String id(Holder<MobEffect> e) { return String.valueOf(BuiltInRegistries.MOB_EFFECT.getKey(e.value())); }

    /** One memory for each strength: under a strong short effect the game keeps a weaker longer one, which can be somebody else's. */
    private static Owner effectOwner(LivingEntity e, Holder<MobEffect> effect, int amplifier) {
        for (Tag t : data(e).getCompound(EFFECTS).getList(id(effect), Tag.TAG_COMPOUND)) if (((CompoundTag) t).getInt("amplifier") == amplifier) return read((CompoundTag) t);
        return null;
    }

    private static void remember(LivingEntity e, Holder<MobEffect> effect, int amplifier, Owner o) {
        CompoundTag all = data(e), effects = all.getCompound(EFFECTS);
        ListTag list = effects.getList(id(effect), Tag.TAG_COMPOUND);
        if (o == null && list.isEmpty()) return;
        list.removeIf(t -> ((CompoundTag) t).getInt("amplifier") == amplifier);
        if (o != null) { var t = write(o); t.putInt("amplifier", amplifier); list.add(t); }
        if (list.isEmpty()) effects.remove(id(effect)); else effects.put(id(effect), list);
        if (effects.isEmpty()) all.remove(EFFECTS); else all.put(EFFECTS, effects);
        save(e, all);
    }

    private static void forget(LivingEntity e, Holder<MobEffect> effect) {
        CompoundTag all = data(e), effects = all.getCompound(EFFECTS);
        if (!effects.contains(id(effect))) return;
        effects.remove(id(effect));
        if (effects.isEmpty()) all.remove(EFFECTS);
        save(e, all);
    }

    private static boolean shorter(MobEffectInstance a, MobEffectInstance b) { return !a.isInfiniteDuration() && (b.isInfiniteDuration() || a.getDuration() < b.getDuration()); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void added(MobEffectEvent.Added e) {
        LivingEntity on = e.getEntity();
        MobEffectInstance next = e.getEffectInstance();
        if (!here(on)) return;
        // the same questions the game asks: does the new one count, now or after the stronger one?
        for (MobEffectInstance old = e.getOldEffectInstance(); old != null; old = ((BlameEffect) old).worldrules$hidden()) {
            if (next.getAmplifier() > old.getAmplifier()) break;
            if (!shorter(old, next)) return;
            if (next.getAmplifier() == old.getAmplifier()) break;
        }
        Entity by = e.getEffectSource();
        remember(on, next.getEffect(), next.getAmplifier(), by != null && by != on ? owner(by) : now(on));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void removed(MobEffectEvent.Remove e) { if (e.getEffectInstance() != null && here(e.getEntity())) forget(e.getEntity(), e.getEffectInstance().getEffect()); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void expired(MobEffectEvent.Expired e) { if (e.getEffectInstance() != null && here(e.getEntity())) forget(e.getEntity(), e.getEffectInstance().getEffect()); }

    // ---- the damage ----
    /** Who is behind damage that names nobody, or null. */
    private static Owner behind(LivingEntity hurt, DamageSource s) {
        if (s.getEntity() != null || s.getDirectEntity() != null || !here(hurt)) return null;
        Owner o = null;
        if (effect != null) o = effect instanceof Owner x ? x : null;
        else if (depth > 0 && actors[depth - 1] == hurt) { // its own turn: what burns there is the fire on it, not one next to it
            if (s.is(DamageTypes.ON_FIRE) && hurt.getRemainingFireTicks() > 0) o = read(data(hurt).getCompound(FIRE));
            else if (s.is(DamageTypes.FREEZE) && hurt.isFullyFrozen()) o = read(data(hurt).getCompound(FROST));
        }
        return o == null || o.id.equals(hurt.getUUID()) ? null : o;
    }

    /** The same for the pack's other mods (Boss Bags looks for this method by its name). */
    public static UUID player(LivingEntity hurt, DamageSource s) {
        Owner o = behind(hurt, s);
        return o == null ? null : o.id;
    }

    /** The damage that kills, with the player as its cause. Its type stays, and with it the words about the death. */
    public static DamageSource death(LivingEntity dead, DamageSource s) {
        Owner o = behind(dead, s);
        if (o == null || !(((ServerLevel) dead.level()).getServer().getPlayerList().getPlayer(o.id) instanceof ServerPlayer p)) return s;
        var credit = (BlameCredit) dead;
        credit.worldrules$credited(p);
        credit.worldrules$creditTime(100);
        return o.pet ? s : new DamageSource(s.typeHolder(), null, p);
    }

    /** Loaded only with Iron's Spells. */
    private static final class Summons { static Entity owner(Entity e) { return io.redspace.ironsspellbooks.capabilities.magic.SummonManager.getOwner(e); } }
}
