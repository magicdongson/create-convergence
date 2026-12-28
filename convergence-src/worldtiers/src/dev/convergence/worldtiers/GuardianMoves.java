package dev.convergence.worldtiers;

import com.google.gson.JsonObject;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Unblinking Guardian: its gaze grows until the line of sight breaks, and a second mouth opens behind its prey. */
final class GuardianMoves {
    private GuardianMoves() {}

    static Moves.Move create(String id, JsonObject o) {
        return switch (id) { case "gaze" -> new Gaze(o); case "second_mouth" -> new SecondMouth(o); default -> null; };
    }

    /** Hurts twice a second, each full second more than before. Anything solid between the two ends it. */
    static final class Gaze extends Moves.Timed {
        private static final DustParticleOptions THIN = new DustParticleOptions(new Vector3f(0.65F, 0.2F, 0.9F), 0.6F), THICK = new DustParticleOptions(new Vector3f(0.85F, 0.1F, 0.6F), 1.6F);
        private final double range;
        private final float damage;
        private LivingEntity prey;

        Gaze(JsonObject o) { super(o); range = GsonHelper.getAsDouble(o, "range"); damage = GsonHelper.getAsFloat(o, "damage"); }

        @Override String id() { return "gaze"; }
        @Override boolean still() { return phase() != MoveClock.Phase.REST; }
        @Override boolean ready(Elite e, LivingEntity t) { return sees(e, t); }

        private boolean sees(Elite e, LivingEntity t) { return t.isAlive() && t.level() == e.level() && e.mob.distanceToSqr(t) < range * range && e.mob.hasLineOfSight(t); }

        private void look(Elite e, DustParticleOptions beam) {
            e.face(prey.position().subtract(e.mob.position()));
            Moves.line(e, beam, e.mob.getEyePosition(), prey.position().add(0, prey.getBbHeight() * 0.6, 0), 0.6);
        }

        @Override void begin(Elite e, LivingEntity t) { prey = t; e.sound(SoundEvents.GUARDIAN_ATTACK, 2, 0.6F); }
        @Override void warn(Elite e, int tick) { if (tick % 3 == 0) look(e, THIN); }

        @Override void act(Elite e, int tick) {
            if (!sees(e, prey)) { clock.stop(); e.sound(SoundEvents.BEACON_DEACTIVATE, 1.5F, 1.4F); return; }
            if (tick % 3 == 0) look(e, THICK);
            if (tick % 10 == 0) e.strike(prey, damage * (1 + tick / 20));
        }
    }

    /** A rift opens behind the prey. It aims for the last time half a second before the shot, so a step aside is enough. */
    static final class SecondMouth extends Moves.Timed {
        private static final double BEHIND = 5, FAR = 14;
        private final double range;
        private final float damage;
        private LivingEntity prey;
        private Vec3 rift = Vec3.ZERO, aim = Vec3.ZERO;

        SecondMouth(JsonObject o) { super(o); range = GsonHelper.getAsDouble(o, "range"); damage = GsonHelper.getAsFloat(o, "damage"); }

        @Override String id() { return "second_mouth"; }

        private static Vec3 middle(LivingEntity t) { return t.position().add(0, t.getBbHeight() * 0.6, 0); }

        /** Behind its back, before the first wall. */
        private Vec3 behind(Elite e, LivingEntity t) {
            Vec3 back = Vec3.directionFromRotation(0, t.getYRot()).scale(-1), from = middle(t);
            return Moves.clear(e, from, from.add(back.scale(BEHIND))).subtract(back.scale(0.4));
        }

        @Override boolean ready(Elite e, LivingEntity t) { return e.mob.distanceToSqr(t) < range * range && e.mob.hasLineOfSight(t) && behind(e, t).distanceToSqr(middle(t)) > 3 * 3; }

        @Override void begin(Elite e, LivingEntity t) {
            prey = t;
            rift = behind(e, t);
            aim = middle(t);
            e.level().playSound(null, rift.x, rift.y, rift.z, SoundEvents.PORTAL_TRIGGER, e.mob.getSoundSource(), 0.8F, 1.6F);
        }

        @Override void warn(Elite e, int tick) {
            if (tick <= windup - 10) aim = middle(prey);
            for (int i = 0; i < 3; i++) e.particle(ParticleTypes.REVERSE_PORTAL, rift);
            if (tick % 4 == 0) Moves.circle(e, ParticleTypes.WITCH, rift, 0.7, 8);
        }

        @Override void act(Elite e, int tick) {
            if (tick != 0) return;
            Vec3 to = Moves.clear(e, rift, rift.add(aim.subtract(rift).normalize().scale(FAR)));
            Moves.line(e, ParticleTypes.SQUID_INK, rift, to, 0.4);
            e.level().playSound(null, rift.x, rift.y, rift.z, SoundEvents.WITHER_SHOOT, e.mob.getSoundSource(), 1, 0.7F);
            for (Player p : Moves.onLine(e, rift, to, 0.3)) e.strike(p, damage);
        }
    }
}
