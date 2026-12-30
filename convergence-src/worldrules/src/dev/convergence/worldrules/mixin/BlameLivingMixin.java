package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.worldrules.Blame;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** What happens because of a hit is the work of who hits; and a death by an effect or a fire names the player who caused it. */
@Mixin(LivingEntity.class)
public abstract class BlameLivingMixin {
    @WrapMethod(method = "hurt")
    private boolean worldrules$hit(DamageSource source, float amount, Operation<Boolean> hurt) {
        int mark = Blame.begin(source.getEntity(), (LivingEntity) (Object) this);
        try { return hurt.call(source, amount); } finally { Blame.end(mark); }
    }

    /** Before the creature's own death: players and some bosses do not go on to the general one. */
    @WrapOperation(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;die(Lnet/minecraft/world/damagesource/DamageSource;)V"))
    private void worldrules$die(LivingEntity self, DamageSource source, Operation<Void> die) { die.call(self, Blame.death(self, source)); }

    /** Bosses that count their health themselves call this without the above. */
    @ModifyVariable(method = "die", at = @At("HEAD"), argsOnly = true)
    private DamageSource worldrules$dies(DamageSource source) { return Blame.death((LivingEntity) (Object) this, source); }
}
