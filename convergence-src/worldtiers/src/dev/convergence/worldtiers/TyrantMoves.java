package dev.convergence.worldtiers;

import com.google.gson.JsonObject;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Gale Tyrant: a flyer whose wake carries players along, and that lets feathers rain around a safe middle. */
final class TyrantMoves {
    private TyrantMoves() {}

    static Moves.Move create(String id, JsonObject o) {
        return switch (id) { case "hunt" -> new Hunt(o); case "slipstream" -> new Slipstream(o); case "plume_ring" -> new PlumeRing(o); default -> null; };
    }

    /** A plain Duskwing only goes for armor of sky metal and forgets everyone else at once. This one hunts whoever it sees. Wind trails from its wing tips. */
    static final class Hunt extends Moves.Move {
        private final double range;
        private final Vec3 wing, folded;
        private Player prey;

        Hunt(JsonObject o) { range = GsonHelper.getAsDouble(o, "range"); wing = point(o, "wing"); folded = point(o, "folded"); }

        private static Vec3 point(JsonObject o, String of) {
            var a = GsonHelper.getAsJsonArray(o, of);
            return new Vec3(a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble());
        }

        @Override String id() { return "hunt"; }

        @Override LivingEntity target(Elite e, LivingEntity has) {
            if (prey != null && Moves.plays(prey) && prey.level() == e.level() && prey.distanceToSqr(e.mob) < range * range * 2.25) return prey;
            prey = null;
            if (e.mob.tickCount % 10 == 0) for (Player p : e.level().players())
                if (Moves.plays(p) && p.distanceToSqr(e.mob) < range * range && e.mob.hasLineOfSight(p) && (prey == null || p.distanceToSqr(e.mob) < prey.distanceToSqr(e.mob))) prey = p;
            return prey != null ? prey : has;
        }

        @Override void tick(Elite e, LivingEntity target) {
            if (e.mob.tickCount % 2 != 0) return;
            // the server does not know the beat of the wings, so the points are fixed: one pair for flying, one for a dive with folded wings
            boolean dives = e.mob.getDeltaMovement().y < -0.25;
            Vec3 tip = dives ? folded : wing;
            Vec3 side = Vec3.directionFromRotation(0, e.mob.yBodyRot + 90).scale(tip.x);
            Vec3 middle = e.mob.position().add(Vec3.directionFromRotation(0, e.mob.yBodyRot).scale(tip.z)).add(0, tip.y + (dives ? 0 : e.mob.getRandom().nextDouble() * 1.2 - 0.6), 0);
            e.particle(ParticleTypes.CLOUD, middle.add(side));
            e.particle(ParticleTypes.CLOUD, middle.subtract(side));
        }
    }

    /** It shoots past its prey in a straight line and drags along whoever is in its wake. Looking to the side frees you. Nobody without wings is dragged over the void. */
    static final class Slipstream extends Moves.Timed {
        private static final double LONG = 7, WIDE = 2.5;
        private final double range, speed;
        private LivingEntity prey;
        private Vec3 way = Vec3.ZERO;

        Slipstream(JsonObject o) { super(o); range = GsonHelper.getAsDouble(o, "range"); speed = GsonHelper.getAsDouble(o, "speed"); }

        @Override String id() { return "slipstream"; }
        @Override boolean still() { return phase() != MoveClock.Phase.REST; }
        @Override boolean ready(Elite e, LivingEntity t) { return e.mob.distanceToSqr(t) < range * range && e.mob.hasLineOfSight(t); }
        @Override void begin(Elite e, LivingEntity t) { prey = t; e.sound(SoundEvents.PHANTOM_AMBIENT, 2, 0.5F); }

        @Override void warn(Elite e, int tick) {
            way = prey.position().add(0, 1.8, 0).subtract(e.mob.position()).normalize();
            e.mob.setDeltaMovement(e.mob.getDeltaMovement().scale(0.6));
            e.face(way);
            if (tick % 3 == 0) for (int i = 1; i < 6; i++) e.particle(ParticleTypes.GUST, e.mob.position().add(way.scale(i * 1.5)));
        }

        @Override void act(Elite e, int tick) {
            if (tick == 0) e.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2, 0.6F);
            else if (e.mob.horizontalCollision) { clock.stop(); return; }
            Moves.push(e.mob, way.scale(speed));
            e.face(way);
            for (Player p : e.level().getEntitiesOfClass(Player.class, e.mob.getBoundingBox().inflate(LONG), Moves::plays)) {
                Vec3 at = p.position().add(0, 0.9, 0).subtract(e.mob.position());
                double along = at.dot(way);
                if (along > 1 || along < -LONG || at.subtract(way.scale(along)).length() > WIDE) continue;
                Vec3 flat = way.multiply(1, 0, 1).normalize(), look = Vec3.directionFromRotation(0, p.getYRot());
                if (look.dot(flat) < 0.4) continue;
                Vec3 pull = flat.scale(speed * 0.8);
                if (!p.isFallFlying() && Moves.ground(e, p.position().add(pull.scale(4))) == null) continue;
                Moves.push(p, new Vec3(pull.x, Math.max(p.getKnownMovement().y, 0.1), pull.z));
            }
        }
    }

    /** Feathers fall in a ring around where its prey stood. In the middle and outside nothing happens. */
    static final class PlumeRing extends Moves.Timed {
        private static final ItemParticleOption PLUME = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER));
        private final double range, inner, outer;
        private final float damage;
        private Vec3 spot = Vec3.ZERO;
        /** Ticks without another move. A slipstream flings its prey, and a ring around where they flew by would have them slide out of its middle. */
        private static final int CALM = 30;
        private long asked, since;

        PlumeRing(JsonObject o) {
            super(o);
            range = GsonHelper.getAsDouble(o, "range");
            inner = GsonHelper.getAsDouble(o, "inner");
            outer = GsonHelper.getAsDouble(o, "outer");
            damage = GsonHelper.getAsFloat(o, "damage");
        }

        @Override String id() { return "plume_ring"; }
        /** Asked every tick, but not while another move is under way. */
        @Override boolean ready(Elite e, LivingEntity t) {
            long now = e.level().getGameTime();
            if (now - asked > 1) since = now;
            asked = now;
            return now - since >= CALM && e.mob.distanceToSqr(t) < range * range && e.mob.hasLineOfSight(t);
        }

        @Override void begin(Elite e, LivingEntity t) {
            spot = t.position();
            e.level().playSound(null, spot.x, spot.y, spot.z, SoundEvents.PHANTOM_FLAP, e.mob.getSoundSource(), 2, 0.6F);
        }

        @Override void warn(Elite e, int tick) {
            e.mob.setDeltaMovement(e.mob.getDeltaMovement().scale(0.8));
            if (tick % 4 != 0) return;
            Moves.circle(e, ParticleTypes.HAPPY_VILLAGER, spot.add(0, 0.2, 0), inner, 12);  // green: safe inside
            Moves.circle(e, ParticleTypes.CRIT, spot.add(0, 0.2, 0), (inner + outer) / 2, 24);
            Moves.circle(e, ParticleTypes.CRIT, spot.add(0, 0.2, 0), outer, 32);
        }

        @Override void act(Elite e, int tick) {
            if (tick % 2 == 0) for (int i = 0; i < 10; i++) {
                double a = e.mob.getRandom().nextDouble() * 2 * Math.PI, r = inner + e.mob.getRandom().nextDouble() * (outer - inner);
                e.particle(PLUME, spot.add(r * Math.cos(a), 0.3 + e.mob.getRandom().nextDouble() * 3, r * Math.sin(a)));
            }
            if (tick % 10 != 0) return;
            for (Player p : e.level().getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(spot, spot).inflate(outer, 4, outer), Moves::plays)) {
                double far = p.position().subtract(spot).horizontalDistance();
                if (far > inner && far < outer) e.strike(p, damage);
            }
        }
    }
}
