package dev.convergence.combine;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/** Whatever flies out of a combined weapon: waves, ghost blades, bolts, burning stones. The server flies it, the client draws it. Never saved. */
public final class Strike extends Projectile {
    public static final int WAVE = 0, BLADE = 1, BOLT = 2, ORB = 3;
    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Strike.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Strike.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(Strike.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(Strike.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(Strike.class, EntityDataSerializers.ITEM_STACK);

    ItemStack weapon = ItemStack.EMPTY;
    /** A share of a full swing, or the damage itself when "fixed" is set. */
    double power; double fixed;
    String status = "";
    int pierce, life = 30, wait;
    double homing, seek = 10, gravity, burst, drag, heal, floor = Double.NaN;
    /** From the modifiers of a gun: throws back, pulls together around the hit, jumps to more foes, bounces off walls. */
    double push, well, chainPower; int chain, bounce;
    /** A plain shot that has not turned after anyone yet: what it runs into was aimed at. */
    boolean straight;
    /** Flies through walls. Only for blades that start and end near the player. */
    boolean ghost;
    LivingEntity target;
    Vec3 goal;
    private Vec3 start = Vec3.ZERO;
    private final Set<Integer> seen = new HashSet<>();
    /** The way behind it, for the client's trail. */
    public final Vec3[] trail = new Vec3[8];

    public Strike(EntityType<? extends Strike> type, Level level) { super(type, level); noPhysics = true; }

    static Strike of(ServerPlayer owner, ItemStack weapon, int look, int color, double size, double power, String status) {
        Strike s = new Strike(Combine.STRIKE.get(), owner.level());
        s.setOwner(owner);
        s.weapon = weapon; s.power = power; s.status = status;
        s.entityData.set(LOOK, look); s.entityData.set(COLOR, color); s.entityData.set(SIZE, (float) size);
        return s;
    }
    void launch(Vec3 from, Vec3 motion) {
        start = motion;
        moveTo(from.x, from.y, from.z);
        setDeltaMovement(wait > 0 ? motion.scale(0.001) : motion);
        turn(motion);
        yRotO = getYRot(); xRotO = getXRot();
        level().addFreshEntity(this);
    }
    void setItem(ItemStack s) { entityData.set(ITEM, s.copyWithCount(1)); }
    void setRoll(float r) { entityData.set(ROLL, r); }

    public int look() { return entityData.get(LOOK); }
    public int color() { return entityData.get(COLOR); }
    public float size() { return entityData.get(SIZE); }
    public float roll() { return entityData.get(ROLL); }
    public ItemStack item() { return entityData.get(ITEM); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(LOOK, 0).define(COLOR, 0xFFFFFF).define(SIZE, 1F).define(ROLL, 0F).define(ITEM, ItemStack.EMPTY);
    }

    private void turn(Vec3 v) {
        if (v.lengthSqr() < 1e-6) return;
        setYRot((float) (Mth.atan2(v.x, v.z) * Mth.RAD_TO_DEG));
        setXRot((float) (Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            System.arraycopy(trail, 0, trail, 1, trail.length - 1);
            trail[0] = position();
            if (look() == ORB && tickCount > 1) level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 0, 0.02, 0);
            return; // the server sends every step
        }
        if (!(getOwner() instanceof ServerPlayer p) || !p.isAlive() || p.level() != level() || tickCount > life) { discard(); return; }
        if (tickCount < wait) return;
        if (tickCount == wait) setDeltaMovement(start);
        Vec3 v = getDeltaMovement(), at = position();
        if (homing > 0) {
            if (target == null || !target.isAlive()) target = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(seek), t -> Harm.foe(p, t) && !seen.contains(t.getId()))
                    .stream().min(Comparator.comparingDouble(t -> t.distanceToSqr(this))).orElse(null);
            if (target != null) straight = false;
            Vec3 to = target != null ? target.getBoundingBox().getCenter() : goal;
            if (to != null && to.distanceToSqr(at) > 0.25) {
                double speed = Math.max(v.length(), start.length());
                double pull = Math.min(1, homing + tickCount * 0.012);
                v = v.normalize().scale(1 - pull).add(to.subtract(at).normalize().scale(pull)).normalize().scale(speed);
            } else if (target == null && goal != null) goal = null;
        }
        if (gravity > 0) v = v.add(0, -gravity, 0);
        setDeltaMovement(v);
        turn(v);
        Vec3 next = at.add(v);
        boolean wall = false;
        if (!Double.isNaN(floor)) {
            if (next.y <= floor) { next = new Vec3(next.x, floor, next.z); wall = true; }
        } else if (!ghost) {
            HitResult h = level().clip(new ClipContext(at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (h.getType() == HitResult.Type.BLOCK) {
                next = h.getLocation(); wall = true;
                if (bounce > 0 && h instanceof net.minecraft.world.phys.BlockHitResult b) {
                    bounce--; wall = false; straight = false; // from here on it only finds foes: nobody aimed around a corner
                    var n = b.getDirection();
                    next = next.add(n.getStepX() * 0.1, n.getStepY() * 0.1, n.getStepZ() * 0.1);
                    v = new Vec3(n.getStepX() != 0 ? -v.x : v.x, n.getStepY() != 0 ? -v.y : v.y, n.getStepZ() != 0 ? -v.z : v.z);
                    start = v; setDeltaMovement(v); turn(v);
                }
            }
        }
        double wide = look() == WAVE ? size() * 0.8 : 0.35 * size();
        AABB path = new AABB(at, next).inflate(wide, look() == WAVE ? 0.7 : wide, wide);
        for (LivingEntity t : level().getEntitiesOfClass(LivingEntity.class, path, t -> (straight ? Harm.may(p, t) : Harm.foe(p, t)) && !seen.contains(t.getId()))) {
            seen.add(t.getId());
            if (straight) Harm.aimed(p, t);
            if (burst > 0 || drag > 0) { setPos(t.getBoundingBox().getCenter()); end(p); return; }
            hurt(p, t);
            if (t == target) target = null;
            if (pierce-- <= 0) { end(p); return; }
        }
        setPos(next);
        hasImpulse = true;
        if (wall || tickCount == life) end(p);
    }

    private void hurt(ServerPlayer p, LivingEntity t) {
        boolean hit = fixed > 0 ? Harm.hurt(p, this, t, fixed + (EnchantPower.extra(p, weapon, t)), status) : Harm.share(p, weapon, this, t, power, status);
        if (hit && heal > 0 && p.getHealth() < p.getMaxHealth()) p.heal((float) (heal * Config.get(Config.LEECH)));
        if (hit && push > 0) Harm.push(t, getDeltaMovement().multiply(1, 0, 1).normalize().scale(push).add(0, 0.1, 0));
        if (hit && well > 0) pull(p, t.getBoundingBox().getCenter());
        if (hit && chain > 0) {
            Vec3 from = t.getBoundingBox().getCenter();
            int jumps = chain;
            chain = 0;
            for (LivingEntity o : Harm.near(p, from, 5, o -> o != t && !seen.contains(o.getId()))) {
                if (jumps-- <= 0) break;
                Harm.hurt(p, this, o, fixed * chainPower, "");
                Fx.send(p.serverLevel(), Fx.ARC, 0x9FD8FF, 0.06, 6, from, o.getBoundingBox().getCenter());
            }
        }
        if (hit && look() == BOLT && level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 3, 0.1, 0.1, 0.1, 0.1);
    }

    /** Foes around a point are drawn to it, once. */
    private void pull(ServerPlayer p, Vec3 at) {
        double wide = well;
        well = 0;
        for (LivingEntity o : Harm.near(p, at, wide)) if (!Harm.big(o)) Harm.pull(o, at, 0.5);
        Fx.send(p.serverLevel(), Fx.RING, color(), wide, 8, at);
    }

    private void end(ServerPlayer p) {
        ServerLevel l = (ServerLevel) level();
        Vec3 at = position();
        if (burst > 0) {
            for (LivingEntity t : Harm.near(p, at, burst)) hurt(p, t);
            Fx.send(l, Fx.BURST, color(), burst, 10, at);
            double much = Math.min(1, burst / 3);
            l.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, (int) (8 * much), 0.4, 0.2, 0.4, 0.1);
            l.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            Fx.shake(l, at, 0.5 * much);
            Sounds.play(l, at, "blast", 1.4 * much * much);
        }
        if (drag > 0) {
            Vec3 home = p.position();
            for (LivingEntity t : Harm.near(p, at, drag)) {
                hurt(p, t);
                Vec3 way = home.subtract(t.position());
                Harm.push(t, way.normalize().scale(Math.min(1.9, 0.35 + way.length() * 0.12)).add(0, 0.3, 0));
                Fx.send(l, Fx.BEAM, color(), 0.05, 10, t.getBoundingBox().getCenter(), p.position().add(0, 1, 0));
            }
            Fx.send(l, Fx.RING, color(), drag, 11, at.add(0, 0.1, 0));
            Hits.dust(l, at, 1, 40);
            Fx.shake(l, at, 0.7);
            Sounds.play(l, at, "anchor.land", 1.1);
        }
        discard();
    }

    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 96 * 96; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean ignoreExplosion(net.minecraft.world.level.Explosion e) { return true; }
}
