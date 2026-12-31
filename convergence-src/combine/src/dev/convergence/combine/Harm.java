package dev.convergence.combine;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/** Who may be hurt, and how. Everything a combined item sends out goes through here. */
final class Harm {
    private static final boolean TEAMS = ModList.get().isLoaded("ftbteams");

    /** What a player aimed a shot or an ability at, and until when it counts. */
    private static final Map<LivingEntity, Map<UUID, Long>> AIMED = new WeakHashMap<>();
    /** From now on, for three seconds, this one may be hurt by the player: it was aimed at, whatever it is. Friends and own pets stay safe. */
    static void aimed(LivingEntity owner, LivingEntity t) {
        if (t != null && may(owner, t)) AIMED.computeIfAbsent(t, x -> new HashMap<>()).put(owner.getUUID(), owner.level().getGameTime() + 60);
    }

    /** Enemies, whoever hunts the owner, what the owner struck last, and what was aimed at. Never friends, pets, villagers or cattle that merely stand near. */
    static boolean foe(LivingEntity owner, Entity e) {
        if (!(e instanceof LivingEntity t) || !may(owner, t)) return false;
        if (t instanceof Enemy || t instanceof Player || t instanceof Mob m && m.getTarget() == owner || t == owner.getLastHurtMob()) return true;
        var by = AIMED.get(t);
        return by != null && by.getOrDefault(owner.getUUID(), 0L) >= owner.level().getGameTime();
    }
    /** Whether the owner may hurt this one at all: no friend, no own pet, nothing that cannot be hurt. */
    static boolean may(LivingEntity owner, Entity e) {
        if (!(e instanceof LivingEntity t) || t == owner || !t.isAlive() || t.isSpectator() || t.isInvulnerable() || t instanceof ArmorStand) return false;
        if (owner.isAlliedTo(t) || t.isAlliedTo(owner) || owner.isPassengerOfSameVehicle(t)) return false;
        if (t instanceof Player p) return player(owner, p);
        if (t instanceof OwnableEntity pet && pet.getOwnerUUID() != null) {
            if (pet.getOwnerUUID().equals(owner.getUUID())) return false;
            if (pet.getOwner() instanceof Player p && !player(owner, p)) return false;
        }
        return true;
    }
    private static boolean player(LivingEntity owner, Player p) {
        return p != owner && Config.get(Config.PLAYERS) && !p.isCreative() && owner instanceof Player o && o.canHarmPlayer(p) && !(TEAMS && Teams.same(o, p));
    }
    /** Kept apart, so that nothing of FTB Teams loads without it. */
    private static final class Teams {
        static boolean same(Player a, Player b) {
            var api = dev.ftb.mods.ftbteams.api.FTBTeamsAPI.api();
            return api.isManagerLoaded() && api.getManager().arePlayersInSameTeam(a.getUUID(), b.getUUID());
        }
    }

    static List<LivingEntity> near(LivingEntity owner, Vec3 at, double radius, Predicate<LivingEntity> also) {
        return owner.level().getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius, Math.max(2, radius * 0.75), radius),
                        t -> foe(owner, t) && also.test(t) && dist(t, at) <= radius).stream()
                .sorted(Comparator.comparingDouble(t -> t.distanceToSqr(at))).limit(Config.get(Config.TARGETS)).toList();
    }
    static List<LivingEntity> near(LivingEntity owner, Vec3 at, double radius) { return near(owner, at, radius, t -> true); }
    /** From a point to the closest side of a body, so that big foes are hit where they are. */
    static double dist(LivingEntity t, Vec3 at) { return Math.sqrt(t.getBoundingBox().distanceToSqr(at)); }

    /** A full swing of this weapon against this foe, enchantments included. Effects take a share of it. */
    static float swing(LivingEntity owner, ItemStack weapon, LivingEntity t) {
        return EnchantmentHelper.modifyDamage((ServerLevel) owner.level(), weapon, t, source(owner, owner), (float) owner.getAttributeValue(Attributes.ATTACK_DAMAGE));
    }

    static DamageSource source(Entity from, LivingEntity owner) {
        return new DamageSource(owner.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(Combine.DAMAGE), from, owner);
    }

    /** Hurts without the short pause that a hit gives: the swing before and after count in full. */
    static boolean hurt(LivingEntity owner, Entity from, LivingEntity t, double amount, String status) {
        amount *= Config.get(Config.EFFECT);
        if (amount <= 0 || !foe(owner, t)) return false;
        int pause = t.invulnerableTime;
        t.invulnerableTime = 0;
        boolean hit = t.hurt(source(from, owner), (float) amount);
        t.invulnerableTime = pause;
        if (hit) status(t, status, owner);
        return hit;
    }
    static boolean share(LivingEntity owner, ItemStack weapon, Entity from, LivingEntity t, double power, String status) { return hurt(owner, from, t, swing(owner, weapon, t) * power, status); }

    static boolean big(LivingEntity t) { return t.getMaxHealth() >= 150 || t instanceof Player; }

    static void status(LivingEntity t, String status, LivingEntity owner) {
        boolean big = big(t);
        switch (status) {
            case "fire" -> t.igniteForSeconds(4);
            case "frost" -> {
                t.clearFire();
                t.setTicksFrozen(Math.max(t.getTicksFrozen(), Math.min(t.getTicksRequiredToFreeze() + 60, 260)));
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, big ? 0 : 2), owner);
            }
            case "freeze" -> { status(t, "frost", owner); if (!big) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6), owner); }
            case "root" -> t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, big ? 0 : 4), owner);
            case "venom" -> t.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), owner);
            case "void" -> { t.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), owner); t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), owner); }
            case "soak" -> { t.clearFire(); t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0), owner); }
            case "stagger" -> { t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, big ? 0 : 2), owner); if (!big) push(t, new Vec3(0, 0.35, 0)); }
            default -> {}
        }
    }

    static void push(LivingEntity t, Vec3 by) {
        double keep = 1 - Math.min(1, t.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (keep <= 0) return;
        t.setDeltaMovement(t.getDeltaMovement().add(by.scale(keep)));
        t.hurtMarked = true;
    }
    static void pull(LivingEntity t, Vec3 to, double strength) {
        Vec3 way = to.subtract(t.position());
        if (way.lengthSqr() > 1.5) push(t, way.normalize().scale(strength).add(0, 0.12, 0));
    }

    /** Takes the first good effect off, as milk would. */
    static void dispel(LivingEntity t) {
        for (var e : List.copyOf(t.getActiveEffects())) if (e.getEffect().value().isBeneficial() && !e.isInfiniteDuration()) { t.removeEffect(e.getEffect()); return; }
    }

    private Harm() {}
}
