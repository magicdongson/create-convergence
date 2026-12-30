package dev.convergence.tetheredcam;

import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing;
import com.github.exopandora.shouldersurfing.api.client.world.phys.BlockCollisionPredicate;
import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The view over the shoulder on Sable's ships. Shoulder Surfing looks for walls with a search of its own, which does not know ships, and its F5 does not know the two views Sable has for who sits in one.
 *  Loaded only with both mods. */
public final class Ships {
    private Ships() {}

    /** The wall of a ship, if it is nearer than what was found in the world. */
    public static BlockHitResult clip(BlockHitResult world, BlockGetter in, ClipContext ray, BlockCollisionPredicate ignored) {
        if (!(in instanceof Level level)) return world;
        BlockHitResult ship = level.clip(ray); // Sable's: with the ships
        if (ship.getType() == HitResult.Type.MISS || SableCompanion.INSTANCE.getContaining(level, ship.getBlockPos()) == null) return world;
        if (ignored != null && ignored.hasNoCollision(level.getBlockState(ship.getBlockPos()), level, ship.getBlockPos())) return world;
        double to = SableCompanion.INSTANCE.distanceSquaredWithSubLevels(level, ship.getLocation(), ray.getFrom());
        return world.getType() == HitResult.Type.MISS || to < world.getLocation().distanceToSqr(ray.getFrom()) ? ship : world;
    }

    /** Where a point is in the world: Sable keeps the blocks of ships millions of blocks away and answers a look at one with the place there. */
    public static Vec3 inWorld(Vec3 at) {
        var level = Minecraft.getInstance().level;
        return level == null ? at : SableCompanion.INSTANCE.projectOutOfSubLevel(level, at);
    }

    /** One of the views another mod has added to the game's three. */
    public static boolean added(CameraType t) { return t.ordinal() > CameraType.THIRD_PERSON_FRONT.ordinal(); }

    /** F5 from the view from behind, or in a view of the ship: the next one is for Sable to choose. */
    public static boolean next() {
        var mc = Minecraft.getInstance();
        var now = mc.options.getCameraType();
        return added(now) || now == CameraType.THIRD_PERSON_BACK && !IShoulderSurfing.getInstance().isShoulderSurfing() && mc.player != null && SableCompanion.INSTANCE.getVehicleSubLevel(mc.player) != null;
    }
}
