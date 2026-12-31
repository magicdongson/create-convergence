package dev.convergence.classes.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** How hard the last blow was: the game compares the next one with it. */
@Mixin(LivingEntity.class)
public interface LastHurtAccessor {
    @Accessor("lastHurt") float classes$lastHurt();
    @Accessor("lastHurt") void classes$lastHurt(float amount);
}
