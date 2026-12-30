package dev.convergence.worldrules.mixin;

import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The weaker, longer effect that waits under a strong one. */
@Mixin(MobEffectInstance.class)
public interface BlameEffect { @Accessor("hiddenEffect") MobEffectInstance worldrules$hidden(); }
