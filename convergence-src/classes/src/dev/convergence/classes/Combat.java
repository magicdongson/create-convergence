package dev.convergence.classes;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.Map;
import java.util.WeakHashMap;
import net.mcreator.throwback.init.ThrowbackModAttributes;
import net.mcreator.throwback.init.ThrowbackModItems;
import net.mcreator.throwback.init.ThrowbackModParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** What a hit is worth: class numbers for the weapons of all mods, critical strikes, wounds and life steal, each with a limit. */
public final class Combat {
    /** Limits, so that no pile of accessories breaks an age: percent of a class, chance and size of critical strikes, wounds, life steal and health from it in a second. */
    static final double CLASS = 1.6, CHANCE = 0.35, CRITICAL = 2.5, WOUND = 1.5, STEAL = 0.2, STEAL_SECOND = 2;
    private static final String OWN = "classes:own_ranged";

    /** Damage that one body part hands on to another is already counted. */
    static boolean forwarding;
    private static final Map<LivingEntity, Integer> HURT_TIME = new WeakHashMap<>();
    /** when the current second began, and how much was healed in it */
    private static final Map<LivingEntity, double[]> STOLEN = new WeakHashMap<>();

    private Combat() {}

    // ---- the time a mob cannot be hurt, for the two mixins. The server only: a client does not decide about hits
    public static void hurtTime(LivingEntity e, int now) { if (!e.level().isClientSide) HURT_TIME.put(e, now); }
    public static int hurtTime(LivingEntity e) { return e.level().isClientSide ? e.invulnerableTime : HURT_TIME.getOrDefault(e, e.invulnerableTime); }
    public static boolean throwbackShot(Entity direct) { return direct instanceof Projectile && (BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType()).getNamespace().equals("throwback") || direct.getPersistentData().getBoolean(OWN)); }

    /** Throwback's bows also shoot arrows of the game, which carry the ranged number already. */
    @SubscribeEvent
    static void shot(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof Projectile shot && !e.loadedFromDisk() && shot.getOwner() instanceof Player p && p.isHolding(s -> s.is(Classes.OWN_RANGED))) shot.getPersistentData().putBoolean(OWN, true);
    }

    static double ranged(LivingEntity e) { return Mth.clamp(Classes.factor(e, ThrowbackModAttributes.RANGED_DAMAGE), 0.4, CLASS); }
    static double magic(LivingEntity e) { return Mth.clamp(Classes.factor(e, ThrowbackModAttributes.MAGIC_DAMAGE), 0.4, CLASS); }

    /** What the class of this player makes of this hit. */
    static double classed(DamageSource source, Player p) {
        Entity direct = source.getDirectEntity();
        if (direct != null && direct.getType().is(Classes.WAND_SHOTS)) return Classes.value(p, AttributeRegistry.SPELL_POWER, 1) / Mana.powerFromMagic(p);
        if (source.is(Classes.MAGIC)) return magic(p);
        if (source.is(Classes.SPELLS) || throwbackShot(direct)) return 1;
        return source.is(Classes.RANGED) || direct instanceof Projectile || direct == p && !source.is(DamageTypes.PLAYER_ATTACK) && p.getMainHandItem().is(Classes.HITSCAN) ? ranged(p) : 1;
    }

    @SubscribeEvent
    static void incoming(LivingIncomingDamageEvent e) {
        LivingEntity hit = e.getEntity();
        if (forwarding || hit.level().isClientSide) return;
        DamageSource source = e.getSource();
        double amount = e.getAmount() * Mth.clamp(Classes.value(hit, ThrowbackModAttributes.VULNERABILITY, 1), 0.5, WOUND);
        if (source.getEntity() instanceof Player p && p != hit) {
            // the beams of two swords are laid along the view and do not ask for walls
            if (source.is(DamageTypes.GENERIC) && source.getDirectEntity() == p && !p.hasLineOfSight(hit)) { e.setCanceled(true); return; }
            amount *= classed(source, p) * Claws.bonus(source, hit);
            if (amount > 0 && p.getRandom().nextDouble() < Math.min(CHANCE, Classes.value(p, ThrowbackModAttributes.CRITICAL_STRIKE_CHANCE, 0))) {
                amount *= Mth.clamp(Classes.value(p, ThrowbackModAttributes.CRITICAL_STRIKE_MULTIPLIER, 1), 1, CRITICAL);
                show(p, hit);
            }
        }
        if (amount != e.getAmount()) e.setAmount((float) amount);
    }

    /** The item asks for its own cooldown, so a beam comes once a swing. */
    public static void beam(net.minecraft.server.level.ServerPlayer p) {
        var held = p.getMainHandItem();
        if (p.isAlive() && held.is(Classes.SWING_BEAM)) held.getItem().onEntitySwing(held, p, net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    private static void show(Player p, LivingEntity hit) {
        boolean scarf = CuriosApi.getCuriosInventory(p).map(c -> c.isEquipped(ThrowbackModItems.POWER_SCARF.get())).orElse(false);
        ParticleOptions look = scarf ? ThrowbackModParticleTypes.RAINBOW.get() : ParticleTypes.WITCH;
        ((ServerLevel) hit.level()).sendParticles(look, hit.getX(), hit.getY(0.5), hit.getZ(), 15, 0.1, 0.1, 0.1, scarf ? 0.1 : 1);
        BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.fromNamespaceAndPath("throwback", scarf ? "generic.crit_rainbow" : "generic.crit"))
                .ifPresent(s -> hit.level().playSound(null, hit.blockPosition(), s, SoundSource.PLAYERS, 1, 1));
    }

    /** Life steal is a part of the damage that arrived, after armor. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void dealt(LivingDamageEvent.Post e) {
        if (!(e.getSource().getEntity() instanceof LivingEntity by) || by == e.getEntity() || by.level().isClientSide || !by.isAlive()) return;
        double part = Math.min(STEAL, Classes.value(by, ThrowbackModAttributes.LIFESTEAL, 1) - 1);
        if (part <= 0) return;
        long now = by.level().getGameTime();
        double[] had = STOLEN.computeIfAbsent(by, x -> new double[]{now, 0});
        if (now - had[0] >= 20 || now < had[0]) { had[0] = now; had[1] = 0; }
        double heal = Math.min(part * e.getNewDamage(), STEAL_SECOND - had[1]);
        if (heal <= 0) return;
        had[1] += heal;
        by.heal((float) heal);
    }
}
