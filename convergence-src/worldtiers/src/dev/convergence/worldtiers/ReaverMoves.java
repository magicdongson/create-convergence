package dev.convergence.worldtiers;

import com.google.gson.JsonObject;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Tide Reaver: strong in the water, slow and weak on land, and it drags its prey in. */
final class ReaverMoves {
    private ReaverMoves() {}

    static Moves.Move create(String id, JsonObject o) {
        return switch (id) { case "beached" -> new Beached(o); case "undertow" -> new Undertow(o); case "harpoon" -> new Harpoon(o); default -> null; };
    }

    /** A second out of the water it is slow, takes more and gives less. */
    static final class Beached extends Moves.Move {
        private final float takes, gives;
        private int dry;

        Beached(JsonObject o) { takes = GsonHelper.getAsFloat(o, "takes"); gives = GsonHelper.getAsFloat(o, "gives"); }

        @Override String id() { return "beached"; }

        @Override void tick(Elite e, LivingEntity target) {
            dry = e.mob.isInWater() ? 0 : dry + 1;
            if (dry == 0 && e.mob.tickCount % 2 == 0) e.particle(ParticleTypes.BUBBLE, e.mob.position().add(0, e.mob.getBbHeight() / 2, 0));
            if (dry > 20 && dry % 20 == 1) {
                e.mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
                e.particle(ParticleTypes.FALLING_WATER, e.mob.getEyePosition());
            }
        }

        @Override float hurt(Elite e, DamageSource source, float amount) { return dry > 20 ? amount * takes : amount; }
        @Override float strikes(Elite e, float amount) { return dry > 20 ? amount * gives : amount; }
    }

    /** Pulls every swimmer in sight towards it, five times a second, so between the pulls their own strokes count and a sprint gets them away.
     *  Out of the water or behind a rock it has no hold. */
    static final class Undertow extends Moves.Timed {
        private static final double MOST = 0.5;
        private final double range, pull;

        Undertow(JsonObject o) { super(o); range = GsonHelper.getAsDouble(o, "range"); pull = GsonHelper.getAsDouble(o, "pull"); }

        @Override String id() { return "undertow"; }
        @Override boolean still() { return phase() != MoveClock.Phase.REST; }
        @Override boolean ready(Elite e, LivingEntity t) { return e.mob.isInWater() && t.isInWater() && e.mob.distanceToSqr(t) < range * range && e.mob.hasLineOfSight(t); }
        @Override void begin(Elite e, LivingEntity t) { e.sound(SoundEvents.CONDUIT_ACTIVATE, 2, 0.5F); }

        @Override void warn(Elite e, int tick) {
            Moves.stay(e);  // its own throw flings a Brute at its prey, and the pull would end before it began
            // the ring closes in as the pull comes near
            if (tick % 3 == 0) Moves.circle(e, ParticleTypes.BUBBLE, e.mob.position().add(0, 1, 0), 1 + 4 * (1 - tick / (double) windup), 20);
        }

        @Override void act(Elite e, int tick) {
            if (!e.mob.isInWater()) { clock.stop(); return; }
            Moves.stay(e);
            if (tick % 4 != 0) return;
            Vec3 middle = e.mob.position().add(0, 1, 0);
            for (Player p : e.level().getEntitiesOfClass(Player.class, e.mob.getBoundingBox().inflate(range), Moves::plays)) {
                Vec3 to = middle.subtract(p.position());
                if (!p.isInWater() || to.length() > range || to.length() < 1.5 || !e.mob.hasLineOfSight(p)) continue;
                Vec3 v = p.getKnownMovement().add(to.normalize().scale(pull));
                Moves.push(p, v.length() > MOST ? v.normalize().scale(MOST) : v);
                Moves.line(e, ParticleTypes.BUBBLE, p.position().add(0, 1, 0), middle, 1);
            }
        }
    }

    /** Aims for the last time half a second before the throw, then drags the first one it hits. A raised shield stops it. */
    static final class Harpoon extends Moves.Timed {
        private final double range;
        private final float damage;
        private LivingEntity prey;
        private Vec3 aim = Vec3.ZERO;

        Harpoon(JsonObject o) { super(o); range = GsonHelper.getAsDouble(o, "range"); damage = GsonHelper.getAsFloat(o, "damage"); }

        @Override String id() { return "harpoon"; }
        @Override boolean ready(Elite e, LivingEntity t) { double d = e.mob.distanceToSqr(t); return d > 4 * 4 && d < range * range && e.mob.hasLineOfSight(t); }
        @Override void begin(Elite e, LivingEntity t) { prey = t; e.sound(SoundEvents.TRIDENT_RETURN, 2, 0.5F); }

        private Vec3 end(Elite e) {
            Vec3 from = e.mob.getEyePosition();
            return Moves.clear(e, from, from.add(aim.subtract(from).normalize().scale(range)));
        }

        @Override void warn(Elite e, int tick) {
            Moves.stay(e);
            if (tick <= windup - 10) aim = prey.position().add(0, prey.getBbHeight() * 0.6, 0);
            e.face(aim.subtract(e.mob.position()));
            if (tick % 4 == 0) Moves.line(e, ParticleTypes.NAUTILUS, e.mob.getEyePosition(), end(e), 1);
        }

        @Override void act(Elite e, int tick) {
            if (tick != 0) return;
            Vec3 from = e.mob.getEyePosition(), to = end(e);
            Moves.line(e, ParticleTypes.CRIT, from, to, 0.4);
            e.sound(SoundEvents.TRIDENT_THROW.value(), 2, 0.6F);
            var hit = Moves.onLine(e, from, to, 0.3);
            if (hit.isEmpty() || !e.strike(hit.get(0), damage)) return;
            Player p = hit.get(0);
            Vec3 back = e.mob.position().subtract(p.position());
            p.stopRiding();
            Moves.push(p, back.normalize().scale(Math.min(1.8, back.length() * 0.2)).add(0, 0.25, 0));
        }
    }
}
