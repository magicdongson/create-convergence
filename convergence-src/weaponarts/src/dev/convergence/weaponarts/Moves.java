package dev.convergence.weaponarts;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.bettercombat.api.CombatFlags;
import net.bettercombat.logic.PlayerAttackHelper;
import net.bettercombat.logic.TargetHelper;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** The moves themselves. The server decides everything; the player's own game only knows whether a right click would be taken. */
public final class Moves {
    private static final class Act {
        final Art art; final ItemStack weapon; final Vec3 look; int tick; Vec3 last; final Set<Integer> hit = new HashSet<>();
        Act(Art art, ItemStack weapon, Vec3 look) { this.art = art; this.weapon = weapon; this.look = look; }
    }
    private static final AttributeModifier SLOW = new AttributeModifier(WeaponArts.id("wind_up"), -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final Map<UUID, Act> NOW = new HashMap<>();
    /** When each move may be made again, by the clock of the level. A second weapon of the same kind does not help. */
    private static final Map<UUID, long[]> READY = new HashMap<>();
    private static final Map<UUID, Long> OPEN = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(EventPriority.LOW, Moves::use);
        bus.addListener(Moves::tick);
        bus.addListener(EventPriority.HIGH, Moves::attack);
        bus.addListener(Moves::hurting);
        bus.addListener(Moves::hurt);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) end(p, false); });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) end(p, true); });
        bus.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) CombatFlags.setAttacksDisabled(p, false); });
        bus.addListener((ServerStoppedEvent e) -> { NOW.clear(); READY.clear(); OPEN.clear(); });
    }

    public static String name(Art a) { return a.move; }
    public static String animation(Art a) { return a.animation; }
    public static float length(Art a) { return a.length; }
    public static float upswing(Art a) { return a.upswing(); }

    /** Both feet on the ground. What the other hand can use goes first, see {@link OffHand}. */
    static boolean may(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || p.isSpectator() || p.isPassenger() || !p.onGround() || p.isUsingItem() || p.isInWater()) return false;
        return !OffHand.first(p);
    }

    private static void use(PlayerInteractEvent.RightClickItem e) {
        Player p = e.getEntity();
        Art a = Art.of(e.getItemStack().getItem());
        if (a == null || p instanceof FakePlayer || !may(p, e.getHand())) return;
        if (p instanceof ServerPlayer s && !start(s, a, e.getItemStack())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.CONSUME);
    }

    private static boolean start(ServerPlayer p, Art a, ItemStack weapon) {
        long now = p.serverLevel().getGameTime();
        long[] ready = READY.computeIfAbsent(p.getUUID(), x -> new long[Art.values().length]);
        if (NOW.containsKey(p.getUUID()) || ready[a.ordinal()] > now && ready[a.ordinal()] <= now + a.cooldown) return false;
        NOW.put(p.getUUID(), new Act(a, weapon, flat(p.getLookAngle(), p)));
        cool(p, a, a.windUp + a.cooldown);
        CombatFlags.setAttacksDisabled(p, true);
        var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.addOrUpdateTransientModifier(SLOW);
        p.setSprinting(false);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Show(p.getId(), a.ordinal()));
        return true;
    }

    private static void cool(ServerPlayer p, Art a, int ticks) {
        READY.get(p.getUUID())[a.ordinal()] = p.serverLevel().getGameTime() + ticks;
        Set<Item> all = new HashSet<>();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) { Item it = p.getInventory().getItem(i).getItem(); if (Art.of(it) == a) all.add(it); }
        for (Item it : all) p.getCooldowns().addCooldown(it, ticks);
    }

    private static void end(ServerPlayer p, boolean show) {
        if (NOW.remove(p.getUUID()) == null) return;
        CombatFlags.setAttacksDisabled(p, false);
        var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SLOW.id());
        if (show) PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Show(p.getId(), -1));
    }

    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Act m = NOW.get(p.getUUID());
        if (m == null) return;
        if (!p.isAlive() || p.isSpectator() || p.getMainHandItem() != m.weapon && !ItemStack.isSameItem(p.getMainHandItem(), m.weapon)) { end(p, true); return; }
        m.tick++;
        int after = m.tick - m.art.windUp;
        if (after == 0) {
            sound(p, BuiltInRegistries.SOUND_EVENT.get(m.art.swing()), 1);
            p.causeFoodExhaustion(1);
            switch (m.art) {
                case GLAIVE -> reap(p, m);
                case KATANA -> {
                    var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
                    if (speed != null) speed.removeModifier(SLOW.id());
                    m.last = p.position();
                    p.setDeltaMovement(m.look.scale(Art.DASH).add(0, 0.05, 0));
                    p.hurtMarked = true;
                }
                case MACE -> crack(p, m);
                case HAMMER -> slam(p, m);
            }
            if (m.art != Art.KATANA) wear(p, m);
        } else if (after > 0 && m.art == Art.KATANA) {
            cut(p, m);
            if (after >= Art.DASH_TICKS) { wear(p, m); OPEN.put(p.getUUID(), p.serverLevel().getGameTime() + Art.OPEN_TICKS); end(p, false); return; }
        }
        if (after >= m.art.length - m.art.windUp) end(p, false);
    }
    private static void wear(ServerPlayer p, Act m) { if (!m.hit.isEmpty()) p.getMainHandItem().hurtAndBreak(2, p, EquipmentSlot.MAINHAND); }

    // ---- the four moves ----
    private static void reap(ServerPlayer p, Act m) {
        Vec3 at = p.position();
        for (LivingEntity t : around(p, Art.REAP)) {
            double d = Math.sqrt(t.getBoundingBox().distanceToSqr(at.add(0, height(t, at), 0)));
            if (d > Art.REAP || !sees(p, t)) continue;
            if (strike(p, m, t, d < Art.SHAFT ? Art.SHAFT_POWER : Art.REAP_POWER)) push(t, flat(t.position().subtract(at), p).scale(Art.REAP_PUSH).add(0, 0.15, 0));
        }
        for (int i = 0; i < 40; i++) {
            double w = Math.PI * 2 * i / 40;
            p.serverLevel().sendParticles(ParticleTypes.CRIT, at.x + Math.cos(w) * (Art.REAP - 0.5), at.y + 1, at.z + Math.sin(w) * (Art.REAP - 0.5), 1, 0, 0.05, 0, 0.02);
            if (i % 5 == 0) p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, at.x + Math.cos(w) * 2.8, at.y + 1, at.z + Math.sin(w) * 2.8, 1, 0, 0, 0, 0);
        }
    }

    private static void cut(ServerPlayer p, Act m) {
        Vec3 from = m.last, to = p.position();
        AABB way = p.getBoundingBox().move(from.subtract(to)).minmax(p.getBoundingBox()).inflate(Art.DASH_WIDTH, 0.3, Art.DASH_WIDTH);
        for (LivingEntity t : p.level().getEntitiesOfClass(LivingEntity.class, way, t -> !m.hit.contains(t.getId()) && foe(p, t) && sees(p, t))) {
            if (strike(p, m, t, Art.DASH_POWER)) p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, t.getX(), t.getY(0.6), t.getZ(), 1, 0, 0, 0, 0);
        }
        for (int i = 0; i < 6; i++) { Vec3 v = from.lerp(to, i / 6.0); p.serverLevel().sendParticles(ParticleTypes.CLOUD, v.x, v.y + 0.1, v.z, 1, 0.1, 0, 0.1, 0.01); }
        m.last = to;
    }

    private static void crack(ServerPlayer p, Act m) {
        double reach = PlayerAttackHelper.getRangeForItem(p, m.weapon);
        LivingEntity best = null; double angle = Art.CRACK_ANGLE;
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        for (LivingEntity t : around(p, reach)) {
            if (Math.sqrt(t.getBoundingBox().distanceToSqr(eye)) > reach || !sees(p, t)) continue;
            double a = p == t ? 180 : t.getBoundingBox().inflate(0.1).clip(eye, eye.add(look.scale(reach))).isPresent() ? 0 : between(look, t.getBoundingBox().getCenter().subtract(eye));
            if (a < angle || a == 0 && best != null && t.distanceToSqr(p) < best.distanceToSqr(p)) { best = t; angle = a; }
        }
        if (best == null) { sound(p, SoundEvents.PLAYER_ATTACK_WEAK, 0.7F); return; }
        // the armor cracks first, so the blow itself already finds the gap
        best.addEffect(new MobEffectInstance(WeaponArts.CRACKED, Art.CRACKED, best.getMaxHealth() >= Art.BIG ? 0 : 1), p);
        if (best instanceof Player other && other.isBlocking()) other.disableShield();
        strike(p, m, best, Art.CRACK_POWER);
        sound(p, SoundEvents.ANVIL_LAND, 1.5F);
        p.serverLevel().sendParticles(ParticleTypes.CRIT, best.getX(), best.getY(0.7), best.getZ(), 25, 0.3, 0.3, 0.3, 0.4);
    }

    private static void slam(ServerPlayer p, Act m) {
        Vec3 at = p.position(), ahead = flat(p.getLookAngle(), p);
        for (LivingEntity t : around(p, Art.SLAM)) {
            Vec3 to = new Vec3(t.getX() - at.x, 0, t.getZ() - at.z);
            double d = Math.sqrt(t.getBoundingBox().distanceToSqr(at));
            if (d > Art.SLAM || !t.onGround() || Math.abs(t.getY() - at.y) > 1.6 || d > 0.6 && between(ahead, to) > Art.SLAM_ANGLE || !sees(p, t)) continue;
            if (!strike(p, m, t, Art.SLAM_NEAR + (Art.SLAM_FAR - Art.SLAM_NEAR) * (float) (d / Art.SLAM))) continue;
            boolean big = t.getMaxHealth() >= Art.BIG;
            if (!big) push(t, new Vec3(0, Art.SLAM_UP, 0));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Art.SLAM_SLOW, big ? 0 : 1), p);
        }
        sound(p, SoundEvents.GENERIC_EXPLODE.value(), 1.4F);
        var ground = p.level().getBlockState(p.getBlockPosBelowThatAffectsMyMovement());
        var dust = ground.isAir() ? ParticleTypes.CLOUD : new BlockParticleOption(ParticleTypes.BLOCK, ground);
        for (double r = 1; r <= Art.SLAM; r += 0.75) for (double w = -Art.SLAM_ANGLE; w <= Art.SLAM_ANGLE; w += 60 / r) {
            Vec3 v = ahead.yRot((float) Math.toRadians(w)).scale(r);
            p.serverLevel().sendParticles(dust, at.x + v.x, at.y + 0.1, at.z + v.z, 4, 0.2, 0.1, 0.2, 0.15);
        }
    }

    // ---- who and how ----
    private static java.util.List<LivingEntity> around(ServerPlayer p, double r) {
        return p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r + 0.5), t -> foe(p, t));
    }
    /** The same answer Better Combat gives for a swing: never friends and own pets, and peaceful ones only under the crosshair. */
    private static boolean foe(ServerPlayer p, LivingEntity t) {
        if (t == p || !t.isAlive() || t.isSpectator() || t instanceof ArmorStand || !t.isAttackable() || p.isPassengerOfSameVehicle(t) || t instanceof Player o && !p.canHarmPlayer(o)) return false;
        return TargetHelper.isHitAllowed(aimedAt(p) == t, TargetHelper.getRelation(p, t));
    }
    private static Entity aimedAt(ServerPlayer p) {
        double r = p.entityInteractionRange();
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(r));
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p, eye, end, p.getBoundingBox().expandTowards(p.getLookAngle().scale(r)).inflate(1), x -> !x.isSpectator() && x.isPickable(), r * r);
        return hit == null ? null : hit.getEntity();
    }
    private static boolean sees(ServerPlayer p, LivingEntity t) {
        for (Vec3 to : new Vec3[] {t.getBoundingBox().getCenter(), t.getEyePosition()})
            if (p.level().clip(new ClipContext(p.getEyePosition(), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS) return true;
        return false;
    }
    /** A share of a full blow, enchantments included. The short pause after a blow of Better Combat does not swallow it. */
    private static boolean strike(ServerPlayer p, Act m, LivingEntity t, float power) {
        ServerLevel level = p.serverLevel();
        var from = p.damageSources().playerAttack(p);
        float amount = EnchantmentHelper.modifyDamage(level, m.weapon, t, from, (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE)) * power;
        m.hit.add(t.getId());
        t.invulnerableTime = 0;
        if (!t.hurt(from, amount)) return false;
        p.setLastHurtMob(t);
        EnchantmentHelper.doPostAttackEffects(level, t, from);
        return true;
    }
    private static void push(LivingEntity t, Vec3 by) {
        double keep = 1 - Math.min(1, t.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (keep <= 0) return;
        // the blow has already thrown it up a bit: that is replaced, not added to
        Vec3 v = t.getDeltaMovement(); t.setDeltaMovement(new Vec3(v.x * 0.3, 0, v.z * 0.3).add(by.scale(keep)));
        t.hurtMarked = true;
    }
    private static void sound(ServerPlayer p, SoundEvent s, float pitch) { if (s != null) p.level().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, s == SoundEvents.GENERIC_EXPLODE.value() ? 0.5F : 1, pitch); }
    private static double between(Vec3 a, Vec3 b) { return b.lengthSqr() < 1e-6 ? 0 : Math.toDegrees(Math.acos(Math.clamp(a.normalize().dot(b.normalize()), -1, 1))); }
    private static Vec3 flat(Vec3 v, Player p) { Vec3 f = new Vec3(v.x, 0, v.z); return f.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, p.getYRot()) : f.normalize(); }
    /** The height at which the blade passes this one. */
    private static double height(LivingEntity t, Vec3 at) { return Math.clamp(1, t.getBoundingBox().minY - at.y - 0.8, Math.max(t.getBoundingBox().minY - at.y - 0.8, t.getBoundingBox().maxY - at.y + 0.8)); }

    // ---- what comes in between ----
    /** One owner for each blow: while a move runs, no swing of Better Combat or the game counts. */
    private static void attack(AttackEntityEvent e) { if (e.getEntity() instanceof ServerPlayer p && NOW.containsKey(p.getUUID())) e.setCanceled(true); }

    private static void hurting(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Long until = OPEN.get(p.getUUID());
        if (until != null && until >= p.serverLevel().getGameTime() && e.getSource().getEntity() != null) e.setAmount(e.getAmount() * Art.OPEN);
    }
    /** A hit during the long wind-up of the hammer breaks it off; half of the wait is given back. */
    private static void hurt(LivingDamageEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getNewDamage() <= 0 || e.getSource().getEntity() == null) return;
        Act m = NOW.get(p.getUUID());
        if (m == null || m.art != Art.HAMMER || m.tick >= m.art.windUp) return;
        end(p, true);
        cool(p, Art.HAMMER, Art.HAMMER.cooldown / 2);
    }

    private Moves() {}
}
