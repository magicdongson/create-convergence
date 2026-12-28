package dev.convergence.worldtiers;

import com.google.gson.JsonObject;
import dev.convergence.worldtiers.MoveClock.Phase;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** What elites can do: the frame of a move, and the moves of the four elites of Ages II and III. Those of later elites stand in a file for each: CantorMoves and the others.
 *  A move takes its numbers from the elite's file. None places or removes a block. */
final class Moves {
    private static final List<BiFunction<String, JsonObject, Move>> LATER = List.of(CantorMoves::create, GuardianMoves::create, StalkerMoves::create, TyrantMoves::create, ReaverMoves::create);

    private Moves() {}

    static Move create(JsonObject o) {
        String id = GsonHelper.getAsString(o, "id");
        return switch (id) {
            case "closed_plates" -> new ClosedPlates(o);
            case "pour" -> new Pour(o);
            case "shield_line" -> new ShieldLine(o);
            case "mark" -> new Mark(o);
            case "horn" -> new Horn(o);
            case "grief" -> new Grief(o);
            case "rod_ring" -> new RodRing(o);
            case "fall" -> new Fall(o);
            default -> {
                for (var later : LATER) if (later.apply(id, o) instanceof Move m) yield m;
                throw new IllegalArgumentException("no such move: " + id);
            }
        };
    }

    abstract static class Move {
        abstract String id();
        Phase phase() { return Phase.REST; }
        void tick(Elite e, LivingEntity target) {}
        /** The elite's own goals pause. */
        boolean still() { return phase() == Phase.WINDUP; }
        /** What is left of a hit against the elite. */
        float hurt(Elite e, DamageSource source, float amount) { return amount; }
        /** What is left of its own hit. */
        float strikes(Elite e, float amount) { return amount; }
        /** Its own hit went through. Hits by moves do not count. */
        void landed(Elite e, LivingEntity victim) {}
        /** Whom it fights, if a move knows better than the mob. */
        LivingEntity target(Elite e, LivingEntity has) { return has; }
    }

    // ---- for moves of all kinds ----
    static boolean plays(Player p) { return p.isAlive() && !p.isCreative() && !p.isSpectator(); }

    /** From here towards there, up to the first wall. */
    static Vec3 clear(Elite e, Vec3 from, Vec3 to) { return e.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e.mob)).getLocation(); }

    /** Players whose body a beam this thick touches, the nearest first. */
    static List<Player> onLine(Elite e, Vec3 from, Vec3 to, double thick) {
        return e.level().getEntitiesOfClass(Player.class, new AABB(from, to).inflate(thick + 1), p -> plays(p) && (p.getBoundingBox().inflate(thick).contains(from) || p.getBoundingBox().inflate(thick).clip(from, to).isPresent()))
                .stream().sorted(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(from))).toList();
    }

    static void line(Elite e, net.minecraft.core.particles.ParticleOptions what, Vec3 from, Vec3 to, double step) {
        int n = (int) Math.max(1, from.distanceTo(to) / step);
        for (int i = 0; i <= n; i++) e.particle(what, from.lerp(to, i / (double) n));
    }

    static void circle(Elite e, net.minecraft.core.particles.ParticleOptions what, Vec3 middle, double wide, int points) {
        for (int i = 0; i < points; i++) e.particle(what, middle.add(wide * Math.cos(i * 2 * Math.PI / points), 0, wide * Math.sin(i * 2 * Math.PI / points)));
    }

    /** The top of solid, dry ground at this place, not far above or below, or null. Never over the void. */
    static Vec3 ground(Elite e, Vec3 at) {
        var hit = e.level().clip(new ClipContext(at.add(0, 2.5, 0), at.add(0, -6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, e.mob));
        return hit.getType() == HitResult.Type.MISS || hit.isInside() || !e.level().getFluidState(hit.getBlockPos()).isEmpty() ? null : hit.getLocation();
    }

    /** Whether the whole body has room there. */
    static boolean room(Elite e, LivingEntity who, Vec3 at) { return e.level().noCollision(who, who.getDimensions(who.getPose()).makeBoundingBox(at).deflate(0.05)); }

    /** Keeps it where it is, also against a leap that its own mod had begun before. In water it floats, on land it still falls. */
    static void stay(Elite e) { e.mob.setDeltaMovement(0, e.mob.isInWater() ? 0 : Math.min(0, e.mob.getDeltaMovement().y), 0); }

    /** Moves a player or mob. A player's own game has to be told. */
    static void push(LivingEntity who, Vec3 v) {
        who.setDeltaMovement(v);
        who.hasImpulse = true;
        who.hurtMarked = true;
    }

    /** A move with a wind-up. */
    abstract static class Timed extends Move {
        final MoveClock clock;
        /** Length of the wind-up. */
        final int windup;

        Timed(JsonObject o) { windup = Math.max(MoveClock.SHORTEST, GsonHelper.getAsInt(o, "windup")); clock = new MoveClock(GsonHelper.getAsInt(o, "windup"), GsonHelper.getAsInt(o, "ticks", 1), GsonHelper.getAsInt(o, "rest")); }

        @Override Phase phase() { return clock.phase(); }

        @Override void tick(Elite e, LivingEntity target) {
            Phase before = clock.phase(), now = clock.step(target != null && target.isAlive() && !e.busy(this) && ready(e, target));
            if (before != now) e.say(now == Phase.REST ? "" : id() + ":" + now.name().toLowerCase(java.util.Locale.ROOT));
            if (now == Phase.WINDUP) {
                if (before != now) begin(e, target);
                warn(e, clock.tick());
            } else if (now == Phase.ACTIVE) act(e, clock.tick());
        }

        abstract boolean ready(Elite e, LivingEntity target);
        abstract void begin(Elite e, LivingEntity target);
        abstract void warn(Elite e, int tick);
        abstract void act(Elite e, int tick);
    }

    /** Hits from the front do almost nothing until a pour opens the plates. Walk around it or wait. */
    static final class ClosedPlates extends Move {
        private final float rest;
        ClosedPlates(JsonObject o) { rest = GsonHelper.getAsFloat(o, "front"); }
        @Override String id() { return "closed_plates"; }

        /** It faces whom it fights, so the open slab on its back needs a sign that shows from the front. */
        @Override void tick(Elite e, LivingEntity target) {
            if (e.open > 0 && e.open % 10 == 0) e.particle(ParticleTypes.LAVA, e.mob.position().add(0, 2.2, 0));
        }

        @Override float hurt(Elite e, DamageSource source, float amount) {
            Vec3 from = source.getSourcePosition();
            if (e.open > 0 || from == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !MoveClock.front(e.mob.yBodyRot, from.x - e.mob.getX(), from.z - e.mob.getZ())) return amount;
            e.sound(SoundEvents.NETHERITE_BLOCK_HIT, 1, 0.6F);
            e.particle(ParticleTypes.CRIT, e.mob.getEyePosition());
            return amount * rest;
        }
    }

    /** A line of heat on the ground before it. It ends at the first wall, so nobody burns inside a house. */
    static final class Pour extends Timed {
        private final int open;
        private final double length;
        private final float damage;
        private Vec3 from = Vec3.ZERO, way = Vec3.ZERO;
        private double reach;

        Pour(JsonObject o) {
            super(o);
            open = GsonHelper.getAsInt(o, "open");
            length = GsonHelper.getAsDouble(o, "length");
            damage = GsonHelper.getAsFloat(o, "damage");
        }

        @Override String id() { return "pour"; }
        @Override boolean ready(Elite e, LivingEntity t) { return e.mob.onGround() && e.mob.distanceToSqr(t) < length * length && e.mob.hasLineOfSight(t); }

        @Override void begin(Elite e, LivingEntity t) {
            from = e.mob.position();
            Vec3 to = t.position().subtract(from).multiply(1, 0, 1);
            way = to.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, e.mob.yBodyRot) : to.normalize();
            Vec3 low = from.add(0, 0.5, 0);
            var wall = e.level().clip(new ClipContext(low, low.add(way.scale(length)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e.mob));
            reach = wall.getType() == HitResult.Type.MISS ? length : wall.getLocation().distanceTo(low);
            e.sound(SoundEvents.LAVA_AMBIENT, 2, 0.6F);
        }

        @Override void warn(Elite e, int tick) {
            e.face(way);
            if (tick % 5 == 0) for (double d = 1; d <= reach; d += 0.5) e.particle(ParticleTypes.LARGE_SMOKE, from.add(way.scale(d)).add(0, 0.1, 0));
        }

        @Override void act(Elite e, int tick) {
            if (tick == 0) { e.open = open; e.sound(SoundEvents.LAVA_EXTINGUISH, 1.5F, 0.6F); }
            if (tick % 4 == 0) for (double d = 0.5; d <= reach; d += 0.5) e.particle(tick % 8 == 0 ? ParticleTypes.FLAME : ParticleTypes.LAVA, from.add(way.scale(d)).add(0, 0.15, 0));
            if (tick % 10 != 0) return;
            for (Player p : e.level().getEntitiesOfClass(Player.class, new AABB(from, from.add(way.scale(reach))).inflate(1, 1.5, 1))) {
                Vec3 at = p.position().subtract(from);
                double along = at.x * way.x + at.z * way.z, beside = Math.abs(at.x * way.z - at.z * way.x);
                if (along >= 0 && along <= reach && beside <= 0.9 && Math.abs(at.y) <= 1.2) p.hurt(e.level().damageSources().inFire(), damage);
            }
        }
    }

    /** No damage while one of its guards stands near. Lines of light show which. */
    static final class ShieldLine extends Move {
        /** Dust is gone after two seconds at most. The sparks of end rods last three and would hang behind whoever moves. */
        private static final DustParticleOptions LINE = new DustParticleOptions(new Vector3f(0.75F, 0.92F, 1), 1);
        private final double within;
        ShieldLine(JsonObject o) { within = GsonHelper.getAsDouble(o, "within"); }
        @Override String id() { return "shield_line"; }

        @Override void tick(Elite e, LivingEntity target) {
            if (e.mob.tickCount % 6 != 0) return;
            Vec3 to = e.mob.getEyePosition();
            for (Mob g : e.guards(within)) for (int i = 1; i < 8; i++) e.particle(LINE, g.getEyePosition().lerp(to, i / 8.0));
        }

        @Override float hurt(Elite e, DamageSource source, float amount) {
            if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || e.guards(within).isEmpty()) return amount;
            e.sound(SoundEvents.SHIELD_BLOCK, 1, 0.7F);
            return 0;
        }
    }

    /** Marks the spot where a player stands; at the end of the wind-up every guard shoots there. Walk away from it. */
    static final class Mark extends Timed {
        private static final float SPEED = 1.6F;
        private final double range, arrow;
        private Vec3 spot = Vec3.ZERO;

        Mark(JsonObject o) {
            super(o);
            range = GsonHelper.getAsDouble(o, "range");
            arrow = GsonHelper.getAsDouble(o, "arrow");
        }

        @Override String id() { return "mark"; }
        @Override boolean ready(Elite e, LivingEntity t) { return e.mob.distanceToSqr(t) < range * range && e.mob.hasLineOfSight(t) && !e.guards(range).isEmpty(); }

        @Override void begin(Elite e, LivingEntity t) {
            spot = t.position();
            e.level().playSound(null, spot.x, spot.y, spot.z, SoundEvents.BELL_BLOCK, e.mob.getSoundSource(), 1.5F, 0.6F);
        }

        @Override void warn(Elite e, int tick) {
            e.face(spot.subtract(e.mob.position()));
            if (tick % 4 == 0) for (int i = 0; i < 16; i++) e.particle(ParticleTypes.SOUL_FIRE_FLAME, spot.add(1.2 * Math.cos(i * Math.PI / 8), 0.1, 1.2 * Math.sin(i * Math.PI / 8)));
        }

        @Override void act(Elite e, int tick) {
            if (tick != 0) return;
            for (Mob g : e.guards(range)) {
                var a = new Arrow(e.level(), g, new ItemStack(Items.ARROW), null);
                Vec3 to = spot.add(0, 0.8, 0).subtract(a.position());
                a.shoot(to.x, to.y + to.horizontalDistance() * 0.2, to.z, SPEED, 0);  // the lift a skeleton gives its arrows too
                a.setBaseDamage(arrow / SPEED);
                a.pickup = AbstractArrow.Pickup.DISALLOWED;
                e.level().addFreshEntity(a);
                g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            }
            e.level().playSound(null, spot.x, spot.y, spot.z, SoundEvents.SKELETON_SHOOT, e.mob.getSoundSource(), 1.5F, 0.8F);
        }
    }

    /** At the end of the call all its beasts leap. Any hit by a player during the wind-up breaks it off. */
    static final class Horn extends Timed {
        private final double range;
        private final float damage;
        private final Set<Mob> landed = new HashSet<>();
        private LivingEntity prey;

        Horn(JsonObject o) {
            super(o);
            range = GsonHelper.getAsDouble(o, "range");
            damage = GsonHelper.getAsFloat(o, "damage");
        }

        @Override String id() { return "horn"; }
        @Override boolean ready(Elite e, LivingEntity t) { return e.mob.distanceToSqr(t) < range * range && e.mob.hasLineOfSight(t) && !e.guards(range).isEmpty(); }

        @Override void begin(Elite e, LivingEntity t) {
            prey = t;
            landed.clear();
            e.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), 2, 1);
        }

        @Override void warn(Elite e, int tick) {
            e.face(prey.position().subtract(e.mob.position()));
            if (tick % 5 != 0) return;
            e.particle(ParticleTypes.NOTE, e.mob.getEyePosition().add(0, 0.6, 0));
            for (Mob g : e.guards(range)) e.particle(ParticleTypes.ANGRY_VILLAGER, g.getEyePosition().add(0, 0.4, 0));
        }

        @Override void act(Elite e, int tick) {
            for (Mob g : e.guards(range * 2)) {
                if (tick == 0) {
                    Vec3 to = prey.position().subtract(g.position()).multiply(1, 0, 1);
                    Vec3 jump = to.normalize().scale(Math.min(1.4, to.length() * 0.2));
                    g.setDeltaMovement(jump.x, 0.42, jump.z);
                    g.hasImpulse = true;
                } else if (g.distanceToSqr(prey) < 1.8 * 1.8 && landed.add(g)) prey.hurt(e.level().damageSources().mobAttack(g), damage);
            }
        }

        @Override float hurt(Elite e, DamageSource source, float amount) {
            if (phase() == Phase.WINDUP && amount > 0 && source.getEntity() instanceof Player) {
                clock.stop();
                e.sound(SoundEvents.SHIELD_BREAK, 1, 0.8F);
            }
            return amount;
        }
    }

    /** When one of its beasts dies, it runs straight at the killer. The line is set when it starts, so a step aside is enough. */
    static final class Grief extends Timed {
        private final double speed;
        private Vec3 way = Vec3.ZERO;
        private LivingEntity killer;

        Grief(JsonObject o) { super(o); speed = GsonHelper.getAsDouble(o, "speed"); }

        @Override String id() { return "grief"; }
        @Override boolean still() { return phase() != Phase.REST; }
        @Override boolean ready(Elite e, LivingEntity t) { return e.mourned != null && e.mourned.isAlive() && e.mourned.level() == e.level() && e.mourned.distanceToSqr(e.mob) < 24 * 24; }

        @Override void begin(Elite e, LivingEntity t) {
            killer = e.mourned;
            e.mourned = null;
            e.sound(SoundEvents.RAVAGER_ROAR, 1.5F, 1.2F);
        }

        @Override void warn(Elite e, int tick) {
            e.face(killer.position().subtract(e.mob.position()));
            if (tick % 4 == 0) e.particle(ParticleTypes.ANGRY_VILLAGER, e.mob.getEyePosition().add(0, 0.6, 0));
        }

        @Override void act(Elite e, int tick) {
            if (tick == 0) way = killer.position().subtract(e.mob.position()).multiply(1, 0, 1).normalize();
            else if (e.mob.horizontalCollision) { clock.stop(); return; }
            e.face(way);
            e.mob.setDeltaMovement(way.x * speed, Math.min(0, e.mob.getDeltaMovement().y), way.z * speed);
            e.mob.hasImpulse = true;
            e.particle(ParticleTypes.CLOUD, e.mob.position().add(0, 0.2, 0));
            if (e.mob.distanceToSqr(killer) < 1.8 * 1.8) {
                killer.hurt(e.level().damageSources().mobAttack(e.mob), e.kind.hit());
                clock.stop();
            }
        }
    }

    /** While the rods turn, everything thrown or shot bounces off. A snowball, a water bottle or a blow scatters them for a while. */
    static final class RodRing extends Move {
        private final int open;
        RodRing(JsonObject o) { open = GsonHelper.getAsInt(o, "open"); }
        @Override String id() { return "rod_ring"; }

        @Override float hurt(Elite e, DamageSource source, float amount) {
            Entity with = source.getDirectEntity();
            if (e.open > 0 || with == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
            if (with instanceof Snowball || with instanceof ThrownPotion || with instanceof LivingEntity && with == source.getEntity()) {
                e.open = open;
                e.sound(SoundEvents.GLASS_BREAK, 1.5F, 0.6F);
                return amount;
            }
            if (!(with instanceof Projectile) && !source.is(DamageTypeTags.IS_PROJECTILE)) return amount;
            e.sound(SoundEvents.ANVIL_LAND, 0.4F, 1.8F);
            return 0;
        }
    }

    /** It rises above a marked spot, drops there and lies stunned. */
    static final class Fall extends Timed {
        private final double range, height, wide;
        private Vec3 spot = Vec3.ZERO;
        private boolean down;

        Fall(JsonObject o) {
            super(o);
            range = GsonHelper.getAsDouble(o, "range");
            height = GsonHelper.getAsDouble(o, "height");
            wide = GsonHelper.getAsDouble(o, "wide");
        }

        @Override String id() { return "fall"; }
        @Override boolean still() { return phase() != Phase.REST; }

        private Vec3 ground(Elite e, LivingEntity t) {
            var hit = e.level().clip(new ClipContext(t.position().add(0, 0.5, 0), t.position().add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, t));
            return hit.getType() == HitResult.Type.MISS || !e.level().getFluidState(hit.getBlockPos()).isEmpty() ? null : hit.getLocation();
        }

        @Override boolean ready(Elite e, LivingEntity t) { return e.mob.distanceToSqr(t) < range * range && e.mob.hasLineOfSight(t) && ground(e, t) != null; }

        @Override void begin(Elite e, LivingEntity t) {
            spot = ground(e, t);
            down = false;
            e.sound(SoundEvents.BLAZE_AMBIENT, 2, 0.5F);
        }

        @Override void warn(Elite e, int tick) {
            Vec3 to = spot.add(0, height, 0).subtract(e.mob.position()).scale(0.2);
            go(e, to.length() > 0.9 ? to.normalize().scale(0.9) : to);
            if (tick % 4 == 0) for (int i = 0; i < 20; i++) e.particle(ParticleTypes.FLAME, spot.add(wide * Math.cos(i * Math.PI / 10), 0.1, wide * Math.sin(i * Math.PI / 10)));
        }

        @Override void act(Elite e, int tick) {
            if (down) {
                go(e, new Vec3(0, -0.5, 0));
                if (tick % 5 == 0) e.particle(ParticleTypes.CRIT, e.mob.getEyePosition().add(0, 0.8, 0));
                return;
            }
            if (tick == 0 || !e.mob.onGround() && tick < 20) {
                Vec3 to = spot.subtract(e.mob.position());
                go(e, new Vec3(to.x * 0.3, -1.6, to.z * 0.3));
                return;
            }
            down = true;
            e.sound(SoundEvents.GENERIC_EXPLODE.value(), 1, 1.2F);
            for (int i = 0; i < 20; i++) e.particle(ParticleTypes.LAVA, e.mob.position().add(wide * Math.cos(i * Math.PI / 10), 0.1, wide * Math.sin(i * Math.PI / 10)));
            for (Player p : e.level().getEntitiesOfClass(Player.class, e.mob.getBoundingBox().inflate(wide, 1, wide)))
                if (p.position().subtract(e.mob.position()).horizontalDistance() <= wide) p.hurt(e.level().damageSources().mobAttack(e.mob), e.kind.hit());
        }

        private static void go(Elite e, Vec3 v) {
            e.mob.setDeltaMovement(v);
            e.mob.fallDistance = 0;
            e.mob.hasImpulse = true;
        }
    }
}
