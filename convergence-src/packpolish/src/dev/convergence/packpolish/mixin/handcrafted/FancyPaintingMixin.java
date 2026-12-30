package dev.convergence.packpolish.mixin.handcrafted;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Turning a painting did not move its box to the wall. A picture other than the default one moves it later by itself, so only Ad Astra
 *  fell off its wall when the world was opened again. */
@Mixin(targets = "earth.terrarium.handcrafted.common.entities.FancyPainting")
abstract class FancyPaintingMixin extends HangingEntity {
    private FancyPaintingMixin(EntityType<? extends HangingEntity> type, Level level) { super(type, level); }

    @Inject(method = "setDirection", at = @At("TAIL"))
    private void convergence$moveBox(Direction direction, CallbackInfo ci) { recalculateBoundingBox(); }
}
