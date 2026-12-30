package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.Blame;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Who set it on fire, or froze it. */
@Mixin(Entity.class)
public abstract class BlameEntityMixin {
    @Shadow private int remainingFireTicks;
    @Shadow public abstract int getTicksFrozen();

    @Inject(method = "setRemainingFireTicks", at = @At("HEAD"))
    private void worldrules$fire(int ticks, CallbackInfo ci) { if (ticks > remainingFireTicks) Blame.fire((Entity) (Object) this, remainingFireTicks, ticks); }

    @Inject(method = "setTicksFrozen", at = @At("HEAD"))
    private void worldrules$frost(int ticks, CallbackInfo ci) { if (ticks > 0) Blame.frost((Entity) (Object) this, getTicksFrozen(), ticks); }
}
