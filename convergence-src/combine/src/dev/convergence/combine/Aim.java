package dev.convergence.combine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** Where a player looks, and where the ground is. */
final class Aim {
    /** The foe closest to the crosshair, in sight. narrow: cosine of the widest angle. */
    static LivingEntity foe(LivingEntity p, double range, double narrow) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        return p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), t -> Harm.foe(p, t) && t.distanceTo(p) <= range && angle(eye, look, t) >= narrow && p.hasLineOfSight(t))
                .stream().max(Comparator.comparingDouble(t -> angle(eye, look, t) - t.distanceTo(p) * 0.004)).orElse(null);
    }
    /** Whatever living thing is right under the crosshair and may be hurt, an animal too. From now on it counts as a foe for a moment. */
    static LivingEntity take(LivingEntity p, double range) {
        Vec3 eye = p.getEyePosition(), end = wall(p, eye, eye.add(p.getLookAngle().scale(range)));
        LivingEntity first = null;
        double near = Double.MAX_VALUE;
        for (LivingEntity t : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(eye, end).inflate(1), t -> t != p && t.isPickable())) {
            AABB box = t.getBoundingBox().inflate(0.15);
            double d = box.contains(eye) ? 0 : box.clip(eye, end).map(eye::distanceToSqr).orElse(Double.MAX_VALUE);
            if (d < near) { near = d; first = t; }
        }
        if (first == null || !Harm.may(p, first)) return null; // a friend in the way shields what stands behind
        Harm.aimed(p, first);
        return first;
    }
    private static double angle(Vec3 eye, Vec3 look, LivingEntity t) {
        if (t.getBoundingBox().inflate(0.3).clip(eye, eye.add(look.scale(64))).isPresent()) return 1;
        return t.getBoundingBox().getCenter().subtract(eye).normalize().dot(look);
    }
    /** The first block or foe in the line of sight. */
    static Vec3 point(LivingEntity p, double range) {
        LivingEntity t = foe(p, range, 0.985);
        return t != null ? t.position() : wall(p, p.getEyePosition(), p.getEyePosition().add(p.getLookAngle().scale(range)));
    }
    static Vec3 wall(LivingEntity p, Vec3 from, Vec3 to) {
        HitResult h = p.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return h.getLocation();
    }
    /** The top of the ground at or below this point; the point itself when there is none within "deep" blocks. Also climbs one step up. */
    static Vec3 ground(Level l, Vec3 at, int deep) {
        BlockPos p = BlockPos.containing(at);
        for (int y = 1; y >= -deep; y--) {
            BlockPos q = p.offset(0, y, 0);
            var shape = l.getBlockState(q).getCollisionShape(l, q);
            if (!shape.isEmpty() && l.getBlockState(q.above()).getCollisionShape(l, q.above()).isEmpty()) return new Vec3(at.x, q.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), at.z);
        }
        return at;
    }
    static boolean free(LivingEntity p, Vec3 at) {
        AABB box = p.getDimensions(p.getPose()).makeBoundingBox(at).deflate(1e-4);
        return p.level().getWorldBorder().isWithinBounds(at.x, at.z) && p.level().noCollision(p, box);
    }

    private Aim() {}
}
