package dev.convergence.nexus.mixin;

import com.tyzsskills.api.Enums;
import com.tyzsskills.api.interfaces.ISkill;
import dev.convergence.nexus.client.SkillConfirm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every purchase and refund, from the skill tree and from the Nexus page, passes here before anything is sent. */
@Pseudo
@Mixin(targets = "com.tyzsskills.impl.client.cache.SkillsCache", remap = false)
abstract class SkillConfirmMixin {
    @Inject(method = "triggerAction", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void nexus$ask(ISkill skill, Enums.SkillAction action, CallbackInfoReturnable<Boolean> ci) {
        if (SkillConfirm.asks(skill, action)) ci.setReturnValue(false);
    }
}
