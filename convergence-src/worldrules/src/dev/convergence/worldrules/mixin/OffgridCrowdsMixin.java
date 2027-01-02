package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tazer.offgrid.world.Occupant;
import dev.tazer.offgrid.world.Overlays;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Offgrid refuses an ordinary block whose outline runs into what is next to it. Create's funnels reach two pixels into the block they hang on,
 * so they could not be placed, nor a chest behind one that stands. The game itself never compares two blocks on the grid, and neither does this:
 * only what sits off the grid is in the way.
 */
@Mixin(value = Overlays.class, remap = false)
abstract class OffgridCrowdsMixin {
    @ModifyExpressionValue(method = "crowds", at = @At(value = "INVOKE", target = "Ldev/tazer/offgrid/world/Overlays;blockers(Lnet/minecraft/world/level/Level;Ldev/tazer/offgrid/world/Occupant;Lnet/minecraft/world/phys/shapes/VoxelShape;Ldev/tazer/offgrid/world/Occupant;Z)Ljava/util/List;"))
    private static List<Occupant> worldrules$offGridOnly(List<Occupant> blockers) {
        return blockers.stream().filter(o -> !o.isReal() || !o.offset().equals(Vec3.ZERO)).toList();
    }
}
